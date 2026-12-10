package com.teamon5.livepick.shortform.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(
    name = "shortform_categories",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_shortform_categories_primary_marker", columnNames = "primary_marker")
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShortformCategoryEntity {

  @EmbeddedId
  private ShortformCategoryId id;

  @JdbcTypeCode(SqlTypes.TINYINT)
  @Column(name = "is_primary", nullable = false, columnDefinition = "tinyint")
  private boolean primary;
}
