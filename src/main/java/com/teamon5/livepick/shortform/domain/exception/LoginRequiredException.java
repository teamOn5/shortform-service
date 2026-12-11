package com.teamon5.livepick.shortform.domain.exception;

import com.msa.common.core.error.BusinessException;

public class LoginRequiredException extends BusinessException {

  public LoginRequiredException() {
    super(ShortformErrorCode.LOGIN_REQUIRED);
  }
}
