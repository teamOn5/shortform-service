package com.teamon5.livepick.shortform.domain.exception;

public class NotLikedException extends RuntimeException {

  public NotLikedException() {
    super("좋아요를 누르지 않은 숏폼입니다.");
  }
}
