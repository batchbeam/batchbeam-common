-- The V1 check only allowed lowercase eq/neq/gt/lt/contains, but operators are stored by enum name (AFTER, IS_ANY_OF, ...),
-- so saving any filter failed.
ALTER TABLE campaign_filters DROP CONSTRAINT IF EXISTS campaign_filters_operator_check;

UPDATE campaign_filters SET operator = UPPER(operator) WHERE operator <> UPPER(operator);

ALTER TABLE campaign_filters
    ADD CONSTRAINT campaign_filters_operator_check
        CHECK (operator IN ('EQ', 'NEQ', 'GT', 'LT', 'CONTAINS', 'STARTS_WITH', 'IS_ANY_OF', 'AFTER', 'BEFORE',
                            'WITHIN', 'OLDER', 'IS_EMPTY', 'IS_NOT_EMPTY'));
