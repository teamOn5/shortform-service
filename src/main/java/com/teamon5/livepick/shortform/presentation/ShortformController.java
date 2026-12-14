package com.teamon5.livepick.shortform.presentation;

import com.teamon5.livepick.shortform.application.ShortformActor;
import com.teamon5.livepick.shortform.application.ShortformReactionService;
import com.teamon5.livepick.shortform.application.ShortformService;
import com.teamon5.livepick.shortform.presentation.dto.CreateShortformRequest;
import com.teamon5.livepick.shortform.presentation.dto.LikeStateResponse;
import com.teamon5.livepick.shortform.presentation.dto.ShortformResponse;
import com.teamon5.livepick.shortform.presentation.dto.UpdateShortformRequest;
import com.teamon5.livepick.shortform.presentation.dto.ViewCountResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@Tag(name = "숏폼", description = "숏폼 본편과 조회수·좋아요. "
    + "Gateway 경유 경로도 /api/shortforms 로 같다. 등록·수정·발행·숨김은 SELLER 또는 MANAGER만, "
    + "수정·발행·숨김은 내 숏폼만 할 수 있다(MANAGER는 모두 가능). "
    + "조회수·좋아요 수는 shortform_stats, 좋아요 이력은 shortform_likes(active/canceled)에 저장한다.")
@RestController
@RequestMapping("/api/shortforms")
@RequiredArgsConstructor
public class ShortformController {

  private static final String USER_ID = "X-User-Id";
  private static final String USER_ROLE = "X-User-Role";

  private final ShortformService shortformService;
  private final ShortformReactionService reactionService;

  @PostMapping
  public ResponseEntity<ApiResponse<ShortformResponse>> create(
      @Parameter(description = "로그인 계정 UUID. Gateway 헤더") @RequestHeader(name = USER_ID, required = false) UUID userId,
      @Parameter(description = "MEMBER, SELLER, MANAGER. Gateway 헤더") @RequestHeader(name = USER_ROLE, required = false) String role,
      @Valid @RequestBody CreateShortformRequest request) {
    ShortformActor actor = new ShortformActor(userId, role);
    return ApiResponses.created(ShortformResponse.from(shortformService.create(actor, request.toCommand())));
  }

  @GetMapping("/{shortformId}")
  public ResponseEntity<ApiResponse<ShortformResponse>> get(@PathVariable Long shortformId) {
    return ApiResponses.ok(ShortformResponse.from(shortformService.get(shortformId)));
  }

  @PatchMapping("/{shortformId}")
  public ResponseEntity<ApiResponse<ShortformResponse>> update(
      @PathVariable Long shortformId,
      @Parameter(description = "로그인 계정 UUID. Gateway 헤더") @RequestHeader(name = USER_ID, required = false) UUID userId,
      @Parameter(description = "MEMBER, SELLER, MANAGER. Gateway 헤더") @RequestHeader(name = USER_ROLE, required = false) String role,
      @Valid @RequestBody UpdateShortformRequest request) {
    ShortformActor actor = new ShortformActor(userId, role);
    return ApiResponses.ok(ShortformResponse.from(shortformService.update(actor, shortformId, request.toCommand())));
  }

  @PostMapping("/{shortformId}/publish")
  public ResponseEntity<ApiResponse<ShortformResponse>> publish(
      @PathVariable Long shortformId,
      @Parameter(description = "로그인 계정 UUID. Gateway 헤더") @RequestHeader(name = USER_ID, required = false) UUID userId,
      @Parameter(description = "MEMBER, SELLER, MANAGER. Gateway 헤더") @RequestHeader(name = USER_ROLE, required = false) String role) {
    ShortformActor actor = new ShortformActor(userId, role);
    return ApiResponses.ok(ShortformResponse.from(shortformService.publish(actor, shortformId)));
  }

  @PostMapping("/{shortformId}/hide")
  public ResponseEntity<ApiResponse<ShortformResponse>> hide(
      @PathVariable Long shortformId,
      @Parameter(description = "로그인 계정 UUID. Gateway 헤더") @RequestHeader(name = USER_ID, required = false) UUID userId,
      @Parameter(description = "MEMBER, SELLER, MANAGER. Gateway 헤더") @RequestHeader(name = USER_ROLE, required = false) String role) {
    ShortformActor actor = new ShortformActor(userId, role);
    return ApiResponses.ok(ShortformResponse.from(shortformService.hide(actor, shortformId)));
  }

  @Operation(summary = "조회수 1 증가", description = "공개된 숏폼만 가능하다. "
      + "shortform_stats.view_count를 읽어 더하지 않고 UPDATE로 1을 더한다. "
      + "완료 SQL의 최다 조회수 정렬 기준이다.")
  @PostMapping("/{shortformId}/views")
  public ResponseEntity<ApiResponse<ViewCountResponse>> increaseView(
      @Parameter(description = "shortforms.id") @PathVariable Long shortformId) {
    return ApiResponses.ok(new ViewCountResponse(reactionService.increaseView(shortformId)));
  }

  @Operation(summary = "좋아요", description = "완료 SQL: 회원당 한 행, status는 active 또는 canceled. "
      + "이미 active면 409. 취소 후 다시 누르면 같은 행을 active로 되돌리고 like_count를 1 더한다. "
      + "Gateway가 넣은 X-User-Id가 없으면 401.")
  @PostMapping("/{shortformId}/likes")
  public ResponseEntity<ApiResponse<LikeStateResponse>> like(
      @Parameter(description = "shortforms.id") @PathVariable Long shortformId,
      @Parameter(description = "로그인 계정 UUID. Gateway 헤더 X-User-Id")
      @RequestHeader(name = "X-User-Id", required = false) UUID userId) {
    return ApiResponses.ok(new LikeStateResponse(true, reactionService.like(shortformId, userId)));
  }

  @Operation(summary = "좋아요 취소", description = "active인 좋아요만 취소한다. "
      + "행은 삭제하지 않고 status를 canceled로 바꾼 뒤 like_count를 1 뺀다.")
  @DeleteMapping("/{shortformId}/likes")
  public ResponseEntity<ApiResponse<LikeStateResponse>> unlike(
      @Parameter(description = "shortforms.id") @PathVariable Long shortformId,
      @Parameter(description = "로그인 계정 UUID. Gateway 헤더 X-User-Id")
      @RequestHeader(name = "X-User-Id", required = false) UUID userId) {
    return ApiResponses.ok(new LikeStateResponse(false, reactionService.unlike(shortformId, userId)));
  }
}
