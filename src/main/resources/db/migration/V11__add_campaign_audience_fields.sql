ALTER TABLE campaigns
    ADD COLUMN audience_mode VARCHAR,
    ADD COLUMN included_ids  JSONB,
    ADD COLUMN excluded_ids  JSONB;
