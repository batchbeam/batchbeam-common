ALTER TABLE accounts DROP CONSTRAINT accounts_plan_check;
ALTER TABLE accounts ADD CONSTRAINT accounts_plan_check
    CHECK (plan IN ('FREE', 'PRO'));
ALTER TABLE accounts ALTER COLUMN plan SET DEFAULT 'FREE';