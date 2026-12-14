package com.teamon5.livepick.shortform.application.command;

public record CreateShortformCommand(
    String title,
    String description,
    int durationSeconds) {
}
