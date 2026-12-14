package com.teamon5.livepick.shortform.domain.exception;

import com.msa.common.core.error.BusinessException;

public class AlreadyLikedException extends BusinessException {

  public AlreadyLikedException() {
    super(ShortformErrorCode.ALREADY_LIKED);
  }
}
