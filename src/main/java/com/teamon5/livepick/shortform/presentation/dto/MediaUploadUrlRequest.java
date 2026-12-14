package com.teamon5.livepick.shortform.presentation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MediaUploadUrlRequest(
    @Schema(description = "원본 파일 이름", example = "clip.mp4")
    @NotBlank @Size(max = 255) String fileName,
    @Schema(description = "파일 형식. image/jpeg, image/png, image/webp, video/mp4, video/quicktime, video/webm",
        example = "video/mp4")
    @NotBlank @Size(max = 100) String contentType,
    @Schema(description = "바이트 단위 파일 크기. 이미지 10MB, 영상 300MB까지", example = "1048576")
    @NotNull @Positive Long fileSize) {
}
