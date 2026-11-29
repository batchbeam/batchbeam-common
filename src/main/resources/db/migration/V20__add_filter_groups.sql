ALTER TABLE campaign_filters
    ADD COLUMN group_index INTEGER,
    ADD COLUMN group_logic  VARCHAR(3);

ALTER TABLE campaigns
    ADD COLUMN filter_root_logic VARCHAR(3) NOT NULL DEFAULT 'AND';
