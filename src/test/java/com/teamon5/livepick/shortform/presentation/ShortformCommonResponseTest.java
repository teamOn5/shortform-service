package com.teamon5.livepick.shortform.presentation;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.auth.config.CommonAuthAutoConfiguration;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.shortform.application.ShortformActor;
import com.teamon5.livepick.shortform.application.ShortformCommentService;
import com.teamon5.livepick.shortform.application.ShortformCommentService.CommentPage;
import com.teamon5.livepick.shortform.application.ShortformLinkService;
import com.teamon5.livepick.shortform.application.ShortformReactionService;
import com.teamon5.livepick.shortform.application.ShortformService;
import com.teamon5.livepick.shortform.domain.ShortformLinks;
import com.teamon5.livepick.shortform.domain.exception.CommentNotFoundException;
import com.teamon5.livepick.shortform.domain.exception.LoginRequiredException;
import com.teamon5.livepick.shortform.domain.exception.ShortformNotFoundException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.UUID;

/**
 * 외부 API 응답이 팀 공통 형식(ApiResponse: status, code, message, data, errors, timestamp)인지 확인한다.
 */
@WebMvcTest(controllers = {
    ShortformController.class, ShortformCommentController.class, ShortformLinkController.class})
@Import(GlobalExceptionHandler.class)
@ImportAutoConfiguration(CommonAuthAutoConfiguration.class)
class ShortformCommonResponseTest {

  private static final UUID USER = UUID.fromString("00000000-0000-0000-0000-000000000007");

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
  void linksAreWrappedInApiResponse() throws Exception {
    given(linkService.get(new ShortformActor(null, null), 1L)).willReturn(new ShortformLinks(
        List.of(new ShortformLinks.Media(10L, "video")),
        List.of(),
        List.of(new ShortformLinks.Sku(20L, 1)),
        null));

    mockMvc.perform(get("/api/shortforms/1/links"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value(200))
        .andExpect(jsonPath("$.data.media[0].mediaId").value(10))
        .andExpect(jsonPath("$.data.skus[0].skuId").value(20))
        .andExpect(jsonPath("$.data.liveClip").doesNotExist());
  }

  @Test
  void linksOfMissingShortformIs404() throws Exception {
    given(linkService.get(new ShortformActor(null, null), 99L)).willThrow(new ShortformNotFoundException(99L));

    mockMvc.perform(get("/api/shortforms/99/links"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("SHORTFORM4040"));
  }

  @Test
  void successIsWrappedInApiResponse() throws Exception {
    given(commentService.list(eq(1L), anyInt(), anyInt())).willReturn(new CommentPage(List.of(), false));

    mockMvc.perform(get("/api/shortforms/1/comments"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value(200))
        .andExpect(jsonPath("$.code").exists())
        .andExpect(jsonPath("$.data.comments").isEmpty())
        .andExpect(jsonPath("$.data.hasNext").value(false))
        .andExpect(jsonPath("$.timestamp").exists());
  }

  @Test
  void deleteReturnsOkWithoutData() throws Exception {
    mockMvc.perform(delete("/api/shortforms/1/comments/2").header("X-Account-Id", USER))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value(200))
        .andExpect(jsonPath("$.data").doesNotExist());
  }

  @Test
  void notFoundUsesShortformErrorCodeAndHidesDetail() throws Exception {
    given(shortformService.get(new ShortformActor(null, null), 99L)).willThrow(new ShortformNotFoundException(99L));

    mockMvc.perform(get("/api/shortforms/99"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.code").value("SHORTFORM4040"))
        .andExpect(jsonPath("$.message").value("숏폼을 찾을 수 없습니다."));
  }

  @Test
  void commentNotFoundIs404() throws Exception {
    willThrow(new CommentNotFoundException()).given(commentService).delete(1L, 2L, USER);

    mockMvc.perform(delete("/api/shortforms/1/comments/2").header("X-Account-Id", USER))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("SHORTFORM4041"));
  }

  @Test
  void loginRequiredIs401() throws Exception {
    given(commentService.write(eq(1L), any(), any())).willThrow(new LoginRequiredException());

    mockMvc.perform(post("/api/shortforms/1/comments")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"body\":\"좋아요\"}"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("SHORTFORM4010"));
  }

  @Test
  void blankBodyIsCommonValidationError() throws Exception {
    mockMvc.perform(post("/api/shortforms/1/comments")
            .header("X-Account-Id", USER)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"body\":\"   \"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.code").value("COMMON4000"))
        .andExpect(jsonPath("$.errors").isArray());
  }
}
