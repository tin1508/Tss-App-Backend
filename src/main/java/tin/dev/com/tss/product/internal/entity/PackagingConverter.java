package tin.dev.com.tss.product.internal.entity;

import java.util.List;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class PackagingConverter implements AttributeConverter<List<String>, String> {
    public String convertToDatabaseColumn(List<String> lines) {
        return lines == null || lines.isEmpty() ? null : String.join("\n", lines);
    }

    public List<String> convertToEntityAttribute(String value) {
        return value == null
                ? List.of()
                : value.lines().map(String::strip).filter(s -> !s.isEmpty()).toList();
    }
}
