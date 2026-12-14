package com.teamon5.livepick.shortform.presentation.dto;

import com.teamon5.livepick.shortform.domain.ShortformMediaFile;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Locale;

public record MediaResponse(
    @Schema(description = "미디어 id") Long mediaId,
    @Schema(description = "image 또는 video") String mediaType,
    @Schema(description = "pending 또는 completed") String status,
    @Schema(description = "파일 형식") String contentType,
    @Schema(description = "바이트 단위 크기") long fileSize,
    @Schema(description = "조회 주소. S3 주소 대신 이 주소를 쓰면 서버가 S3로 리다이렉트한다",
        example = "/api/shortforms/media/1") String url) {

  public static MediaResponse from(ShortformMediaFile media) {
    return new MediaResponse(
        media.id(),
        media.mediaType().name().toLowerCase(Locale.ROOT),
        media.status().value(),
        media.contentType(),
        media.fileSize(),
        "/api/shortforms/media/" + media.id());
  }
}
