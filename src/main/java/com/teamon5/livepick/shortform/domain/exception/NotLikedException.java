package com.teamon5.livepick.shortform.domain.exception;

import com.msa.common.core.error.BusinessException;

public class NotLikedException extends BusinessException {

  public NotLikedException() {
    super(ShortformErrorCode.NOT_LIKED);
  }
}
