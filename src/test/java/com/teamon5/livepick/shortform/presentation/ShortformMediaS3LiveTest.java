package com.teamon5.livepick.shortform.presentation;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.io.IOException;
import java.io.Reader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Properties;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import software.amazon.awssdk.services.s3.S3Client;

/**
 * 실제 S3로 업로드 URL 발급 → PUT 업로드 → 완료 → 조회(리다이렉트 후 내려받기)까지 확인한다.
 * 프로젝트 루트 .env에 AWS_S3_BUCKET이 있을 때만 돈다. 자격 증명은 .env의 AWS_PROFILE로 ~/.aws에서 읽는다.
 * DB는 H2라 공용 DB는 건드리지 않는다. 올린 테스트 파일은 끝나고 지운다(삭제 권한이 없으면 남는다).
 */
@Tag("s3")
@EnabledIf("hasS3Settings")
@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureMockMvc
class ShortformMediaS3LiveTest {

  // 1x1 투명 PNG
  private static final byte[] PNG = Base64.getDecoder().decode(
      "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==");

  private static final Properties ENV = loadEnv();

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private S3Client mediaS3Client;

  private final HttpClient http = HttpClient.newHttpClient();

  @DynamicPropertySource
  static void s3Properties(DynamicPropertyRegistry registry) {
    registry.add("media.storage.s3.bucket", () -> ENV.getProperty("AWS_S3_BUCKET"));
    registry.add("media.storage.s3.region", () -> ENV.getProperty("AWS_S3_REGION", "ap-northeast-2"));
    registry.add("media.storage.s3.profile", () -> ENV.getProperty("AWS_PROFILE", ""));
    registry.add("media.storage.s3.upload-expiration",
        () -> ENV.getProperty("MEDIA_STORAGE_S3_UPLOAD_EXPIRATION", "5m"));
    registry.add("media.storage.s3.download-expiration",
        () -> ENV.getProperty("MEDIA_STORAGE_S3_DOWNLOAD_EXPIRATION", "10m"));
  }

  @Test
  void uploadCompleteAndDownloadThroughRealS3() throws Exception {
    // 1. 업로드 URL 발급
    String issued = mockMvc.perform(post("/api/shortforms/media/upload-url")
            .header("X-Account-Id", "00000000-0000-0000-0000-000000000007")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"fileName\":\"live-test.png\",\"contentType\":\"image/png\",\"fileSize\":"
                + PNG.length + "}"))
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    long mediaId = ((Number) JsonPath.read(issued, "$.data.mediaId")).longValue();
    String uploadUrl = JsonPath.read(issued, "$.data.uploadUrl");
    String objectKey = URI.create(uploadUrl).getPath().substring(1);

    try {
      // 2. 완료 전에는 조회되지 않는다
      mockMvc.perform(get("/api/shortforms/media/" + mediaId)).andExpect(status().isNotFound());

      // 3. 프론트처럼 presigned URL로 직접 PUT
      HttpResponse<String> put = http.send(HttpRequest.newBuilder(URI.create(uploadUrl))
              .header("Content-Type", "image/png")
              .PUT(HttpRequest.BodyPublishers.ofByteArray(PNG))
              .build(),
          HttpResponse.BodyHandlers.ofString());
      assertEquals(200, put.statusCode(), "S3 PUT 실패: " + put.body());

      // 4. 완료
      String completed = mockMvc.perform(post("/api/shortforms/media/" + mediaId + "/complete")
              .header("X-Account-Id", "00000000-0000-0000-0000-000000000007"))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.data.status").value("completed"))
          .andExpect(jsonPath("$.data.url").value("/api/shortforms/media/" + mediaId))
          .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
      assertFalse(completed.contains("amazonaws.com"), "응답에 S3 주소가 나가면 안 된다");

      // 5. 조회: 아직 숏폼에 연결 전이라 올린 사람만 받는다. 다른 사람은 404.
      mockMvc.perform(get("/api/shortforms/media/" + mediaId))
          .andExpect(status().isNotFound());
      String location = mockMvc.perform(get("/api/shortforms/media/" + mediaId)
              .header("X-Account-Id", "00000000-0000-0000-0000-000000000007"))
          .andExpect(status().isFound())
          .andReturn().getResponse().getHeader("Location");
      HttpResponse<byte[]> download = http.send(
          HttpRequest.newBuilder(URI.create(location)).GET().build(),
          HttpResponse.BodyHandlers.ofByteArray());
      assertEquals(200, download.statusCode());
      assertArrayEquals(PNG, download.body());
    } finally {
      try {
        mediaS3Client.deleteObject(b -> b.bucket(ENV.getProperty("AWS_S3_BUCKET")).key(objectKey));
      } catch (RuntimeException ignored) {
        // 삭제 권한이 없으면 테스트 파일이 버킷에 남는다.
      }
    }
  }

  static boolean hasS3Settings() {
    String bucket = ENV.getProperty("AWS_S3_BUCKET", "");
    return !bucket.isBlank() && !bucket.contains("버킷");
  }

  private static Properties loadEnv() {
    Properties properties = new Properties();
    Path env = Path.of(".env");
    if (Files.exists(env)) {
      try (Reader reader = Files.newBufferedReader(env, StandardCharsets.UTF_8)) {
        properties.load(reader);
      } catch (IOException e) {
        throw new IllegalStateException(".env를 읽지 못했습니다.", e);
      }
    }
    return properties;
  }
}
