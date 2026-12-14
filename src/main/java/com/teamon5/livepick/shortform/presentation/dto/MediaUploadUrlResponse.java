package com.teamon5.livepick.shortform.presentation.dto;

import com.teamon5.livepick.shortform.application.ShortformMediaService.UploadTicket;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.Map;

public record MediaUploadUrlResponse(
    @Schema(description = "미디어 id. 업로드 완료와 숏폼 등록에 쓴다") Long mediaId,
    @Schema(description = "S3 presigned URL. 이 주소로 파일 본문을 PUT 한다") String uploadUrl,
    @Schema(description = "업로드 메서드", example = "PUT") String method,
    @Schema(description = "PUT 할 때 그대로 넣어야 하는 헤더") Map<String, String> headers,
    @Schema(description = "uploadUrl 만료 시각") LocalDateTime expiresAt) {

  public static MediaUploadUrlResponse from(UploadTicket ticket) {
    return new MediaUploadUrlResponse(
        ticket.mediaId(), ticket.uploadUrl(), "PUT", ticket.headers(), ticket.expiresAt());
  }
}
