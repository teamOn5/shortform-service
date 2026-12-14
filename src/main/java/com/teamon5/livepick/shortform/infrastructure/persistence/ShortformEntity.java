package com.teamon5.livepick.shortform.infrastructure.persistence;

import com.teamon5.livepick.shortform.domain.Shortform;
import com.teamon5.livepick.shortform.domain.ShortformStatus;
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

@Entity
@Table(
    name = "shortforms",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_shortforms_public_id", columnNames = "public_id")
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShortformEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "public_id", nullable = false, columnDefinition = "char(36)")
  private String publicId;

  @Column(name = "seller_id", nullable = false, length = 36)
  private UUID sellerId;

  @Column(name = "title", nullable = false, length = 100)
  private String title;

  @Column(name = "description", length = 500)
  private String description;

  @Column(name = "duration_seconds", nullable = false)
  private int durationSeconds;

  @Column(name = "status", nullable = false, length = 16)
  private ShortformStatus status;

  @Column(name = "published_at", columnDefinition = "datetime(6)")
  private LocalDateTime publishedAt;

  @Column(name = "created_at", nullable = false, columnDefinition = "datetime(6)")
  private LocalDateTime createdAt;

  @Column(name = "updated_at", nullable = false, columnDefinition = "datetime(6)")
  private LocalDateTime updatedAt;

  @Column(name = "deleted_at", columnDefinition = "datetime(6)")
  private LocalDateTime deletedAt;

  static ShortformEntity from(Shortform shortform) {
    ShortformEntity entity = new ShortformEntity();
    entity.publicId = shortform.getPublicId();
    entity.sellerId = shortform.getSellerId();
    entity.createdAt = shortform.getCreatedAt();
    entity.apply(shortform);
    return entity;
  }

  void apply(Shortform shortform) {
    this.title = shortform.getTitle();
    this.description = shortform.getDescription();
    this.durationSeconds = shortform.getDurationSeconds();
    this.status = shortform.getStatus();
    this.publishedAt = shortform.getPublishedAt();
    this.updatedAt = shortform.getUpdatedAt();
    this.deletedAt = shortform.getDeletedAt();
  }

  Shortform toDomain() {
    return Shortform.restore(
        id,
        publicId,
        sellerId,
        title,
        description,
        durationSeconds,
        status,
        publishedAt,
        createdAt,
        updatedAt,
        deletedAt);
  }
}
