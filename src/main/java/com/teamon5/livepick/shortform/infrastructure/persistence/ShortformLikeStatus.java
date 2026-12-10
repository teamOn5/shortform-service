package com.teamon5.livepick.shortform.infrastructure.persistence;

public enum ShortformLikeStatus {
  ACTIVE("active"),
  CANCELED("canceled");

  private final String value;

  ShortformLikeStatus(String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }

  public static ShortformLikeStatus from(String value) {
    for (ShortformLikeStatus status : values()) {
      if (status.value.equals(value)) {
        return status;
      }
    }
    throw new IllegalArgumentException("알 수 없는 좋아요 상태입니다. status=" + value);
  }
}
