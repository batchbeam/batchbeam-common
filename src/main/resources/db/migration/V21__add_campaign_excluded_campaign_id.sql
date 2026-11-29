ALTER TABLE campaigns ADD COLUMN excluded_campaign_id UUID REFERENCES campaigns(id) ON DELETE SET NULL;
