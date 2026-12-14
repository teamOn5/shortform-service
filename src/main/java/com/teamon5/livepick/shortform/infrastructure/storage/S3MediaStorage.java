package com.teamon5.livepick.shortform.infrastructure.storage;

import com.teamon5.livepick.shortform.application.MediaStorage;
import com.teamon5.livepick.shortform.domain.exception.MediaException;
import com.teamon5.livepick.shortform.domain.exception.ShortformErrorCode;
import java.time.Duration;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

@Component
@RequiredArgsConstructor
public class S3MediaStorage implements MediaStorage {

  private final S3Client mediaS3Client;
  private final S3Presigner mediaS3Presigner;
  private final S3MediaStorageProperties properties;

  @Override
  public String presignUpload(String key, String contentType, Duration validity) {
    PutObjectPresignRequest request = PutObjectPresignRequest.builder()
        .signatureDuration(validity)
        .putObjectRequest(PutObjectRequest.builder()
            .bucket(bucket())
            .key(key)
            .contentType(contentType)
            .build())
        .build();
    try {
      return mediaS3Presigner.presignPutObject(request).url().toString();
    } catch (SdkException e) {
      throw new MediaException(ShortformErrorCode.MEDIA_STORAGE_FAILED, e);
    }
  }

  @Override
  public String presignDownload(String key) {
    GetObjectPresignRequest request = GetObjectPresignRequest.builder()
        .signatureDuration(properties.downloadExpiration())
        .getObjectRequest(GetObjectRequest.builder()
            .bucket(bucket())
            .key(key)
            .build())
        .build();
    try {
      return mediaS3Presigner.presignGetObject(request).url().toString();
    } catch (SdkException e) {
      throw new MediaException(ShortformErrorCode.MEDIA_STORAGE_FAILED, e);
    }
  }

  @Override
  public Optional<StoredObject> findObject(String key) {
    try {
      HeadObjectResponse head = mediaS3Client.headObject(HeadObjectRequest.builder()
          .bucket(bucket())
          .key(key)
          .build());
      return Optional.of(new StoredObject(head.contentLength(), head.contentType()));
    } catch (NoSuchKeyException e) {
      return Optional.empty();
    } catch (S3Exception e) {
      // HEAD 요청은 본문이 없어서 파일이 없을 때 NoSuchKey 대신 404 상태만 온다.
      if (e.statusCode() == 404) {
        return Optional.empty();
      }
      throw new MediaException(ShortformErrorCode.MEDIA_STORAGE_FAILED, e);
    } catch (SdkException e) {
      throw new MediaException(ShortformErrorCode.MEDIA_STORAGE_FAILED, e);
    }
  }

  @Override
  public byte[] readHead(String key, int length) {
    try {
      return mediaS3Client.getObjectAsBytes(GetObjectRequest.builder()
          .bucket(bucket())
          .key(key)
          .range("bytes=0-" + (length - 1))
          .build()).asByteArray();
    } catch (NoSuchKeyException e) {
      return new byte[0];
    } catch (SdkException e) {
      throw new MediaException(ShortformErrorCode.MEDIA_STORAGE_FAILED, e);
    }
  }

  @Override
  public Duration uploadExpiration() {
    return properties.uploadExpiration();
  }

  private String bucket() {
    if (!properties.hasBucket()) {
      throw new MediaException(ShortformErrorCode.MEDIA_STORAGE_FAILED,
          "media.storage.s3.bucket(AWS_S3_BUCKET)이 비어 있습니다.");
    }
    return properties.bucket();
  }
}
