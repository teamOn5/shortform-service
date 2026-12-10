package com.teamon5.livepick.shortform.application.command;

public record CreateShortformCommand(
    Long sellerId,
    String title,
    String description,
    int durationSeconds) {
}
