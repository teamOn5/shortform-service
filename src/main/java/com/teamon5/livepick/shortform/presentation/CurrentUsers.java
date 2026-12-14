package com.teamon5.livepick.shortform.presentation;

import com.msa.common.auth.AuthUser;
import com.teamon5.livepick.shortform.application.ShortformActor;
import java.util.UUID;

/**
 * common-auth 가 Gateway 헤더(X-Account-Id, X-User-Role)로 만든 AuthUser 를 서비스 인자로 바꾼다.
 * 로그인하지 않았으면 null 이 들어오고, 로그인 필요 여부는 서비스가 판단한다(401 SHORTFORM4010).
 */
final class CurrentUsers {

  private CurrentUsers() {
  }

  static UUID accountId(AuthUser user) {
    return user == null ? null : user.accountId();
  }

  static ShortformActor actor(AuthUser user) {
    return user == null
        ? new ShortformActor(null, null)
        : new ShortformActor(user.accountId(), user.role().name());
  }
}
