package com.teamon5.livepick.shortform.presentation;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.core.type.MediaType;
import com.msa.common.auth.config.CommonAuthAutoConfiguration;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.shortform.application.ShortformActor;
import com.teamon5.livepick.shortform.application.ShortformMediaService;
import com.teamon5.livepick.shortform.application.ShortformMediaService.UploadTicket;
import com.teamon5.livepick.shortform.application.ShortformReactionService;
import com.teamon5.livepick.shortform.application.ShortformService;
import com.teamon5.livepick.shortform.domain.MediaFileStatus;
import com.teamon5.livepick.shortform.domain.ShortformMediaFile;
import com.teamon5.livepick.shortform.domain.exception.MediaException;
import com.teamon5.livepick.shortform.domain.exception.ShortformErrorCode;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.UUID;

/**
 * 미디어 API의 응답 형식. ShortformController(/api/shortforms/{shortformId})와 경로가 겹치지 않는지도 함께 본다.
 */
@WebMvcTest(controllers = {ShortformMediaController.class, ShortformController.class})
@Import(GlobalExceptionHandler.class)
@ImportAutoConfiguration(CommonAuthAutoConfiguration.class)
class ShortformMediaControllerTest {

  private static final UUID USER = UUID.fromString("00000000-0000-0000-0000-000000000007");

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ShortformMediaService mediaService;

  @MockitoBean
  private ShortformService shortformService;

  @MockitoBean
  private ShortformReactionService reactionService;

  @Test
  void uploadUrlIsCreatedInApiResponse() throws Exception {
    given(mediaService.issueUploadUrl(USER, "clip.mp4", "video/mp4", 1024L)).willReturn(new UploadTicket(
        1L, "https://bucket.s3/put", Map.of("Content-Type", "video/mp4"),
        LocalDateTime.of(2026, 12, 14, 10, 5)));

    mockMvc.perform(post("/api/shortforms/media/upload-url")
            .header("X-Account-Id", USER)
            .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
            .content("{\"fileName\":\"clip.mp4\",\"contentType\":\"video/mp4\",\"fileSize\":1024}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.status").value(201))
        .andExpect(jsonPath("$.data.mediaId").value(1))
        .andExpect(jsonPath("$.data.uploadUrl").value("https://bucket.s3/put"))
        .andExpect(jsonPath("$.data.method").value("PUT"))
        .andExpect(jsonPath("$.data.headers['Content-Type']").value("video/mp4"));
  }

  @Test
  void uploadUrlWithoutFileSizeIsValidationError() throws Exception {
    mockMvc.perform(post("/api/shortforms/media/upload-url")
            .header("X-Account-Id", USER)
            .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
            .content("{\"fileName\":\"clip.mp4\",\"contentType\":\"video/mp4\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  void completeReturnsMediaWithServerUrl() throws Exception {
    LocalDateTime now = LocalDateTime.of(2026, 12, 14, 10, 0);
    given(mediaService.complete(USER, 1L)).willReturn(new ShortformMediaFile(
        1L, USER, MediaType.VIDEO, MediaFileStatus.COMPLETED, "clip.mp4",
        "shortforms/videos/x.mp4", "video/mp4", 1024L, now, now, now));

    mockMvc.perform(post("/api/shortforms/media/1/complete").header("X-Account-Id", USER))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.mediaId").value(1))
        .andExpect(jsonPath("$.data.mediaType").value("video"))
        .andExpect(jsonPath("$.data.status").value("completed"))
        .andExpect(jsonPath("$.data.url").value("/api/shortforms/media/1"));
  }

  @Test
  void completeWithoutUploadedFileIs400() throws Exception {
    given(mediaService.complete(eq(USER), eq(1L)))
        .willThrow(new MediaException(ShortformErrorCode.MEDIA_NOT_UPLOADED));

    mockMvc.perform(post("/api/shortforms/media/1/complete").header("X-Account-Id", USER))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("SHORTFORM4003"));
  }

  @Test
  void downloadRedirectsToPresignedUrlWithoutCaching() throws Exception {
    given(mediaService.downloadUrl(new ShortformActor(null, null), 1L)).willReturn("https://bucket.s3/get?X-Amz-Signature=abc");

    mockMvc.perform(get("/api/shortforms/media/1"))
        .andExpect(status().isFound())
        .andExpect(header().string("Location", "https://bucket.s3/get?X-Amz-Signature=abc"))
        .andExpect(header().string("Cache-Control", "no-store"));
  }

  @Test
  void downloadPassesLoggedInUploaderToService() throws Exception {
    given(mediaService.downloadUrl(new ShortformActor(USER, "SELLER"), 1L))
        .willReturn("https://bucket.s3/get?X-Amz-Signature=own");

    mockMvc.perform(get("/api/shortforms/media/1").header("X-Account-Id", USER).header("X-User-Role", "SELLER"))
        .andExpect(status().isFound())
        .andExpect(header().string("Location", "https://bucket.s3/get?X-Amz-Signature=own"));
  }

  @Test
  void downloadOfMissingMediaIs404InApiResponse() throws Exception {
    given(mediaService.downloadUrl(new ShortformActor(null, null), 9L)).willThrow(new MediaException(ShortformErrorCode.MEDIA_NOT_FOUND));

    mockMvc.perform(get("/api/shortforms/media/9"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("SHORTFORM4042"))
        .andExpect(jsonPath("$.message").value("미디어를 찾을 수 없습니다."));
  }
}
