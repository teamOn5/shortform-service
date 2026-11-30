package com.teamon5.livepick.shortform.infrastructure.persistence;

public enum ShortformCommentStatus {
  VISIBLE("visible"),
  HIDDEN("hidden"),
  DELETED("deleted");

  private final String value;

  ShortformCommentStatus(String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }

  public static ShortformCommentStatus from(String value) {
    for (ShortformCommentStatus status : values()) {
      if (status.value.equals(value)) {
        return status;
      }
    }
    throw new IllegalArgumentException("알 수 없는 댓글 상태입니다. status=" + value);
  }
}
