package com.teamon5.livepick.shortform.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "shortform_media",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_shortform_media_role_marker", columnNames = "role_marker")
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShortformMediaEntity {

  @EmbeddedId
  private ShortformMediaId id;

  @Column(name = "role", nullable = false, length = 16)
  private ShortformMediaRole role;

  @Column(name = "role_marker", length = 48)
  private String roleMarker;
}
