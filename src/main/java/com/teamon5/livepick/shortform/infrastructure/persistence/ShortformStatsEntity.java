package com.teamon5.livepick.shortform.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "shortform_stats")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShortformStatsEntity {

  @Id
  @Column(name = "shortform_id", nullable = false)
  private Long shortformId;

  @Column(name = "like_count", nullable = false)
  private int likeCount;

  @Column(name = "comment_count", nullable = false)
  private int commentCount;

  @Column(name = "view_count", nullable = false)
  private long viewCount;

  @Column(name = "updated_at", nullable = false, columnDefinition = "datetime(6)")
  private LocalDateTime updatedAt;

  public static ShortformStatsEntity create(Long shortformId) {
    ShortformStatsEntity stats = new ShortformStatsEntity();
    stats.shortformId = shortformId;
    stats.likeCount = 0;
    stats.commentCount = 0;
    stats.viewCount = 0L;
    stats.updatedAt = LocalDateTime.now();
    return stats;
  }
}
