-- Per-integration reader role + Supavisor host prefix (issue broadcastmail-api#79).
-- Existing rows keep the shared legacy role; pooler_prefix is backfilled by the API on startup.
ALTER TABLE connections ADD COLUMN db_role TEXT NOT NULL DEFAULT 'broadcastmail_reader';
ALTER TABLE connections ADD COLUMN pooler_prefix TEXT;
