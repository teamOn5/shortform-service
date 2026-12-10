package com.teamon5.livepick.shortform.presentation.dto;

import com.teamon5.livepick.shortform.domain.ShortformComment;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "댓글 작성")
public record CreateCommentRequest(
    @Schema(description = "댓글 내용. 앞뒤 공백을 뺀 뒤 1~" + ShortformComment.MAX_BODY_LENGTH + "자")
    @NotBlank(message = "댓글은 필수입니다.")
    @Size(max = ShortformComment.MAX_BODY_LENGTH, message = ShortformComment.LENGTH_MESSAGE)
    String body) {
}
