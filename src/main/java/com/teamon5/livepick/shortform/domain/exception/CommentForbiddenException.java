package com.teamon5.livepick.shortform.domain.exception;

import com.msa.common.core.error.BusinessException;

public class CommentForbiddenException extends BusinessException {

  public CommentForbiddenException() {
    super(ShortformErrorCode.COMMENT_FORBIDDEN);
  }
}
