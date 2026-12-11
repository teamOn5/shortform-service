package com.teamon5.livepick.shortform.domain.exception;

import com.msa.common.core.error.BusinessException;

public class InvalidShortformException extends BusinessException {

  public InvalidShortformException(String message) {
    super(ShortformErrorCode.INVALID_SHORTFORM, message);
  }
}
