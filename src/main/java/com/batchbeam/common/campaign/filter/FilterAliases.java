package com.batchbeam.common.campaign.filter;

/** Table alias each filter source's columns are read from; null leaves the column unqualified. */
@FunctionalInterface
public interface FilterAliases {

    String aliasFor(FilterSource source);

    FilterAliases NONE = source -> null;
}
