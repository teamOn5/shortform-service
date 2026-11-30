package com.teamon5.livepick.shortform.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "shortform_skus")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShortformSkuEntity {

  @EmbeddedId
  private ShortformSkuId id;

  @Column(name = "sort_order", nullable = false)
  private int sortOrder;
}
