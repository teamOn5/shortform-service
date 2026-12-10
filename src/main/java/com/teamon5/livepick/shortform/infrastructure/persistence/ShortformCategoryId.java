package com.teamon5.livepick.shortform.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class ShortformCategoryId implements Serializable {

  @Column(name = "category_id", nullable = false)
  private Long categoryId;

  @Column(name = "primary_marker", nullable = false)
  private Long primaryMarker;

  @Column(name = "shortform_id", nullable = false)
  private Long shortformId;
}
