package com.teamon5.livepick.shortform.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "shortform_likes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShortformLikeEntity {

  @EmbeddedId
  private ShortformLikeId id;

  @Column(name = "status", nullable = false, length = 16)
  private ShortformLikeStatus status;

  @Column(name = "updated_at", nullable = false, columnDefinition = "datetime(6)")
  private LocalDateTime updatedAt;
}
