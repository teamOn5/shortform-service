package com.teamon5.livepick.shortform.domain.exception;

public class CommentNotFoundException extends RuntimeException {

  public CommentNotFoundException() {
    super("댓글을 찾을 수 없습니다.");
  }
}
