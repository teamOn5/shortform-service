package com.teamon5.livepick.shortform.presentation.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "조회수 증가 결과. shortform_stats.view_count")
public record ViewCountResponse(
    @Schema(description = "증가 이후 조회수") long viewCount) {
}
