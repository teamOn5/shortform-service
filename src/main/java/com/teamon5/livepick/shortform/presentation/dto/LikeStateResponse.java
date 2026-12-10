package com.teamon5.livepick.shortform.presentation.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "좋아요 결과. shortform_stats.like_count")
public record LikeStateResponse(
    @Schema(description = "이 요청 이후 내가 좋아요를 누른 상태인지") boolean liked,
    @Schema(description = "증가 또는 감소 이후 좋아요 수") int likeCount) {
}
