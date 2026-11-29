package com.batchbeam.common.campaign.filter;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CampaignFilterSerializer {

    public static final Set<String> JSON_METADATA_COLUMNS = Set.of("raw_user_meta_data", "raw_app_meta_data");

    private record ConditionSql(String fragment, List<Object> params) {}

    public FilterQuery serialize(List<CampaignFilter> filters) {
        return serialize(filters, "AND");
    }

    public FilterQuery serialize(List<CampaignFilter> filters, String rootLogic) {
        return serialize(filters, rootLogic, FilterAliases.NONE);
    }

    public FilterQuery serialize(List<CampaignFilter> filters, String rootLogic, FilterAliases aliases) {
        if (filters == null || filters.isEmpty()) {
            return new FilterQuery("", List.of());
        }

        List<CampaignFilter> rootConditions = filters.stream()
                .filter(f -> f.getGroupIndex() == null)
                .sorted(Comparator.comparingInt(CampaignFilter::getFilterOrder))
                .toList();

        Map<Integer, List<CampaignFilter>> groups = filters.stream()
                .filter(f -> f.getGroupIndex() != null)
                .collect(Collectors.groupingBy(CampaignFilter::getGroupIndex,
                        LinkedHashMap::new, Collectors.toList()));

        List<String> fragments = new ArrayList<>();
        List<Object> parameters = new ArrayList<>();

        for (CampaignFilter f : rootConditions) {
            ConditionSql cs = buildConditionSql(f, aliases);
            fragments.add(cs.fragment());
            parameters.addAll(cs.params());
        }

        for (List<CampaignFilter> group : groups.values()) {
            List<CampaignFilter> sorted = group.stream()
                    .sorted(Comparator.comparingInt(CampaignFilter::getFilterOrder))
                    .toList();
            String groupLogic = sorted.get(0).getGroupLogic() != null ? sorted.get(0).getGroupLogic() : "AND";
            List<String> groupFragments = new ArrayList<>();
            for (CampaignFilter f : sorted) {
                ConditionSql cs = buildConditionSql(f, aliases);
                groupFragments.add(cs.fragment());
                parameters.addAll(cs.params());
            }
            fragments.add("(" + String.join(" " + groupLogic + " ", groupFragments) + ")");
        }

        String sql = "WHERE " + String.join(" " + rootLogic.toUpperCase() + " ", fragments);
        return new FilterQuery(sql, parameters);
    }

    private ConditionSql buildConditionSql(CampaignFilter filter, FilterAliases aliases) {
        if (!filter.getColumnName().matches("[a-zA-Z_]\\w*")) {
            throw new IllegalArgumentException("Invalid column name: " + filter.getColumnName());
        }

        String col = columnExpr(filter, aliases.aliasFor(filter.getSource()));
        return switch (filter.getOperator()) {
            case EQ ->          new ConditionSql(col + " = ?",    List.of(filter.getFilterValue()));
            case NEQ ->         new ConditionSql(col + " != ?",   List.of(filter.getFilterValue()));
            case GT, AFTER ->   new ConditionSql(col + " > ?",    List.of(filter.getFilterValue()));
            case LT, BEFORE ->  new ConditionSql(col + " < ?",    List.of(filter.getFilterValue()));
            case CONTAINS ->    new ConditionSql(col + " ILIKE ?", List.of("%" + filter.getFilterValue() + "%"));
            case STARTS_WITH -> new ConditionSql(col + " ILIKE ?", List.of(filter.getFilterValue() + "%"));
            case IS_EMPTY ->    new ConditionSql("(" + col + " IS NULL OR " + col + "::text = '')", List.of());
            case IS_NOT_EMPTY ->new ConditionSql("(" + col + " IS NOT NULL AND " + col + "::text != '')", List.of());
            case WITHIN ->      new ConditionSql(col + " > NOW() - INTERVAL '1 day' * ?",
                                    List.of(parseIntValue(filter.getFilterValue())));
            case OLDER ->       new ConditionSql(col + " < NOW() - INTERVAL '1 day' * ?",
                                    List.of(parseIntValue(filter.getFilterValue())));
            case IS_ANY_OF -> {
                List<String> values = splitValues(filter.getFilterValue());
                String placeholders = values.stream().map(_ -> "?").collect(Collectors.joining(", "));
                yield new ConditionSql(col + " IN (" + placeholders + ")", new ArrayList<>(values));
            }
        };
    }

    private String columnExpr(CampaignFilter filter, String alias) {
        String prefix = alias == null ? "" : alias + ".";
        return switch (filter.getSource()) {
            case PROFILE_TABLE, AUTH_METADATA -> prefix + "\"" + filter.getColumnName() + "\"";
            case AUTH_METADATA_JSON -> {
                if (!JSON_METADATA_COLUMNS.contains(filter.getColumnName())) {
                    throw new IllegalArgumentException("Invalid metadata column: " + filter.getColumnName());
                }
                if (filter.getJsonKey() == null || !filter.getJsonKey().matches("[a-zA-Z_]\\w*")) {
                    throw new IllegalArgumentException("Invalid metadata key: " + filter.getJsonKey());
                }
                yield prefix + "\"" + filter.getColumnName() + "\"->>'" + filter.getJsonKey() + "'";
            }
        };
    }

    private static int parseIntValue(String value) {
        try { return Integer.parseInt(value.trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Expected integer value, got: " + value); }
    }

    // IS_ANY_OF values are stored comma-separated in filterValue
    private static List<String> splitValues(String filterValue) {
        if (filterValue == null || filterValue.isBlank()) return List.of();
        return Arrays.stream(filterValue.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
