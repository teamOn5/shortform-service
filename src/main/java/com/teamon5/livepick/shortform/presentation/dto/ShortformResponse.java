package com.teamon5.livepick.shortform.presentation.dto;

import com.teamon5.livepick.shortform.domain.Shortform;
import java.time.LocalDateTime;
import java.util.UUID;

public record ShortformResponse(
    Long id,
    String publicId,
    UUID sellerId,
    String title,
    String description,
    int durationSeconds,
    String status,
    LocalDateTime publishedAt,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    LocalDateTime deletedAt) {

  public static ShortformResponse from(Shortform shortform) {
    return new ShortformResponse(
        shortform.getId(),
        shortform.getPublicId(),
        shortform.getSellerId(),
        shortform.getTitle(),
        shortform.getDescription(),
        shortform.getDurationSeconds(),
        shortform.getStatus().value(),
        shortform.getPublishedAt(),
        shortform.getCreatedAt(),
        shortform.getUpdatedAt(),
        shortform.getDeletedAt());
  }
}
