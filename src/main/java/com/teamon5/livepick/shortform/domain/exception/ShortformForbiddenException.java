package com.teamon5.livepick.shortform.domain.exception;

import com.msa.common.core.error.BusinessException;

public class ShortformForbiddenException extends BusinessException {

  public ShortformForbiddenException(ShortformErrorCode errorCode) {
    super(errorCode);
  }
}
