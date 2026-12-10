package com.teamon5.livepick.shortform.presentation.dto;

import com.teamon5.livepick.shortform.application.command.UpdateShortformCommand;
import com.teamon5.livepick.shortform.domain.Shortform;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateShortformRequest(
    @NotBlank(message = "제목은 필수입니다.")
    @Size(max = Shortform.MAX_TITLE_LENGTH, message = "제목은 100자 이하여야 합니다.")
    String title,

    @Size(max = Shortform.MAX_DESCRIPTION_LENGTH, message = "설명은 500자 이하여야 합니다.")
    String description) {

  public UpdateShortformCommand toCommand() {
    return new UpdateShortformCommand(title, description);
  }
}
