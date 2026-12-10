package io.github.jasrodis.blueprint.customer.infrastructure.persistence.hibernate;

import io.github.jasrodis.blueprint.customer.domain.CustomerId;
import org.springframework.util.StringUtils;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class CustomerIdAttributeConverter implements AttributeConverter<CustomerId, String> {
    @Override
    public String convertToDatabaseColumn(CustomerId attribute) {
        return attribute != null ? attribute.value().toString() : null;
    }

    @Override
    public CustomerId convertToEntityAttribute(String dbData) {
        return StringUtils.hasText(dbData) ? CustomerId.parse(dbData) : null;
    }
}
