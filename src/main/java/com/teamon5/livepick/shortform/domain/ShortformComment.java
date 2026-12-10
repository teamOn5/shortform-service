package com.teamon5.livepick.shortform.domain;

import java.time.LocalDateTime;

public record ShortformComment(
    Long id,
    Long shortformId,
    Long userId,
    String body,
    boolean visible,
    LocalDateTime createdAt) {

  public static final int MAX_BODY_LENGTH = 1000;
  public static final String LENGTH_MESSAGE = "댓글은 1~" + MAX_BODY_LENGTH + "자입니다.";
}
