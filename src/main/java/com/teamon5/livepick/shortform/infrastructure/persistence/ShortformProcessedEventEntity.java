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
@Table(name = "shortform_processed_events")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShortformProcessedEventEntity {

  @Id
  @Column(name = "event_id", nullable = false, columnDefinition = "char(36)")
  private String eventId;

  @Column(name = "event_type", nullable = false, length = 128)
  private String eventType;

  @Column(name = "processed_at", nullable = false, columnDefinition = "datetime(6)")
  private LocalDateTime processedAt;
}
