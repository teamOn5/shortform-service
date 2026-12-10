package com.teamon5.livepick.shortform.infrastructure.persistence;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ShortformCommentStatusConverter implements AttributeConverter<ShortformCommentStatus, String> {

  @Override
  public String convertToDatabaseColumn(ShortformCommentStatus attribute) {
    if (attribute == null) {
      return null;
    }
    return attribute.value();
  }

  @Override
  public ShortformCommentStatus convertToEntityAttribute(String dbData) {
    if (dbData == null) {
      return null;
    }
    return ShortformCommentStatus.from(dbData);
  }
}
