package com.teamon5.livepick.shortform.domain.exception;

import com.msa.common.core.error.ErrorCode;
import com.msa.common.core.error.ErrorCodeValidator;
import org.springframework.http.HttpStatus;

/**
 * 숏폼 서비스 에러 코드. 형식은 공통 모듈 규칙(SHORTFORM + HTTP 상태 3자리 + 일련번호)을 따른다.
 * 사용자 응답에는 message()만 나가고, 예외의 상세 문자열은 로그에만 남는다.
 */
public enum ShortformErrorCode implements ErrorCode {
  INVALID_SHORTFORM(HttpStatus.BAD_REQUEST, "SHORTFORM4000", "숏폼 입력값이 올바르지 않습니다."),
  ILLEGAL_SHORTFORM_STATE(HttpStatus.BAD_REQUEST, "SHORTFORM4001", "현재 숏폼 상태에서는 할 수 없는 요청입니다."),
  INVALID_MEDIA(HttpStatus.BAD_REQUEST, "SHORTFORM4002", "올릴 수 없는 파일입니다. 파일 형식과 크기를 확인해 주세요."),
  MEDIA_NOT_UPLOADED(HttpStatus.BAD_REQUEST, "SHORTFORM4003", "업로드된 파일을 찾을 수 없습니다. 파일을 먼저 올려 주세요."),
  MEDIA_MISMATCH(HttpStatus.BAD_REQUEST, "SHORTFORM4004", "올린 파일이 요청한 형식이나 크기와 다릅니다."),
  LOGIN_REQUIRED(HttpStatus.UNAUTHORIZED, "SHORTFORM4010", "로그인이 필요합니다."),
  COMMENT_FORBIDDEN(HttpStatus.FORBIDDEN, "SHORTFORM4030", "내 댓글만 삭제할 수 있습니다."),
  MEDIA_FORBIDDEN(HttpStatus.FORBIDDEN, "SHORTFORM4031", "내가 요청한 업로드만 완료할 수 있습니다."),
  SELLER_REQUIRED(HttpStatus.FORBIDDEN, "SHORTFORM4032", "판매자만 숏폼을 등록하거나 변경할 수 있습니다."),
  SHORTFORM_FORBIDDEN(HttpStatus.FORBIDDEN, "SHORTFORM4033", "내 숏폼만 변경할 수 있습니다."),
  SHORTFORM_NOT_FOUND(HttpStatus.NOT_FOUND, "SHORTFORM4040", "숏폼을 찾을 수 없습니다."),
  COMMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "SHORTFORM4041", "댓글을 찾을 수 없습니다."),
  MEDIA_NOT_FOUND(HttpStatus.NOT_FOUND, "SHORTFORM4042", "미디어를 찾을 수 없습니다."),
  ALREADY_LIKED(HttpStatus.CONFLICT, "SHORTFORM4090", "이미 좋아요를 눌렀습니다."),
  NOT_LIKED(HttpStatus.CONFLICT, "SHORTFORM4091", "좋아요를 누르지 않은 숏폼입니다."),
  MEDIA_STORAGE_FAILED(HttpStatus.BAD_GATEWAY, "SHORTFORM5020", "파일 저장소에 연결하지 못했습니다. 잠시 후 다시 시도해 주세요.");

  static {
    ErrorCodeValidator.validate(values());
  }

  private final HttpStatus status;
  private final String code;
  private final String message;

  ShortformErrorCode(HttpStatus status, String code, String message) {
    this.status = status;
    this.code = code;
    this.message = message;
  }

  @Override
  public HttpStatus status() {
    return status;
  }

  @Override
  public String code() {
    return code;
  }

  @Override
  public String message() {
    return message;
  }
}
