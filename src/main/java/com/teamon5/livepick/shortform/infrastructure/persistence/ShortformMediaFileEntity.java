package com.teamon5.livepick.shortform.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * S3에 올린 미디어 파일 메타데이터. id가 mediaId이고 shortform_media.media_id가 이 값을 가리킨다.
 * media_type은 image/video, status는 pending/completed를 소문자로 저장한다.
 */
@Entity
@Table(
    name = "shortform_media_files",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_shortform_media_files_object_key", columnNames = "object_key")
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShortformMediaFileEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "uploader_id", nullable = false, length = 36)
  private UUID uploaderId;

  @Column(name = "media_type", nullable = false, length = 16)
  private String mediaType;

  @Column(name = "status", nullable = false, length = 16)
  private String status;

  @Column(name = "original_file_name", nullable = false, length = 255)
  private String originalFileName;

  @Column(name = "object_key", nullable = false, length = 255)
  private String objectKey;

  @Column(name = "content_type", nullable = false, length = 100)
  private String contentType;

  @Column(name = "file_size", nullable = false)
  private long fileSize;

  @Column(name = "upload_expires_at", nullable = false, columnDefinition = "datetime(6)")
  private LocalDateTime uploadExpiresAt;

  @Column(name = "completed_at", columnDefinition = "datetime(6)")
  private LocalDateTime completedAt;

  @Column(name = "created_at", nullable = false, columnDefinition = "datetime(6)")
  private LocalDateTime createdAt;

  @Column(name = "updated_at", nullable = false, columnDefinition = "datetime(6)")
  private LocalDateTime updatedAt;

  public static ShortformMediaFileEntity pending(
      UUID uploaderId,
      String mediaType,
      String originalFileName,
      String objectKey,
      String contentType,
      long fileSize,
      LocalDateTime uploadExpiresAt,
      LocalDateTime now) {
    ShortformMediaFileEntity file = new ShortformMediaFileEntity();
    file.uploaderId = uploaderId;
    file.mediaType = mediaType;
    file.status = "pending";
    file.originalFileName = originalFileName;
    file.objectKey = objectKey;
    file.contentType = contentType;
    file.fileSize = fileSize;
    file.uploadExpiresAt = uploadExpiresAt;
    file.createdAt = now;
    file.updatedAt = now;
    return file;
  }
}
