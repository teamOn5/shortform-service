package com.teamon5.livepick.shortform.domain.exception;

import com.msa.common.core.error.BusinessException;

/** 미디어 업로드·조회 실패. 상태와 응답 문구는 넘긴 에러 코드를 따른다. */
public class MediaException extends BusinessException {

  public MediaException(ShortformErrorCode errorCode) {
    super(errorCode);
  }

  public MediaException(ShortformErrorCode errorCode, String detail) {
    super(errorCode, detail);
  }

  public MediaException(ShortformErrorCode errorCode, Throwable cause) {
    super(errorCode, cause);
  }
}
