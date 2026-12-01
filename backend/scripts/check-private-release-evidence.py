import argparse
import json
import re
from datetime import datetime
from pathlib import Path


CHECKS = (
    "backend",
    "frontend",
    "http_security",
    "compose",
    "scanners",
    "restore_rollback",
    "tls_health",
    "signed_patchit",
    "privacy_and_mapping",
    "release_approval",
)
RECORD_FIELDS = {"commitSha", "result", "scope", "observedAt", "reference"}
MAX_RECORD_BYTES = 32_768


def unique_object(pairs):
    obj = {}
    for key, value in pairs:
        if key in obj:
            raise ValueError("duplicate object key")
        obj[key] = value
    return obj


def require_sha(value):
    if not isinstance(value, str) or not re.fullmatch(r"[0-9a-f]{40}", value):
        raise ValueError("invalid Git SHA")


def validate_check(check):
    if not isinstance(check, dict) or set(check) != RECORD_FIELDS:
        raise ValueError("invalid check fields")
    require_sha(check["commitSha"])
    if check["result"] not in ("PASS", "FAIL") or check["scope"] not in ("candidate", "synthetic"):
        raise ValueError("invalid result or scope")
    timestamp = check["observedAt"]
    if not isinstance(timestamp, str) or not re.fullmatch(
        r"[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}Z", timestamp
    ):
        raise ValueError("invalid observation time")
    datetime.strptime(timestamp, "%Y-%m-%dT%H:%M:%SZ")
    reference = check["reference"]
    if (
        not isinstance(reference, str)
        or not 1 <= len(reference) <= 256
        or not reference.isprintable()
        or not reference.strip()
    ):
        raise ValueError("invalid evidence reference")


def assess(record, expected_sha):
    require_sha(expected_sha)
    if not isinstance(record, dict) or set(record) != {"schemaVersion", "candidateSha", "checks"}:
        raise ValueError("invalid evidence record fields")
    if type(record["schemaVersion"]) is not int or record["schemaVersion"] != 1:
        raise ValueError("unknown evidence version")
    require_sha(record["candidateSha"])
    checks = record["checks"]
    if not isinstance(checks, dict) or set(checks).difference(CHECKS):
        raise ValueError("unknown evidence check")
    for check in checks.values():
        validate_check(check)

    blockers = {}
    if record["candidateSha"] != expected_sha:
        blockers["candidateSha"] = "REVISION_MISMATCH"
    for name in CHECKS:
        check = checks.get(name)
        if check is None:
            blockers[name] = "MISSING"
        elif check["commitSha"] != expected_sha:
            blockers[name] = "REVISION_MISMATCH"
        elif check["result"] == "FAIL":
            blockers[name] = "FAILED"
        elif check["scope"] == "synthetic":
            blockers[name] = "SYNTHETIC_ONLY"
    return blockers


def main():
    parser = argparse.ArgumentParser(description="Check local private-release evidence metadata.")
    parser.add_argument("candidate_sha")
    parser.add_argument("record", type=Path)
    args = parser.parse_args()
    try:
        with args.record.open("rb") as source:
            data = source.read(MAX_RECORD_BYTES + 1)
        if len(data) > MAX_RECORD_BYTES:
            raise ValueError("evidence record exceeds size limit")
        record = json.loads(data.decode("utf-8"), object_pairs_hook=unique_object)
        blockers = assess(record, args.candidate_sha)
    except (OSError, ValueError, RecursionError):
        print("INVALID_RELEASE_EVIDENCE")
        return 2
    if blockers:
        print("RELEASE_BLOCKED")
        for name, reason in blockers.items():
            print(f"{name}: {reason}")
        return 1
    print("INDEPENDENT_REVIEW_REQUIRED")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
