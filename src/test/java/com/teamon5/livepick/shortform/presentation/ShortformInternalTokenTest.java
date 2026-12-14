package com.teamon5.livepick.shortform.presentation;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.auth.config.CommonAuthAutoConfiguration;
import com.msa.common.auth.internal.InternalToken;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.shortform.application.ShortformActor;
import com.teamon5.livepick.shortform.application.ShortformCommentService;
import com.teamon5.livepick.shortform.application.ShortformLinkService;
import com.teamon5.livepick.shortform.application.ShortformReactionService;
import com.teamon5.livepick.shortform.application.ShortformService;
import com.teamon5.livepick.shortform.domain.Shortform;
import java.time.Clock;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * ENFORCE 모드에서 Gateway 서명(X-Internal-Token)이 없거나 헤더를 바꾼 직접 호출은 401로 막히는지 확인한다.
 */
@WebMvcTest(
    controllers = {ShortformController.class, ShortformCommentController.class, ShortformLinkController.class},
    properties = {
        "common.auth.internal-token.mode=ENFORCE",
        "common.auth.internal-token.secret=" + ShortformInternalTokenTest.SECRET})
@Import(GlobalExceptionHandler.class)
@ImportAutoConfiguration(CommonAuthAutoConfiguration.class)
class ShortformInternalTokenTest {

  static final String SECRET = "test-internal-token-secret-0123456789abcdef";
  private static final UUID SELLER = UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ShortformService shortformService;

  @MockitoBean
  private ShortformReactionService reactionService;

  @MockitoBean
  private ShortformCommentService commentService;

  @MockitoBean
  private ShortformLinkService linkService;

  private final InternalToken internalToken =
      new InternalToken(SECRET, Clock.systemUTC(), Duration.ofSeconds(60));

  @Test
  void directCallWithForgedManagerRoleIs401() throws Exception {
    mockMvc.perform(post("/api/shortforms/9/hide")
            .header("X-Account-Id", SELLER)
            .header("X-User-Role", "MANAGER"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("COMMON4010"));
  }

  @Test
  void tokenSignedForSellerCannotBeReusedAsManager() throws Exception {
    mockMvc.perform(post("/api/shortforms/9/hide")
            .header("X-Account-Id", SELLER)
            .header("X-User-Role", "MANAGER")
            .header("X-Internal-Token", internalToken.sign(SELLER.toString(), "SELLER")))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void requestSignedByGatewayPasses() throws Exception {
    Shortform published = Shortform.create(SELLER, "제목", null, 15);
    published.publish();
    published.hide();
    given(shortformService.hide(new ShortformActor(SELLER, "SELLER"), 9L)).willReturn(published);

    mockMvc.perform(post("/api/shortforms/9/hide")
            .header("X-Account-Id", SELLER)
            .header("X-User-Role", "SELLER")
            .header("X-Internal-Token", internalToken.sign(SELLER.toString(), "SELLER")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.status").value("hidden"));
  }
}
