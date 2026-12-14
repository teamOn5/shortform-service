package com.teamon5.livepick.shortform.infrastructure.persistence;

import com.msa.common.core.type.MediaType;
import com.teamon5.livepick.shortform.domain.MediaFileStatus;
import com.teamon5.livepick.shortform.domain.ShortformMediaFile;
import com.teamon5.livepick.shortform.domain.ShortformMediaFileRepository;
import com.teamon5.livepick.shortform.domain.ShortformStatus;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ShortformMediaFileRepositoryImpl implements ShortformMediaFileRepository {

  private final ShortformMediaFileJpaRepository jpaRepository;
  private final ShortformMediaJpaRepository linkJpaRepository;

  @Override
  public boolean isLinkedToPublishedShortform(Long mediaId) {
    return linkJpaRepository.existsLinkedShortform(mediaId, ShortformStatus.PUBLISHED);
  }

  @Override
  public ShortformMediaFile savePending(
      UUID uploaderId,
      MediaType mediaType,
      String originalFileName,
      String objectKey,
      String contentType,
      long fileSize,
      LocalDateTime uploadExpiresAt) {
    ShortformMediaFileEntity saved = jpaRepository.saveAndFlush(ShortformMediaFileEntity.pending(
        uploaderId,
        mediaType.name().toLowerCase(Locale.ROOT),
        originalFileName,
        objectKey,
        contentType,
        fileSize,
        uploadExpiresAt,
        LocalDateTime.now()));
    return toDomain(saved);
  }

  @Override
  public Optional<ShortformMediaFile> findById(Long mediaId) {
    return jpaRepository.findById(mediaId).map(this::toDomain);
  }

  @Override
  public boolean markCompleted(Long mediaId, LocalDateTime now) {
    return jpaRepository.markCompleted(mediaId, now) == 1;
  }

  private ShortformMediaFile toDomain(ShortformMediaFileEntity entity) {
    return new ShortformMediaFile(
        entity.getId(),
        entity.getUploaderId(),
        MediaType.valueOf(entity.getMediaType().toUpperCase(Locale.ROOT)),
        MediaFileStatus.from(entity.getStatus()),
        entity.getOriginalFileName(),
        entity.getObjectKey(),
        entity.getContentType(),
        entity.getFileSize(),
        entity.getUploadExpiresAt(),
        entity.getCompletedAt(),
        entity.getCreatedAt());
  }
}
