-- V2: Explicit UTC reporting timezone for synthetic-only snapshots.
-- The provisional Resolve fixture has only UTC instants; do not invent local offsets.
-- Leave historical V1 unchanged; schema remains fail-closed to non-provisional imports.
ALTER TABLE imported_snapshots
    ADD COLUMN reporting_timezone VARCHAR(32) NOT NULL DEFAULT 'UTC';
ALTER TABLE imported_snapshots
    ADD CONSTRAINT provisional_reporting_timezone_utc CHECK (reporting_timezone = 'UTC');
