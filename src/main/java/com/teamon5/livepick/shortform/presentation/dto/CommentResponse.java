package com.teamon5.livepick.shortform.presentation.dto;

import com.teamon5.livepick.shortform.domain.ShortformComment;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "댓글")
public record CommentResponse(
    @Schema(description = "shortform_comments.id") Long id,
    @Schema(description = "작성자 계정 UUID") UUID userId,
    @Schema(description = "댓글 내용") String body,
    @Schema(description = "작성 시각") LocalDateTime createdAt) {

  public static CommentResponse from(ShortformComment comment) {
    return new CommentResponse(comment.id(), comment.userId(), comment.body(), comment.createdAt());
  }
}
