package com.teamon5.livepick.shortform.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "shortform_live_clips")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShortformLiveClipEntity {

  @Id
  @Column(name = "shortform_id", nullable = false)
  private Long shortformId;

  @Column(name = "live_id", nullable = false)
  private Long liveId;

  @Column(name = "clip_start_seconds", nullable = false)
  private int clipStartSeconds;

  @Column(name = "clip_end_seconds", nullable = false)
  private int clipEndSeconds;
}
