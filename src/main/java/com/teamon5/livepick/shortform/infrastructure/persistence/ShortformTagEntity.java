package com.teamon5.livepick.shortform.infrastructure.persistence;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "shortform_tags")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShortformTagEntity {

  @EmbeddedId
  private ShortformTagId id;
}
