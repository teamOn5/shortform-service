package com.teamon5.livepick.shortform.application;

import com.teamon5.livepick.shortform.domain.Shortform;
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

  /**
   * 공개된 숏폼은 누구나 본다. 공개 전이거나 숨긴 숏폼은 등록한 판매자와 MANAGER만 본다.
   */
  public boolean canView(Shortform shortform) {
    return shortform.isPublished() || isManager() || (userId != null && shortform.isOwnedBy(userId));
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
