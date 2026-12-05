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
    assert set(result["warnings"]) == {"SYNTHETIC_ONLY", "REPORT_TIME_UNAVAILABLE", "FRESHNESS_UNASSESSED"}
    snapshot = result["snapshot"]
    assert snapshot["snapshotId"] == "mttr-q1"
    assert snapshot["sourceNamespace"] == "PatchIt-mock"
    assert snapshot["sourceSchemaVersion"] == "gaugeit.patchit.provisional.2"
    assert snapshot["producerRevision"] == "synthetic-trend-v1"
    assert snapshot["populationMethodId"] == "distinct-eligible-assets-v0"
    assert snapshot["producerReportAtUtc"] is None
    assert snapshot["reportingTimezone"] == "UTC"
    assert snapshot["freshness"] == "UNASSESSED"
    assert (snapshot["affectedAssets"], snapshot["eligibleAssets"], snapshot["excludedAssets"],
            snapshot["affectedPercent"]) == (3, 10, 2, 30)
    assert snapshot["reportingStartUtc"] == "2026-01-01T00:00:00Z"
    assert snapshot["reportingEndUtc"] == "2026-04-01T00:00:00Z"
    assert snapshot["sourceCutoffUtc"] == "2026-04-02T00:00:00Z"
    assert snapshot["sourceDigest"] == SOURCE_SHA
    assert lookup("""
        SELECT tenant_id, snapshot_id, source_namespace, source_schema_version, producer_revision,
               payload_sha256, population_method_id, affected_assets, eligible_assets, excluded_assets
        FROM imported_snapshots
    """) == (f"{TENANT}|mttr-q1|PatchIt-mock|gaugeit.patchit.provisional.2|synthetic-trend-v1|"
             f"{SOURCE_SHA}|distinct-eligible-assets-v0|3|10|2")

    reviewer.request("GET", ROOT + "/mappings", 200)
    board.request("GET", ROOT + "/mappings", 403)
    revision, report_sha, download = reviewed_attachment(ciso, reviewer, board, 1)
    for fragment in ("3 / 10", "2 / 8", "2026-04-02T00:00:00Z", SOURCE_SHA):
        assert f"<dd>{fragment}</dd>".encode() in download
    (Path(os.environ["GAUGEIT_FIXTURE_WORK"]) / "report-evidence").write_text(
        f"{revision['revisionId']} {SOURCE_SHA} {report_sha}\n", encoding="ascii")
    print(f"HTTP 200 import and reviewed attachment, 3/10 assets, 2/8 evaluated tickets, "
          f"UTC cutoff 2026-04-02T00:00:00Z, source SHA-256 {SOURCE_SHA}, report SHA-256 {report_sha}")


def reviewed_attachment(ciso, reviewer, board, quarter):
    _, raw = ciso.request("POST", f"{ARCHIVE}?year=2026&quarter={quarter}", 200, b"", ciso.csrf())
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
    return revision, report_sha, download


def report_truth():
    ciso = Session().login("fixture_ciso")
    reviewer = Session().login("fixture_reviewer")
    board = Session().login("fixture_board")
    q2 = (FIXTURES / "mttr-provisional-q2.json").read_bytes()
    q2_sha = hashlib.sha256(q2).hexdigest()
    headers = ciso.csrf() | {"Content-Type": "application/json"}
    for payload in (SOURCE, q2):
        _, raw = ciso.request("POST", ROOT + "/imports", 200, payload, headers)
        assert json.loads(raw)["outcome"] == "IMPORTED"

    _, raw = reviewer.request("GET", ROOT + "/trends?year=2026&cadence=QUARTERLY", 200)
    first, second, *gaps = json.loads(raw)["buckets"]
    assert len(gaps) == 2 and all(row["observation"] is None for row in gaps)
    expected = (
        (first, 1, SOURCE_SHA, "2026-04-02T00:00:00Z", (3, 10, 30), (2, 8, 25), (5400, 3, 1800)),
        (second, 2, q2_sha, "2026-07-02T00:00:00Z", (0, 12, 0), (0, 5, 0), (8100, 6, 1350)),
    )
    for bucket, quarter, digest, cutoff, assets, sla, mttr in expected:
        assert bucket["status"] == "OBSERVED"
        observation = bucket["observation"]
        _, raw = reviewer.request("GET", f"{ROOT}/executive-report-draft?year=2026&quarter={quarter}", 200)
        draft = json.loads(raw)
        assert draft["status"] == "DRAFT" and draft["exceptionsStatus"] == "UNVERIFIED"
        assert draft["interval"] == {"startUtc": bucket["startUtc"], "endUtc": bucket["endUtc"], "timezone": "UTC"}
        assert (draft["source"]["digest"], draft["source"]["cutoffUtc"]) == (digest, cutoff)
        assert (observation["sourceDigest"], observation["sourceCutoffUtc"]) == (digest, cutoff)
        fields = ("affectedAssets", "eligibleAssets", "affectedPercent")
        assert tuple(observation[field] for field in fields) == tuple(draft["coverage"][field] for field in fields) == assets
        tickets = observation["tickets"]
        assert (tickets["slaBreachedAtCutoff"], tickets["slaEvaluatedAtCutoff"], tickets["slaBreachPercent"]) == sla
        report_tickets = draft["tickets"]
        assert (report_tickets["slaBreached"], report_tickets["slaEvaluated"], report_tickets["slaBreachPercent"]) == sla
        duration = observation["mttr"]
        assert (duration["totalResolutionSeconds"], duration["resolvedTickets"], duration["meanSeconds"]) == mttr

    change = draft["riskChange"]
    assert change["baselineSource"]["digest"] == SOURCE_SHA
    assert change["baselineSource"]["cutoffUtc"] == "2026-04-02T00:00:00Z"
    assert (change["observation"]["changeSeconds"], change["observation"]["percentChange"]) == (-450, -25)
    comparison = second["mttrComparison"]
    assert (comparison["absoluteChangeSeconds"], comparison["percentChange"]) == (-450, -25)
    assert stored_imports() == f"2|2|{min(SOURCE_SHA, q2_sha)}"

    _, report_sha, download = reviewed_attachment(ciso, reviewer, board, 2)
    for fragment in ("0 / 12", "0 / 5", "2026-04-02T00:00:00Z", "2026-07-02T00:00:00Z",
                     SOURCE_SHA, q2_sha, "1800 seconds (5400 total seconds / 3 resolved tickets)",
                     "1350 seconds (8100 total seconds / 6 resolved tickets)", "-450", "-25%"):
        assert f"<dd>{fragment}</dd>".encode() in download
    assert b"Risk acceptance and control exceptions are unverified." in download
    assert stored_imports() == f"2|2|{min(SOURCE_SHA, q2_sha)}"
    (Path(os.environ["GAUGEIT_FIXTURE_WORK"]) / "reviewed-report.html").write_bytes(download)
    print(f"Q1 3/10 assets, 2/8 SLA, 1800 s; Q2 0/12 assets, 0/5 SLA, 1350 s; "
          f"change -450 s (-25%). Both cutoffs and digests match the reviewed HTML SHA-256 {report_sha}.")


def report_refusals():
    ciso = Session().login("fixture_ciso")
    reviewer = Session().login("fixture_reviewer")
    zero = (FIXTURES / "trend-provisional-q3.json").read_bytes().replace(b"2026-", b"2006-")
    headers = ciso.csrf() | {"Content-Type": "application/json"}
    _, raw = ciso.request("POST", ROOT + "/imports", 200, zero, headers)
    assert json.loads(raw)["outcome"] == "IMPORTED"
    before = stored_imports()
    _, raw = reviewer.request("GET", ROOT + "/trends?year=2006&cadence=QUARTERLY", 200)
    series = json.loads(raw)
    assert series["freshness"]["status"] == "STALE"
    assert series["freshness"]["sourceCutoffUtc"] == "2006-10-02T00:00:00Z"
    observation = series["buckets"][2]["observation"]
    assert observation["eligibleAssets"] == 0 and observation["affectedPercent"] is None
    assert observation["tickets"]["slaEvaluatedAtCutoff"] == 0
    assert observation["tickets"]["slaBreachPercent"] is None
    _, raw = reviewer.request("GET", ROOT + "/executive-report-draft?year=2006&quarter=3", 200)
    draft = json.loads(raw)
    assert draft["coverage"]["affectedPercent"] is None and draft["tickets"]["slaBreachPercent"] is None
    assert draft["freshness"]["status"] == "STALE" and draft["exceptionsStatus"] == "UNVERIFIED"
    assert {"STALE_SOURCE", "EMPTY_ASSET_POPULATION", "EMPTY_SLA_POPULATION", "HUMAN_REVIEW_REQUIRED"} <= set(draft["limitations"])
    assert [claim["metric"] for claim in draft["executiveSummary"]] == ["VERIFIED_RESOLUTIONS"]
    assert draft["riskChange"] is None and stored_imports() == before
    print("2006 Q3 remained stale after import, both zero-denominator rates remained null, "
          "and the draft withheld unsupported rates, a comparative claim and any verified exception status.")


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
    _, raw = ciso.request("POST", path, 200, SOURCE, headers)
    assert json.loads(raw) == {"outcome": "DUPLICATE", "accepted": 0, "skipped": 1,
                               "invalid": 0, "warnings": ["DUPLICATE"], "snapshot": None}
    before = stored_imports()
    assert before == f"1|2|{SOURCE_SHA}"
    assert lookup("""
        SELECT string_agg(outcome, ',' ORDER BY outcome) FROM snapshot_import_attempts
    """) == "DUPLICATE,IMPORTED"

    ciso.request("POST", path, 403, SOURCE, content_type)
    other.request("POST", path, 403, SOURCE, other.csrf() | content_type)
    Session().request("GET", ROOT + "/snapshots/mttr-q1", 401)
    other.request("GET", ROOT + "/snapshots/mttr-q1", 403)
    other_root = f"/api/v1/tenants/{OTHER}"
    other.request("GET", other_root + "/snapshots/mttr-q1", 404)
    _, oversized = ciso.request("POST", path, 413, b" " * 1_048_577, headers)
    assert json.loads(oversized)["error"]["code"] == "REQUEST_TOO_LARGE"

    unsigned = (FIXTURES / "patchit-unsigned-export-v0.json").read_bytes()
    blob_digest = hashlib.sha1(f"blob {len(unsigned)}\0".encode("ascii") + unsigned).hexdigest()
    assert blob_digest == "d2fbebbe53b3060412bff93cdd3722249042e930"
    incompatible = (FIXTURES / "patchit-provisional-valid.json").read_bytes().replace(
        b"gaugeit.patchit.provisional.0", b"unapproved.contract.9")
    for payload, status, warning, chunked in (
        (b"[[[[[]]]]]", 400, "INVALID_JSON", False),
        (b" " * 8193, 413, "INVALID_SIZE", False),
        (iter((b" " * 4096, b" " * 4097)), 413, "INVALID_SIZE", True),
        (unsigned, 400, "INVALID_FIELDS", False),
        (SOURCE.replace(b'"mttr-q1"', b'"overlap-q1"'), 400, "OVERLAPPING_WINDOW", False),
        (incompatible, 400, "UNKNOWN_VERSION", False),
        (SOURCE.replace(b'"tenant-a"', b'"foreign-tenant"'), 400, "TENANT_MISMATCH", False),
    ):
        response_headers, raw = ciso.request("POST", path, status, payload, headers, chunked)
        result = json.loads(raw)
        assert "no-store" in response_headers["Cache-Control"]
        assert result == {"outcome": "INVALID", "accepted": 0, "skipped": 0,
                          "invalid": 1, "warnings": [warning], "snapshot": None}

    reviewer = Session().login("fixture_reviewer")
    for _ in range(60):
        reviewer.request("GET", ROOT + "/snapshots?limit=1", 200)
    rate_headers, raw = reviewer.request("GET", ROOT + "/snapshots?limit=1", 429)
    assert rate_headers["Retry-After"] == "60"
    assert json.loads(raw)["error"]["code"] == "RATE_LIMITED"
    assert len(raw) < 256
    assert stored_imports() == before
    print("HTTP 200 replay skipped, 401/403/404 isolation, 400 nesting/unsigned/overlap/version/tenant input, "
          "413 declared and chunked limit, 429 principal budget. One snapshot retained the exact source SHA-256 "
          "and two journal rows recorded only import and duplicate.")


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


def trend_refusals():
    ciso = Session().login("fixture_ciso")
    reviewer = Session().login("fixture_reviewer")
    _, raw = ciso.request("POST", ROOT + "/imports", 200, SOURCE,
                         ciso.csrf() | {"Content-Type": "application/json"})
    assert json.loads(raw)["outcome"] == "IMPORTED"
    before = stored_imports()

    path = ROOT + "/trends?year=2026&cadence=QUARTERLY"
    with subprocess.Popen(
        ["psql", "-XqAt", "-v", "ON_ERROR_STOP=1", "-c", "BEGIN",
         "-c", "LOCK TABLE imported_snapshots IN ACCESS EXCLUSIVE MODE",
         "-c", "SELECT 'trend-lock-ready'", "-c", "SELECT pg_sleep(8)", "-c", "ROLLBACK"],
        stdout=subprocess.PIPE, text=True,
    ) as lock:
        assert lock.stdout.readline().strip() == "trend-lock-ready"
        started = perf_counter()
        headers, raw = reviewer.request("GET", path, 503)
        elapsed_seconds = perf_counter() - started
        assert lock.poll() is None
        assert 1 <= elapsed_seconds < 7
        assert "no-store" in headers["Cache-Control"]
        assert json.loads(raw) == {"error": {"code": "TREND_UNAVAILABLE",
                                           "message": "Trend periods could not be loaded"}}
        assert lock.wait(timeout=10) == 0

    assert stored_imports() == before
    _, restored = reviewer.request("GET", path, 200)
    assert json.loads(restored)["buckets"][0]["observation"]["sourceDigest"] == SOURCE_SHA
    reader_log = (Path(os.environ["GAUGEIT_FIXTURE_WORK"]) / "app.log").read_text(encoding="utf-8")
    messages = [line.split("Trend read unavailable", 1)[1].strip()
                for line in reader_log.splitlines() if "Trend read unavailable" in line]
    assert messages == ["(TIMEOUT)"]
    assert TENANT not in reader_log and SOURCE_SHA not in reader_log

    overflow_count = lookup(f"""
        WITH overflow AS (
            INSERT INTO imported_snapshots (
                tenant_id, snapshot_id, source_namespace, source_schema_version, producer_revision,
                payload_sha256, reporting_start_utc, reporting_end_utc, source_cutoff_utc,
                population_method_id, eligible_assets, affected_assets, excluded_assets
            )
            SELECT '{TENANT}', 'overflow-' || n, 'PatchIt-mock', 'gaugeit.patchit.provisional.0',
                   'synthetic-overflow', repeat('b', 64), '2026-01-01T00:00:00Z',
                   '2026-04-01T00:00:00Z', '2026-04-02T00:00:00Z', 'distinct-eligible-assets-v0', 10, 3, 2
            FROM generate_series(1, 99) AS rows(n)
            RETURNING snapshot_id
        )
        SELECT count(*) FROM overflow
    """)
    assert overflow_count == "99"
    after_seed = stored_imports()
    assert after_seed == f"100|1|{min(SOURCE_SHA, 'b' * 64)}"
    _, raw = reviewer.request("GET", path, 200)
    overflow = json.loads(raw)
    assert len(overflow["buckets"]) == 4
    assert all(row["status"] == "CANDIDATE_LIMIT" and row["observation"] is None
               for row in overflow["buckets"])
    assert overflow["freshness"]["status"] == "NO_OBSERVATION"
    assert stored_imports() == after_seed
    print(f"Trend lock refused in {elapsed_seconds:.2f} seconds with fixed HTTP 503 and redacted warning, "
          "then the original source returned after release. 100 candidates yielded four null observations "
          "with CANDIDATE_LIMIT. Both reads preserved the snapshot and journal state.")

if __name__ == "__main__":
    if not __debug__:
        sys.exit("Enable Python assertions for this verification.")
    scenarios = {
        "positive": positive,
        "refusals": refusals,
        "trends": trends,
        "trend-refusals": trend_refusals,
        "report-truth": report_truth,
        "report-refusals": report_refusals,
    }
    if len(sys.argv) != 2 or sys.argv[1] not in scenarios:
        sys.exit("Specify one of: " + ", ".join(scenarios))
    scenarios[sys.argv[1]]()
