package com.teamon5.livepick.shortform.domain.exception;

public class CommentForbiddenException extends RuntimeException {

  public CommentForbiddenException() {
    super("내 댓글만 삭제할 수 있습니다.");
  }
}
