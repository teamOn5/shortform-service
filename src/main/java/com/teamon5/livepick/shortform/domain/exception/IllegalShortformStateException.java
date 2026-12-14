package com.teamon5.livepick.shortform.domain.exception;

import com.msa.common.core.error.BusinessException;

public class IllegalShortformStateException extends BusinessException {

  public IllegalShortformStateException(String message) {
    super(ShortformErrorCode.ILLEGAL_SHORTFORM_STATE, message);
  }
}
