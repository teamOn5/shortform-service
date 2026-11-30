package com.teamon5.livepick.shortform.domain;

public enum ShortformStatus {
  UPLOADED("uploaded"),
  PUBLISHED("published"),
  HIDDEN("hidden");

  private final String value;

  ShortformStatus(String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }

  public static ShortformStatus from(String value) {
    for (ShortformStatus status : values()) {
      if (status.value.equals(value)) {
        return status;
      }
    }
    throw new IllegalArgumentException("알 수 없는 숏폼 상태입니다. status=" + value);
  }
}
