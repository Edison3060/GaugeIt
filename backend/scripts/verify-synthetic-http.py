import hashlib
import http.client
import json
import os
from pathlib import Path
from statistics import median
import subprocess
import sys
from time import perf_counter
from urllib.parse import urlencode

PORT = int(os.environ["GAUGEIT_FIXTURE_HTTP_PORT"])
TENANT = os.environ["GAUGEIT_FIXTURE_TENANT"]
OTHER = os.environ["GAUGEIT_FIXTURE_OTHER"]
ROOT = f"/api/v1/tenants/{TENANT}"
ARCHIVE = ROOT + "/executive-report-revisions"
FIXTURES = Path(os.environ["GAUGEIT_FIXTURE_BACKEND"]) / "src/test/resources/fixtures"
SOURCE = (FIXTURES / "mttr-provisional-q1.json").read_bytes()
SOURCE_SHA = hashlib.sha256(SOURCE).hexdigest()


class Session:
    def __init__(self):
        self.cookie = None

    def request(self, method, path, expected, body=None, headers=None, chunked=False):
        headers = dict(headers or {})
        if self.cookie:
            headers["Cookie"] = self.cookie
        connection = http.client.HTTPConnection("127.0.0.1", PORT, timeout=10)
        try:
            connection.request(method, path, body=body, headers=headers, encode_chunked=chunked)
            response = connection.getresponse()
            data = response.read()
            assert response.status == expected, f"{method} {path}: expected {expected}, got {response.status}"
            cookie = response.getheader("Set-Cookie")
            if cookie:
                self.cookie = cookie.split(";", 1)[0]
            return response.headers, data
        finally:
            connection.close()

    def csrf(self):
        headers, raw = self.request("GET", "/api/v1/auth/csrf", 200)
        assert "no-store" in headers["Cache-Control"]
        token = json.loads(raw)
        return {token["headerName"]: token["token"]}

    def login(self, username):
        self.request("POST", "/login", 302, urlencode({
            "username": username, "password": "gaugeit-http-fixture-only"
        }), self.csrf() | {"Content-Type": "application/x-www-form-urlencoded"})
        self.request("GET", "/api/v1/auth/session", 200)
        return self


def lookup(sql):
    return subprocess.check_output(
        ["psql", "-XAt", "-v", "ON_ERROR_STOP=1", "-c", sql], text=True).strip()


def positive():
    ciso = Session().login("fixture_ciso")
    reviewer = Session().login("fixture_reviewer")
    board = Session().login("fixture_board")
    response_headers, raw = ciso.request("POST", ROOT + "/imports", 200, SOURCE,
                                        ciso.csrf() | {"Content-Type": "application/json"})
    result = json.loads(raw)
    assert "no-store" in response_headers["Cache-Control"]
    assert (result["outcome"], result["accepted"], result["skipped"], result["invalid"]) == ("IMPORTED", 1, 0, 0)
    snapshot = result["snapshot"]
    assert (snapshot["affectedAssets"], snapshot["eligibleAssets"], snapshot["excludedAssets"],
            snapshot["affectedPercent"]) == (3, 10, 2, 30)
    assert snapshot["reportingStartUtc"] == "2026-01-01T00:00:00Z"
    assert snapshot["reportingEndUtc"] == "2026-04-01T00:00:00Z"
    assert snapshot["sourceCutoffUtc"] == "2026-04-02T00:00:00Z"
    assert snapshot["sourceDigest"] == SOURCE_SHA
    assert lookup("SELECT payload_sha256 FROM imported_snapshots") == SOURCE_SHA

    reviewer.request("GET", ROOT + "/mappings", 200)
    board.request("GET", ROOT + "/mappings", 403)
    _, raw = ciso.request("POST", ARCHIVE + "?year=2026&quarter=1", 200, b"", ciso.csrf())
    revision = json.loads(raw)
    report_path = ARCHIVE + "/" + revision["revisionId"]
    board.request("GET", report_path + "/download", 404)
    _, preview = reviewer.request("GET", report_path + "/preview", 200)
    report_sha = hashlib.sha256(preview).hexdigest()
    assert revision["sha256"] == report_sha
    ciso.request("POST", f"{report_path}/review?sha256={report_sha}", 403, b"", ciso.csrf())
    reviewer.request("POST", f"{report_path}/review?sha256={report_sha}", 204, b"", reviewer.csrf())
    headers, download = board.request("GET", report_path + "/download", 200)
    assert download == preview
    assert headers["X-Report-SHA256"] == report_sha
    assert headers["Content-Disposition"].startswith("attachment;")
    assert "no-store" in headers["Cache-Control"]
    for fragment in ("3 / 10", "2 / 8", "2026-04-02T00:00:00Z", SOURCE_SHA):
        assert f"<dd>{fragment}</dd>".encode() in download
    (Path(os.environ["GAUGEIT_FIXTURE_WORK"]) / "report-evidence").write_text(
        f"{revision['revisionId']} {SOURCE_SHA} {report_sha}\n", encoding="ascii")
    print(f"HTTP 200 import and reviewed attachment, 3/10 assets, 2/8 evaluated tickets, "
          f"UTC cutoff 2026-04-02T00:00:00Z, source SHA-256 {SOURCE_SHA}, report SHA-256 {report_sha}")


def stored_imports():
    return lookup("""
        SELECT (SELECT count(*) FROM imported_snapshots),
               (SELECT count(*) FROM snapshot_import_attempts),
               (SELECT coalesce(min(payload_sha256), '') FROM imported_snapshots)
    """)


def refusals():
    ciso = Session().login("fixture_ciso")
    other = Session().login("fixture_other")
    path = ROOT + "/imports"
    content_type = {"Content-Type": "application/json"}
    headers = ciso.csrf() | content_type
    ciso.request("POST", path, 200, SOURCE, headers)
    before = stored_imports()
    assert before == f"1|1|{SOURCE_SHA}"

    ciso.request("POST", path, 403, SOURCE, content_type)
    other.request("POST", path, 403, SOURCE, other.csrf() | content_type)
    Session().request("GET", ROOT + "/snapshots/mttr-q1", 401)
    other.request("GET", ROOT + "/snapshots/mttr-q1", 403)
    other_root = f"/api/v1/tenants/{OTHER}"
    other.request("GET", other_root + "/snapshots/mttr-q1", 404)
    _, oversized = ciso.request("POST", path, 413, b" " * 1_048_577, headers)
    assert json.loads(oversized)["error"]["code"] == "REQUEST_TOO_LARGE"

    for payload, status, warning, chunked in (
        (b"[[[[[]]]]]", 400, "INVALID_JSON", False),
        (b" " * 8193, 413, "INVALID_SIZE", False),
        (iter((b" " * 4096, b" " * 4097)), 413, "INVALID_SIZE", True),
        ((FIXTURES / "patchit-unsigned-export-v0.json").read_bytes(), 400, "INVALID_FIELDS", False),
    ):
        response_headers, raw = ciso.request("POST", path, status, payload, headers, chunked)
        result = json.loads(raw)
        assert "no-store" in response_headers["Cache-Control"]
        assert result == {"outcome": "INVALID", "accepted": 0, "skipped": 0,
                          "invalid": 1, "warnings": [warning], "snapshot": None}

    for _ in range(55):
        ciso.request("GET", ROOT + "/snapshots?limit=1", 200)
    rate_headers, raw = ciso.request("GET", ROOT + "/snapshots?limit=1", 429)
    assert rate_headers["Retry-After"] == "60"
    assert json.loads(raw)["error"]["code"] == "RATE_LIMITED"
    assert len(raw) < 256
    assert stored_imports() == before
    print("HTTP 401/403/404 isolation, 400 nesting/unsigned input, 413 declared and chunked limit, "
          "429 principal budget. One snapshot and one import-journal row retained exact source SHA-256.")


def trends():
    history_count = lookup(f"""
        WITH history AS (
            INSERT INTO imported_snapshots (
                tenant_id, snapshot_id, source_namespace, source_schema_version, producer_revision,
                payload_sha256, reporting_start_utc, reporting_end_utc, source_cutoff_utc,
                population_method_id, eligible_assets, affected_assets, excluded_assets
            )
            SELECT '{TENANT}', 'history-' || to_char(month, 'YYYY-MM'), 'PatchIt-mock',
                   'gaugeit.patchit.provisional.0', 'synthetic-history', repeat('a', 64),
                   month AT TIME ZONE 'UTC', (month + interval '1 month') AT TIME ZONE 'UTC',
                   (month + interval '1 month 1 day') AT TIME ZONE 'UTC',
                   'distinct-eligible-assets-v0', 10, 3, 2
            FROM generate_series(timestamp '1826-01-01', timestamp '2025-12-01', interval '1 month') AS series(month)
            RETURNING snapshot_id
        )
        SELECT count(*) FROM history
    """)
    assert history_count == "2400"
    ciso = Session().login("fixture_ciso")
    reviewer = Session().login("fixture_reviewer")
    _, raw = ciso.request("POST", ROOT + "/imports", 200, SOURCE,
                         ciso.csrf() | {"Content-Type": "application/json"})
    assert json.loads(raw)["outcome"] == "IMPORTED"
    assert stored_imports() == f"2401|1|{min(SOURCE_SHA, 'a' * 64)}"

    path = ROOT + "/trends?year=2026&cadence=QUARTERLY"
    durations = []
    for _ in range(10):
        started = perf_counter()
        headers, raw = reviewer.request("GET", path, 200)
        durations.append((perf_counter() - started) * 1000)
        assert "no-store" in headers["Cache-Control"]
        assert len(raw) < 8192
        result = json.loads(raw)
        assert result["dataStatus"] == "SYNTHETIC_NOT_APPROVED"
        first, *gaps = result["buckets"]
        assert first["status"] == "OBSERVED"
        assert (first["startUtc"], first["endUtc"]) == ("2026-01-01T00:00:00Z", "2026-04-01T00:00:00Z")
        assert all(row["status"] == "MISSING_WINDOW" and row["observation"] is None for row in gaps)
        observation = first["observation"]
        assert (observation["affectedAssets"], observation["eligibleAssets"], observation["excludedAssets"],
                observation["affectedPercent"]) == (3, 10, 2, 30)
        assert observation["sourceCutoffUtc"] == "2026-04-02T00:00:00Z"
        assert observation["sourceDigest"] == SOURCE_SHA
        tickets = observation["tickets"]
        assert (tickets["slaBreachedAtCutoff"], tickets["slaEvaluatedAtCutoff"],
                tickets["slaBreachPercent"]) == (2, 8, 25)
        duration = observation["mttr"]
        assert (duration["totalResolutionSeconds"], duration["resolvedTickets"], duration["meanSeconds"]) == (5400, 3, 1800)
    assert len(gaps) == 3
    assert stored_imports() == f"2401|1|{min(SOURCE_SHA, 'a' * 64)}"
    print(f"Trend HTTP 200 with {history_count} historical windows, 4 buckets, {len(raw)} bytes, "
          f"10 sequential reads median {median(durations):.1f} ms and maximum {max(durations):.1f} ms. "
          f"Selected Q1 3/10 assets, 2/8 SLA breaches, 5400/3 = 1800 seconds, "
          f"cutoff 2026-04-02T00:00:00Z, SHA-256 {SOURCE_SHA}.")


if __name__ == "__main__":
    if not __debug__:
        sys.exit("Enable Python assertions for this verification.")
    scenarios = {"positive": positive, "refusals": refusals, "trends": trends}
    if len(sys.argv) != 2 or sys.argv[1] not in scenarios:
        sys.exit("Specify positive, refusals or trends.")
    scenarios[sys.argv[1]]()
