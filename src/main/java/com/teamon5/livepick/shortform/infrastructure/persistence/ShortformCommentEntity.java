package com.teamon5.livepick.shortform.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "shortform_comments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShortformCommentEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "shortform_id", nullable = false)
  private Long shortformId;

  @Column(name = "user_id", nullable = false, length = 36)
  private UUID userId;

  @Column(name = "body", nullable = false, length = 1000)
  private String body;

  @Column(name = "status", nullable = false, length = 16)
  private ShortformCommentStatus status;

  @Column(name = "created_at", nullable = false, columnDefinition = "datetime(6)")
  private LocalDateTime createdAt;

  @Column(name = "updated_at", nullable = false, columnDefinition = "datetime(6)")
  private LocalDateTime updatedAt;

  public static ShortformCommentEntity create(Long shortformId, UUID userId, String body) {
    ShortformCommentEntity comment = new ShortformCommentEntity();
    comment.shortformId = shortformId;
    comment.userId = userId;
    comment.body = body;
    comment.status = ShortformCommentStatus.VISIBLE;
    LocalDateTime now = LocalDateTime.now();
    comment.createdAt = now;
    comment.updatedAt = now;
    return comment;
  }
}
