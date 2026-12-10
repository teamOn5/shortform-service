package com.teamon5.livepick.shortform.infrastructure.persistence;

public enum ShortformMediaRole {
  VIDEO("video"),
  THUMBNAIL("thumbnail");

  private final String value;

  ShortformMediaRole(String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }

  public static ShortformMediaRole from(String value) {
    for (ShortformMediaRole role : values()) {
      if (role.value.equals(value)) {
        return role;
      }
    }
    throw new IllegalArgumentException("알 수 없는 미디어 역할입니다. role=" + value);
  }
}
