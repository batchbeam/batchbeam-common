package com.batchbeam.common.campaign;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

public enum AudienceMode {
    MANUAL, FILTER, ALL;

    @Converter(autoApply = true)
    public static class PersistenceConverter implements AttributeConverter<AudienceMode, String> {

        @Override
        public String convertToDatabaseColumn(AudienceMode mode) {
            return mode == null ? null : mode.name().toLowerCase();
        }

        @Override
        public AudienceMode convertToEntityAttribute(String value) {
            return value == null ? null : AudienceMode.valueOf(value.toUpperCase());
        }
    }
}
