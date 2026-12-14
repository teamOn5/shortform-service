package com.teamon5.livepick.shortform.presentation;

import com.teamon5.livepick.shortform.application.ShortformCommentService;
import com.teamon5.livepick.shortform.domain.ShortformComment;
import com.teamon5.livepick.shortform.presentation.dto.CommentPageResponse;
import com.teamon5.livepick.shortform.presentation.dto.CommentResponse;
import com.teamon5.livepick.shortform.presentation.dto.CreateCommentRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@Tag(name = "숏폼 댓글", description = "공개 숏폼의 댓글 목록·작성·삭제. "
    + "Gateway 경유 경로도 /api/shortforms/{shortformId}/comments 로 같다. "
    + "댓글 수는 shortform_stats.comment_count를 UPDATE로 증감한다. "
    + "삭제는 행을 지우지 않고 status를 deleted로 바꾼다.")
@RestController
@RequestMapping("/api/shortforms/{shortformId}/comments")
@RequiredArgsConstructor
public class ShortformCommentController {

  private final ShortformCommentService commentService;

  @Operation(summary = "댓글 목록", description = "로그인 없이 조회한다. "
      + "status가 visible인 댓글만 최신순(created_at desc, id desc)이다. "
      + "공개된 숏폼만 가능하고, 없거나 삭제된 숏폼은 404다. "
      + "page는 0부터이고, page와 size를 곱해도 int 범위를 넘지 않도록 page 상한이 있다. "
      + "size 기본 20, 최대 50.")
  @GetMapping
  public ResponseEntity<ApiResponse<CommentPageResponse>> list(
      @Parameter(description = "shortforms.id") @PathVariable Long shortformId,
      @Parameter(description = "페이지 번호. 0부터") @RequestParam(name = "page", defaultValue = "0") int page,
      @Parameter(description = "페이지 크기. 기본 20, 최대 50")
      @RequestParam(name = "size", defaultValue = "20") int size) {
    return ApiResponses.ok(CommentPageResponse.from(commentService.list(shortformId, page, size)));
  }

  @Operation(summary = "댓글 작성", description = "공개된 숏폼만 작성할 수 있다. "
      + "내용은 공백 제거 후 1~" + ShortformComment.MAX_BODY_LENGTH + "자. "
      + "X-User-Id가 없거나 0 이하면 401. "
      + "작성되면 comment_count를 1 더한다.")
  @PostMapping
  public ResponseEntity<ApiResponse<CommentResponse>> write(
      @Parameter(description = "shortforms.id") @PathVariable Long shortformId,
      @Parameter(description = "로그인 계정 UUID. Gateway 헤더 X-User-Id")
      @RequestHeader(name = "X-User-Id", required = false) UUID userId,
      @Valid @RequestBody CreateCommentRequest request) {
    return ApiResponses.created(
        CommentResponse.from(commentService.write(shortformId, userId, request.body())));
  }

  @Operation(summary = "댓글 삭제", description = "본인 댓글만 삭제할 수 있다. 남의 댓글은 403. "
      + "없거나 다른 숏폼의 댓글이거나 이미 deleted면 404. "
      + "visible 행만 deleted로 바꾸고, 바뀐 행이 1일 때만 comment_count를 1 뺀다. "
      + "성공하면 200과 data가 null인 공통 응답이다.")
  @DeleteMapping("/{commentId}")
  public ResponseEntity<ApiResponse<Void>> delete(
      @Parameter(description = "shortforms.id") @PathVariable Long shortformId,
      @Parameter(description = "shortform_comments.id") @PathVariable Long commentId,
      @Parameter(description = "로그인 계정 UUID. Gateway 헤더 X-User-Id")
      @RequestHeader(name = "X-User-Id", required = false) UUID userId) {
    commentService.delete(shortformId, commentId, userId);
    return ApiResponses.ok();
  }
}
