import hashlib
import http.client
import json
import os
from pathlib import Path
import subprocess
import sys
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
    print(f"HTTP 200 import and reviewed attachment, 3/10 assets, 2/8 evaluated tickets, "
          f"UTC cutoff 2026-04-02T00:00:00Z, source SHA-256 {SOURCE_SHA}, report SHA-256 {report_sha}")


if __name__ == "__main__":
    if len(sys.argv) != 2 or sys.argv[1] != "positive":
        sys.exit("Specify positive.")
    positive()
