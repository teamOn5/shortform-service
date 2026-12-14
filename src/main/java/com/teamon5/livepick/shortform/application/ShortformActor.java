package com.teamon5.livepick.shortform.application;

import com.teamon5.livepick.shortform.domain.exception.LoginRequiredException;
import com.teamon5.livepick.shortform.domain.exception.ShortformErrorCode;
import com.teamon5.livepick.shortform.domain.exception.ShortformForbiddenException;
import java.util.UUID;

/**
 * Gateway가 토큰에서 읽어 넣은 요청자. X-Account-Id는 계정 UUID, X-User-Role은 MEMBER, SELLER, MANAGER 중 하나다.
 */
public record ShortformActor(UUID userId, String role) {

  private static final String SELLER = "SELLER";
  private static final String MANAGER = "MANAGER";

  public boolean isManager() {
    return MANAGER.equals(role);
  }

  public UUID requireSeller() {
    if (userId == null) {
      throw new LoginRequiredException();
    }
    if (!SELLER.equals(role) && !isManager()) {
      throw new ShortformForbiddenException(ShortformErrorCode.SELLER_REQUIRED);
    }
    return userId;
  }
}
