package com.teamon5.livepick.shortform.infrastructure.persistence;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ShortformLikeStatusConverter implements AttributeConverter<ShortformLikeStatus, String> {

  @Override
  public String convertToDatabaseColumn(ShortformLikeStatus attribute) {
    if (attribute == null) {
      return null;
    }
    return attribute.value();
  }

  @Override
  public ShortformLikeStatus convertToEntityAttribute(String dbData) {
    if (dbData == null) {
      return null;
    }
    return ShortformLikeStatus.from(dbData);
  }
}
