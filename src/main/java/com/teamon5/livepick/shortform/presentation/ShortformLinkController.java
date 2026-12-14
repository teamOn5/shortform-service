package com.teamon5.livepick.shortform.presentation;

import com.msa.common.auth.AuthUser;
import com.msa.common.auth.CurrentUser;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shortform.application.ShortformLinkService;
import com.teamon5.livepick.shortform.presentation.dto.ShortformLinksResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "숏폼 연결", description = "숏폼에 붙은 미디어, 태그, 상품, 라이브 클립 조회. "
    + "Gateway 경유 경로도 /api/shortforms/{shortformId}/links 로 같다. "
    + "로그인 없이 조회한다. 없거나 삭제된 숏폼은 404다.")
@RestController
@RequestMapping("/api/shortforms/{shortformId}/links")
@RequiredArgsConstructor
public class ShortformLinkController {

  private final ShortformLinkService linkService;

  @Operation(summary = "연결 정보 조회", description = "영상·썸네일, 태그, 판매 상품, 라이브 클립을 함께 돌려준다. "
      + "클립이 없으면 liveClip은 null이다. 공개 전이거나 숨긴 숏폼은 등록한 판매자와 MANAGER만 조회하고, 그 밖에는 404.")
  @GetMapping
  public ResponseEntity<ApiResponse<ShortformLinksResponse>> get(
      @Parameter(description = "shortforms.id") @PathVariable Long shortformId,
      @Parameter(hidden = true) @CurrentUser(required = false) AuthUser user) {
    return ApiResponses.ok(ShortformLinksResponse.from(linkService.get(CurrentUsers.actor(user), shortformId)));
  }
}
