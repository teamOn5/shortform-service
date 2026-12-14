package com.teamon5.livepick.shortform.presentation;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.auth.config.CommonAuthAutoConfiguration;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.shortform.application.ShortformActor;
import com.teamon5.livepick.shortform.application.ShortformCommentService;
import com.teamon5.livepick.shortform.application.ShortformLinkService;
import com.teamon5.livepick.shortform.application.ShortformReactionService;
import com.teamon5.livepick.shortform.application.ShortformService;
import com.teamon5.livepick.shortform.domain.Shortform;
import com.teamon5.livepick.shortform.domain.exception.LoginRequiredException;
import com.teamon5.livepick.shortform.domain.exception.ShortformErrorCode;
import com.teamon5.livepick.shortform.domain.exception.ShortformForbiddenException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 숏폼 본편과 조회수·좋아요 API의 공통 응답 형식과 Gateway 헤더(X-Account-Id UUID, X-User-Role) 처리를 확인한다.
 */
@WebMvcTest(controllers = {
    ShortformController.class, ShortformCommentController.class, ShortformLinkController.class})
@Import(GlobalExceptionHandler.class)
@ImportAutoConfiguration(CommonAuthAutoConfiguration.class)
class ShortformControllerTest {

  private static final UUID SELLER = UUID.fromString("00000000-0000-0000-0000-000000000001");
  private static final ShortformActor SELLER_ACTOR = new ShortformActor(SELLER, "SELLER");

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

  @Test
  void createReturns201WithRequesterAsSeller() throws Exception {
    given(shortformService.create(eq(SELLER_ACTOR), any())).willReturn(Shortform.create(SELLER, "제목", null, 15));

    mockMvc.perform(post("/api/shortforms")
            .header("X-Account-Id", SELLER)
            .header("X-User-Role", "SELLER")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"title\":\"제목\",\"durationSeconds\":15}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.status").value(201))
        .andExpect(jsonPath("$.data.sellerId").value(SELLER.toString()))
        .andExpect(jsonPath("$.data.status").value("uploaded"));
  }

  @Test
  void updateReturnsChangedShortform() throws Exception {
    given(shortformService.update(eq(SELLER_ACTOR), eq(9L), any()))
        .willReturn(Shortform.create(SELLER, "새 제목", null, 15));

    mockMvc.perform(patch("/api/shortforms/9")
            .header("X-Account-Id", SELLER)
            .header("X-User-Role", "SELLER")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"title\":\"새 제목\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.title").value("새 제목"));
  }

  @Test
  void publishAndHideReturnCurrentStatus() throws Exception {
    Shortform published = Shortform.create(SELLER, "제목", null, 15);
    published.publish();
    given(shortformService.publish(SELLER_ACTOR, 9L)).willReturn(published);

    mockMvc.perform(post("/api/shortforms/9/publish")
            .header("X-Account-Id", SELLER)
            .header("X-User-Role", "SELLER"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.status").value("published"));

    Shortform hidden = Shortform.create(SELLER, "제목", null, 15);
    hidden.publish();
    hidden.hide();
    given(shortformService.hide(SELLER_ACTOR, 9L)).willReturn(hidden);

    mockMvc.perform(post("/api/shortforms/9/hide")
            .header("X-Account-Id", SELLER)
            .header("X-User-Role", "SELLER"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.status").value("hidden"));
  }

  @Test
  void otherSellersShortformIs403() throws Exception {
    given(shortformService.hide(SELLER_ACTOR, 9L))
        .willThrow(new ShortformForbiddenException(ShortformErrorCode.SHORTFORM_FORBIDDEN));

    mockMvc.perform(post("/api/shortforms/9/hide")
            .header("X-Account-Id", SELLER)
            .header("X-User-Role", "SELLER"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("SHORTFORM4033"));
  }

  @Test
  void nonUuidAccountIdIsTreatedAsNotLoggedIn() throws Exception {
    given(reactionService.like(9L, null)).willThrow(new LoginRequiredException());

    mockMvc.perform(post("/api/shortforms/9/likes").header("X-Account-Id", "7"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("SHORTFORM4010"));
  }

  @Test
  void likeAndUnlikeReturnLikeState() throws Exception {
    given(reactionService.like(9L, SELLER)).willReturn(4);
    given(reactionService.unlike(9L, SELLER)).willReturn(3);

    mockMvc.perform(post("/api/shortforms/9/likes").header("X-Account-Id", SELLER))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.liked").value(true))
        .andExpect(jsonPath("$.data.likeCount").value(4));

    mockMvc.perform(delete("/api/shortforms/9/likes").header("X-Account-Id", SELLER))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.liked").value(false))
        .andExpect(jsonPath("$.data.likeCount").value(3));
  }

  @Test
  void viewReturnsIncreasedCount() throws Exception {
    given(reactionService.increaseView(9L)).willReturn(11L);

    mockMvc.perform(post("/api/shortforms/9/views"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value(200))
        .andExpect(jsonPath("$.data.viewCount").value(11));
  }
}
