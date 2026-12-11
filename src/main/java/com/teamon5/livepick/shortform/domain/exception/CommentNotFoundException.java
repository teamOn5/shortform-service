package com.teamon5.livepick.shortform.domain.exception;

import com.msa.common.core.error.BusinessException;

public class CommentNotFoundException extends BusinessException {

  public CommentNotFoundException() {
    super(ShortformErrorCode.COMMENT_NOT_FOUND);
  }
}
