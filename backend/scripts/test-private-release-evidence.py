import copy
import json
from pathlib import Path
import subprocess
import sys
from tempfile import TemporaryDirectory
import unittest


COMMAND = Path(__file__).with_name("check-private-release-evidence.py")
SHA = "a" * 40
OTHER_SHA = "b" * 40
CHECKS = (
    "backend", "frontend", "http_security", "compose", "scanners",
    "restore_rollback", "tls_health", "signed_patchit", "privacy_and_mapping", "release_approval",
)


class ReleaseEvidenceTest(unittest.TestCase):
    def setUp(self):
        check = {
            "commitSha": SHA,
            "result": "PASS",
            "scope": "candidate",
            "observedAt": "2026-12-01T05:00:00Z",
            "reference": "example/verification",
        }
        self.record = {"schemaVersion": 1, "candidateSha": SHA, "checks": {
            name: check.copy() for name in CHECKS
        }}

    def invoke(self, record, sha=SHA):
        payload = record if isinstance(record, bytes) else json.dumps(record).encode("utf-8")
        with TemporaryDirectory() as directory:
            path = Path(directory) / "evidence.json"
            path.write_bytes(payload)
            result = subprocess.run(
                [sys.executable, str(COMMAND), sha, str(path)], capture_output=True, text=True, check=False
            )
            self.assertEqual(payload, path.read_bytes())
        self.assertEqual("", result.stderr)
        return result.returncode, result.stdout.splitlines()

    def test_complete_metadata_still_requires_independent_review(self):
        self.assertEqual((0, ["INDEPENDENT_REVIEW_REQUIRED"]), self.invoke(self.record))

    def test_missing_failed_stale_and_synthetic_evidence_block(self):
        checks = self.record["checks"]
        del checks["signed_patchit"]
        del checks["privacy_and_mapping"]
        checks["scanners"]["result"] = "FAIL"
        checks["tls_health"]["commitSha"] = OTHER_SHA
        checks["restore_rollback"]["scope"] = "synthetic"
        self.assertEqual(
            (1, ["RELEASE_BLOCKED", "scanners: FAILED", "restore_rollback: SYNTHETIC_ONLY",
                 "tls_health: REVISION_MISMATCH", "signed_patchit: MISSING", "privacy_and_mapping: MISSING"]),
            self.invoke(self.record),
        )

    def test_document_identity_is_independent_of_check_identity(self):
        self.record["candidateSha"] = OTHER_SHA
        self.assertEqual((1, ["RELEASE_BLOCKED", "candidateSha: REVISION_MISMATCH"]), self.invoke(self.record))

    def test_absent_review_blocks_even_when_technical_records_pass(self):
        del self.record["checks"]["release_approval"]
        self.assertEqual((1, ["RELEASE_BLOCKED", "release_approval: MISSING"]), self.invoke(self.record))

    def test_rejects_unknown_checks_and_fields(self):
        record = copy.deepcopy(self.record)
        record["checks"]["extra"] = record["checks"]["backend"]
        self.assertEqual((2, ["INVALID_RELEASE_EVIDENCE"]), self.invoke(record))
        self.record["checks"]["backend"]["extra"] = "unrecognized"
        self.assertEqual((2, ["INVALID_RELEASE_EVIDENCE"]), self.invoke(self.record))

    def test_rejects_duplicate_keys(self):
        payload = json.dumps(self.record).encode().replace(
            b'"result": "PASS"', b'"result": "FAIL", "result": "PASS"', 1
        )
        self.assertEqual((2, ["INVALID_RELEASE_EVIDENCE"]), self.invoke(payload))

    def test_rejects_bad_version_timestamp_reference_and_sha(self):
        for field, value in (
            ("observedAt", "2026-02-30T05:00:00Z"),
            ("observedAt", "2026-12-01T12:00:00+07:00"),
            ("reference", "value\nvalue"),
            ("commitSha", "a" * 39),
        ):
            with self.subTest(field=field, value=value):
                record = copy.deepcopy(self.record)
                record["checks"]["backend"][field] = value
                self.assertEqual((2, ["INVALID_RELEASE_EVIDENCE"]), self.invoke(record))
        self.assertEqual((2, ["INVALID_RELEASE_EVIDENCE"]), self.invoke(self.record, sha="HEAD"))
        self.record["schemaVersion"] = True
        self.assertEqual((2, ["INVALID_RELEASE_EVIDENCE"]), self.invoke(self.record))

    def test_rejects_oversized_non_utf8_and_deep_records(self):
        for payload in (b" " * 32_769, b"\xff", b"[" * 10_000 + b"]" * 10_000):
            self.assertEqual((2, ["INVALID_RELEASE_EVIDENCE"]), self.invoke(payload))


if __name__ == "__main__":
    unittest.main()
