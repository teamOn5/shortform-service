package com.teamon5.livepick.shortform.domain;

import com.msa.common.core.type.MediaType;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * S3에 올린 미디어 파일의 메타데이터. 파일 자체는 S3에 있고, 여기에는 위치(objectKey)와 확인용 정보만 둔다.
 * id가 프론트에 내려가는 mediaId이고, 숏폼 연결 테이블(shortform_media.media_id)이 이 값을 가리킨다.
 */
public record ShortformMediaFile(
    Long id,
    UUID uploaderId,
    MediaType mediaType,
    MediaFileStatus status,
    String originalFileName,
    String objectKey,
    String contentType,
    long fileSize,
    LocalDateTime uploadExpiresAt,
    LocalDateTime completedAt,
    LocalDateTime createdAt) {

  public boolean isUploadedBy(UUID userId) {
    return Objects.equals(uploaderId, userId);
  }

  public boolean isCompleted() {
    return status == MediaFileStatus.COMPLETED;
  }
}
