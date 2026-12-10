package com.teamon5.livepick.shortform.domain;

import java.time.LocalDateTime;

public record ShortformComment(
    Long id,
    Long shortformId,
    Long userId,
    String body,
    boolean visible,
    LocalDateTime createdAt) {
}
