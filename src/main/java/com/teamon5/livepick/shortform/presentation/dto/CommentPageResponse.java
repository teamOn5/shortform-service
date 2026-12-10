package com.teamon5.livepick.shortform.presentation.dto;

import com.teamon5.livepick.shortform.application.ShortformCommentService.CommentPage;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "댓글 목록 한 페이지")
public record CommentPageResponse(
    @Schema(description = "visible 댓글. 최신순") List<CommentResponse> comments,
    @Schema(description = "다음 페이지가 있으면 true") boolean hasNext) {

  public static CommentPageResponse from(CommentPage page) {
    return new CommentPageResponse(
        page.comments().stream().map(CommentResponse::from).toList(),
        page.hasNext());
  }
}
