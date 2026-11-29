package com.batchbeam.common.campaign.filter;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum FilterOperator {
    EQ("equals"),
    NEQ("not_equals"),
    GT("greater_than"),
    LT("less_than"),
    CONTAINS("contains"),
    STARTS_WITH("starts_with"),
    IS_ANY_OF("is_any_of"),
    AFTER("after"),
    BEFORE("before"),
    WITHIN("within"),
    OLDER("older"),
    IS_EMPTY("is_empty"),
    IS_NOT_EMPTY("is_not_empty");

    private final String value;

    FilterOperator(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static FilterOperator fromValue(String v) {
        for (FilterOperator op : values()) {
            if (op.value.equals(v)) return op;
        }
        throw new IllegalArgumentException("Unknown operator: " + v);
    }
}
