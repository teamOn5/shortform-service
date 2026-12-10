package com.teamon5.livepick.shortform.presentation.dto;

import com.teamon5.livepick.shortform.application.command.CreateShortformCommand;
import com.teamon5.livepick.shortform.domain.Shortform;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateShortformRequest(
    @NotNull(message = "판매자 아이디는 필수입니다.")
    @Positive(message = "판매자 아이디는 양수여야 합니다.")
    Long sellerId,

    @NotBlank(message = "제목은 필수입니다.")
    @Size(max = Shortform.MAX_TITLE_LENGTH, message = "제목은 100자 이하여야 합니다.")
    String title,

    @Size(max = Shortform.MAX_DESCRIPTION_LENGTH, message = "설명은 500자 이하여야 합니다.")
    String description,

    @Positive(message = "영상 길이는 1초 이상이어야 합니다.")
    int durationSeconds) {

  public CreateShortformCommand toCommand() {
    return new CreateShortformCommand(sellerId, title, description, durationSeconds);
  }
}
