-- Partial index for the "is there a rate-limited campaign for this account?" check in
-- CampaignConfirmService. Covers only the rare, transient case where failure_reason is
-- set, so the index stays near-empty in normal operation.
CREATE INDEX idx_campaigns_rate_limited
    ON campaigns (account_id)
    WHERE failure_reason = 'RATE_LIMITED';
