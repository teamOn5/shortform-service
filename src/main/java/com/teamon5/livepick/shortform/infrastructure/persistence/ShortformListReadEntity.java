package com.teamon5.livepick.shortform.infrastructure.persistence;

import com.teamon5.livepick.shortform.domain.ShortformStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "shortform_list_read")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShortformListReadEntity {

  @Id
  @Column(name = "shortform_id", nullable = false)
  private Long shortformId;

  @Column(name = "public_id", nullable = false, columnDefinition = "char(36)")
  private String publicId;

  @Column(name = "seller_id", nullable = false, length = 36)
  private UUID sellerId;

  @Column(name = "title", nullable = false, length = 100)
  private String title;

  @Column(name = "thumbnail_url", length = 500)
  private String thumbnailUrl;

  @Column(name = "status", nullable = false, length = 16)
  private ShortformStatus status;

  @Column(name = "duration_seconds", nullable = false)
  private int durationSeconds;

  @Column(name = "like_count", nullable = false)
  private int likeCount;

  @Column(name = "comment_count", nullable = false)
  private int commentCount;

  @Column(name = "published_at", columnDefinition = "datetime(6)")
  private LocalDateTime publishedAt;

  @Column(name = "updated_at", nullable = false, columnDefinition = "datetime(6)")
  private LocalDateTime updatedAt;
}
