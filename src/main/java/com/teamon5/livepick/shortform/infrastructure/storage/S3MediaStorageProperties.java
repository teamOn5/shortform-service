package com.teamon5.livepick.shortform.infrastructure.storage;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * media.storage.s3.* 설정. 값은 .env 또는 환경변수에서 온다.
 *
 * @param bucket             AWS_S3_BUCKET. 비어 있으면 미디어 API가 502로 실패한다.
 * @param region             AWS_S3_REGION
 * @param profile            AWS_PROFILE. ~/.aws/credentials 의 프로필 이름. 비우면 기본 자격 증명 체인을 쓴다.
 * @param uploadExpiration   업로드 URL 유효 시간
 * @param downloadExpiration 조회(리다이렉트) URL 유효 시간
 */
@ConfigurationProperties(prefix = "media.storage.s3")
public record S3MediaStorageProperties(
    String bucket,
    String region,
    String profile,
    Duration uploadExpiration,
    Duration downloadExpiration) {

  public S3MediaStorageProperties {
    region = isBlank(region) ? "ap-northeast-2" : region;
    uploadExpiration = uploadExpiration == null ? Duration.ofMinutes(5) : uploadExpiration;
    downloadExpiration = downloadExpiration == null ? Duration.ofMinutes(10) : downloadExpiration;
  }

  boolean hasBucket() {
    return !isBlank(bucket);
  }

  boolean hasProfile() {
    return !isBlank(profile);
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }
}
