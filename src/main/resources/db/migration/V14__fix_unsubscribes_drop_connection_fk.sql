-- connection_id has ON DELETE CASCADE which would silently wipe unsubscribes
-- when a user reconfigures their connection — a compliance violation since
-- unsubscribes are permanent and account-scoped, not connection-scoped.
ALTER TABLE unsubscribes DROP COLUMN connection_id;
