-- Every connection now gets its own reader role at creation; the shared legacy role default is no longer valid.
ALTER TABLE connections ALTER COLUMN db_role DROP DEFAULT;
