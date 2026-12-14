package com.teamon5.livepick.shortform.domain;

import com.teamon5.livepick.shortform.domain.exception.IllegalShortformStateException;
import com.teamon5.livepick.shortform.domain.exception.InvalidShortformException;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;

@Getter
public final class Shortform {

  public static final int MAX_TITLE_LENGTH = 100;
  public static final int MAX_DESCRIPTION_LENGTH = 500;

  private Long id;
  private String publicId;
  private UUID sellerId;
  private String title;
  private String description;
  private int durationSeconds;
  private ShortformStatus status;
  private LocalDateTime publishedAt;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private LocalDateTime deletedAt;

  private Shortform(
      Long id,
      String publicId,
      UUID sellerId,
      String title,
      String description,
      int durationSeconds,
      ShortformStatus status,
      LocalDateTime publishedAt,
      LocalDateTime createdAt,
      LocalDateTime updatedAt,
      LocalDateTime deletedAt) {
    this.id = id;
    this.publicId = publicId;
    this.sellerId = sellerId;
    this.title = title;
    this.description = description;
    this.durationSeconds = durationSeconds;
    this.status = status;
    this.publishedAt = publishedAt;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
    this.deletedAt = deletedAt;
  }

  public static Shortform create(
      UUID sellerId,
      String title,
      String description,
      int durationSeconds) {
    LocalDateTime now = LocalDateTime.now();
    return new Shortform(
        null,
        UUID.randomUUID().toString(),
        requireSellerId(sellerId),
        requireTitle(title),
        normalizeDescription(description),
        requireDuration(durationSeconds),
        ShortformStatus.UPLOADED,
        null,
        now,
        now,
        null);
  }

  public static Shortform restore(
      Long id,
      String publicId,
      UUID sellerId,
      String title,
      String description,
      int durationSeconds,
      ShortformStatus status,
      LocalDateTime publishedAt,
      LocalDateTime createdAt,
      LocalDateTime updatedAt,
      LocalDateTime deletedAt) {
    if (status == null) {
      throw new InvalidShortformException("상태는 필수입니다.");
    }
    if (status == ShortformStatus.UPLOADED && publishedAt != null) {
      throw new IllegalShortformStateException("업로드 상태의 숏폼에는 공개 시각이 없어야 합니다.");
    }
    if ((status == ShortformStatus.PUBLISHED || status == ShortformStatus.HIDDEN)
        && publishedAt == null) {
      throw new IllegalShortformStateException("발행되었거나 숨긴 숏폼에는 공개 시각이 필요합니다.");
    }
    return new Shortform(
        id,
        publicId,
        requireSellerId(sellerId),
        title,
        description,
        durationSeconds,
        status,
        publishedAt,
        createdAt,
        updatedAt,
        deletedAt);
  }

  public boolean isOwnedBy(UUID userId) {
    return sellerId.equals(userId);
  }

  public boolean isPublished() {
    return status == ShortformStatus.PUBLISHED;
  }

  public void changeInfo(String title, String description) {
    ensureNotDeleted();
    String changedTitle = requireTitle(title);
    String changedDescription = normalizeDescription(description);
    this.title = changedTitle;
    this.description = changedDescription;
    touch();
  }

  public void publish() {
    ensureNotDeleted();
    if (status != ShortformStatus.UPLOADED && status != ShortformStatus.HIDDEN) {
      throw new IllegalShortformStateException("발행할 수 없는 상태입니다. 현재 상태=" + status.value());
    }
    LocalDateTime now = LocalDateTime.now();
    this.status = ShortformStatus.PUBLISHED;
    if (this.publishedAt == null) {
      this.publishedAt = now;
    }
    this.updatedAt = now;
  }

  public void hide() {
    ensureNotDeleted();
    if (status != ShortformStatus.PUBLISHED) {
      throw new IllegalShortformStateException("숨길 수 없는 상태입니다. 현재 상태=" + status.value());
    }
    this.status = ShortformStatus.HIDDEN;
    touch();
  }

  private void ensureNotDeleted() {
    if (deletedAt != null) {
      throw new IllegalShortformStateException("삭제된 숏폼은 변경할 수 없습니다.");
    }
  }

  private void touch() {
    this.updatedAt = LocalDateTime.now();
  }

  private static UUID requireSellerId(UUID sellerId) {
    if (sellerId == null) {
      throw new InvalidShortformException("판매자 아이디는 필수입니다.");
    }
    return sellerId;
  }

  private static String requireTitle(String title) {
    if (title == null || title.isBlank()) {
      throw new InvalidShortformException("제목은 필수입니다.");
    }
    String trimmed = title.trim();
    if (trimmed.isEmpty()) {
      throw new InvalidShortformException("제목은 필수입니다.");
    }
    if (trimmed.length() > MAX_TITLE_LENGTH) {
      throw new InvalidShortformException("제목은 " + MAX_TITLE_LENGTH + "자 이하여야 합니다.");
    }
    return trimmed;
  }

  private static String normalizeDescription(String description) {
    if (description == null || description.isBlank()) {
      return null;
    }
    String trimmed = description.trim();
    if (trimmed.length() > MAX_DESCRIPTION_LENGTH) {
      throw new InvalidShortformException("설명은 " + MAX_DESCRIPTION_LENGTH + "자 이하여야 합니다.");
    }
    return trimmed;
  }

  private static int requireDuration(int durationSeconds) {
    if (durationSeconds <= 0) {
      throw new InvalidShortformException("영상 길이는 1초 이상이어야 합니다.");
    }
    return durationSeconds;
  }
}
