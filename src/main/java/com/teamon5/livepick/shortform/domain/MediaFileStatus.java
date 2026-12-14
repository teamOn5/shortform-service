package com.teamon5.livepick.shortform.domain;

/**
 * 미디어 파일 상태. pending은 업로드 URL만 발급한 상태이고,
 * completed는 S3에 실제 파일이 있는 것까지 확인한 상태다. completed만 조회된다.
 */
public enum MediaFileStatus {
  PENDING("pending"),
  COMPLETED("completed");

  private final String value;

  MediaFileStatus(String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }

  public static MediaFileStatus from(String value) {
    for (MediaFileStatus status : values()) {
      if (status.value.equals(value)) {
        return status;
      }
    }
    throw new IllegalArgumentException("알 수 없는 미디어 상태입니다. status=" + value);
  }
}
