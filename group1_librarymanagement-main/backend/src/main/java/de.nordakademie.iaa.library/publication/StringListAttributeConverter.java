package de.nordakademie.iaa.library.publication;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Converter
public class StringListAttributeConverter implements AttributeConverter<List<String>, String> {

    private static final String SEPARATOR = "|";

    @Override
    public String convertToDatabaseColumn(List<String> attribute) {
        if (attribute == null || attribute.isEmpty()) {
            return "";
        }
        return attribute.stream()
                .map(StringListAttributeConverter::sanitise)
                .filter(value -> !value.isEmpty())
                .collect(Collectors.joining(SEPARATOR));
    }

    @Override
    public List<String> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return List.of();
        }
        return Arrays.stream(dbData.split("\\|"))
                .map(StringListAttributeConverter::sanitise)
                .filter(value -> !value.isEmpty())
                .toList();
    }

    private static String sanitise(String value) {
        return value == null ? "" : value.trim();
    }
}
