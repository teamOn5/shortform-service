package com.teamon5.livepick.shortform.domain.exception;

import com.msa.common.core.error.BusinessException;

public class ShortformNotFoundException extends BusinessException {

  public ShortformNotFoundException(Long shortformId) {
    super(ShortformErrorCode.SHORTFORM_NOT_FOUND, "숏폼을 찾을 수 없습니다. id=" + shortformId);
  }
}
