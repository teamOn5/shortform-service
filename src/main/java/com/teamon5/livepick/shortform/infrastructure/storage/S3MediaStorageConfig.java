package com.teamon5.livepick.shortform.infrastructure.storage;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.ProfileCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

/**
 * S3 클라이언트 설정. 자격 증명은 요청할 때 읽으므로 값이 없어도 서버는 뜬다.
 *
 * <p>.env는 Spring 설정으로만 읽혀서 AWS SDK가 AWS_PROFILE을 직접 보지 못한다.
 * 그래서 프로필이 있으면 그 프로필(~/.aws/credentials, ~/.aws/config)을 명시해서 쓴다.
 * 프로필이 없으면 기본 체인(환경변수 AWS_ACCESS_KEY_ID 등, EC2 IAM 역할)을 쓴다.
 */
@Configuration
@EnableConfigurationProperties(S3MediaStorageProperties.class)
public class S3MediaStorageConfig {

  @Bean
  public AwsCredentialsProvider mediaCredentialsProvider(S3MediaStorageProperties properties) {
    if (properties.hasProfile()) {
      return ProfileCredentialsProvider.builder().profileName(properties.profile()).build();
    }
    return DefaultCredentialsProvider.builder().build();
  }

  @Bean(destroyMethod = "close")
  public S3Client mediaS3Client(
      S3MediaStorageProperties properties, AwsCredentialsProvider mediaCredentialsProvider) {
    return S3Client.builder()
        .region(Region.of(properties.region()))
        .credentialsProvider(mediaCredentialsProvider)
        .build();
  }

  @Bean(destroyMethod = "close")
  public S3Presigner mediaS3Presigner(
      S3MediaStorageProperties properties, AwsCredentialsProvider mediaCredentialsProvider) {
    return S3Presigner.builder()
        .region(Region.of(properties.region()))
        .credentialsProvider(mediaCredentialsProvider)
        .build();
  }
}
