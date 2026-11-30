package com.teamon5.livepick.shortform.infrastructure.persistence;

import com.teamon5.livepick.shortform.domain.ShortformStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ShortformStatusConverter implements AttributeConverter<ShortformStatus, String> {

  @Override
  public String convertToDatabaseColumn(ShortformStatus attribute) {
    if (attribute == null) {
      return null;
    }
    return attribute.value();
  }

  @Override
  public ShortformStatus convertToEntityAttribute(String dbData) {
    if (dbData == null) {
      return null;
    }
    return ShortformStatus.from(dbData);
  }
}
