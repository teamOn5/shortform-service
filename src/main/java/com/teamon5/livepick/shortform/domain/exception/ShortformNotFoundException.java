package com.teamon5.livepick.shortform.domain.exception;

public class ShortformNotFoundException extends RuntimeException {

  public ShortformNotFoundException(Long shortformId) {
    super("숏폼을 찾을 수 없습니다. id=" + shortformId);
  }
}
