package com.teamon5.livepick.shortform.infrastructure.persistence;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ShortformMediaRoleConverter implements AttributeConverter<ShortformMediaRole, String> {

  @Override
  public String convertToDatabaseColumn(ShortformMediaRole attribute) {
    if (attribute == null) {
      return null;
    }
    return attribute.value();
  }

  @Override
  public ShortformMediaRole convertToEntityAttribute(String dbData) {
    if (dbData == null) {
      return null;
    }
    return ShortformMediaRole.from(dbData);
  }
}
