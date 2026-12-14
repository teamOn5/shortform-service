package com.teamon5.livepick.shortform.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class ShortformLikeId implements Serializable {

  @Column(name = "user_id", nullable = false, length = 36)
  private UUID userId;

  @Column(name = "shortform_id", nullable = false)
  private Long shortformId;

  public ShortformLikeId(UUID userId, Long shortformId) {
    this.userId = userId;
    this.shortformId = shortformId;
  }
}
