package com.teamon5.livepick.shortform.application;

import com.msa.common.core.type.MediaType;
import com.teamon5.livepick.shortform.application.MediaStorage.StoredObject;
import com.teamon5.livepick.shortform.domain.ShortformMediaFile;
import com.teamon5.livepick.shortform.domain.ShortformMediaFileRepository;
import com.teamon5.livepick.shortform.domain.exception.LoginRequiredException;
import com.teamon5.livepick.shortform.domain.exception.MediaException;
import com.teamon5.livepick.shortform.domain.exception.ShortformErrorCode;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 미디어 업로드와 조회. 파일은 프론트가 presigned URL로 S3에 직접 올리고, 서버는 메타데이터만 저장한다.
 *
 * <ol>
 *   <li>업로드 URL 발급: pending으로 저장하고 PUT용 presigned URL을 준다.</li>
 *   <li>업로드 완료: S3에 파일이 실제로 있고 형식·크기가 발급 때와 같은지 확인한 뒤 completed로 바꾼다.</li>
 *   <li>조회: completed 파일만 짧게 유효한 GET URL을 만들어 리다이렉트한다. S3 주소는 저장하거나 응답하지 않는다.</li>
 * </ol>
 */
@Service
@RequiredArgsConstructor
public class ShortformMediaService {

  public static final long MAX_IMAGE_SIZE = 10L * 1024 * 1024;
  public static final long MAX_VIDEO_SIZE = 300L * 1024 * 1024;

  // 허용하는 형식과 저장할 확장자. 확장자는 파일 이름이 아니라 형식에서 정한다.
  private static final Map<String, String> IMAGE_EXTENSIONS = Map.of(
      "image/jpeg", ".jpg",
      "image/png", ".png",
      "image/webp", ".webp");
  private static final Map<String, String> VIDEO_EXTENSIONS = Map.of(
      "video/mp4", ".mp4",
      "video/quicktime", ".mov",
      "video/webm", ".webm");

  private final ShortformMediaFileRepository mediaFileRepository;
  private final MediaStorage mediaStorage;

  @Transactional
  public UploadTicket issueUploadUrl(UUID userId, String fileName, String contentType, long fileSize) {
    requireLogin(userId);
    String type = normalize(contentType);
    MediaType mediaType = mediaTypeOf(type);
    long maxSize = mediaType == MediaType.VIDEO ? MAX_VIDEO_SIZE : MAX_IMAGE_SIZE;
    if (fileSize <= 0 || fileSize > maxSize) {
      throw new MediaException(ShortformErrorCode.INVALID_MEDIA,
          "fileSize=" + fileSize + ", max=" + maxSize);
    }

    String objectKey = objectKeyOf(mediaType, type);
    LocalDateTime expiresAt = LocalDateTime.now().plus(mediaStorage.uploadExpiration());
    ShortformMediaFile saved = mediaFileRepository.savePending(
        userId, mediaType, fileName.strip(), objectKey, type, fileSize, expiresAt);
    String uploadUrl = mediaStorage.presignUpload(objectKey, type, mediaStorage.uploadExpiration());
    return new UploadTicket(saved.id(), uploadUrl, Map.of("Content-Type", type), expiresAt);
  }

  @Transactional
  public ShortformMediaFile complete(UUID userId, Long mediaId) {
    requireLogin(userId);
    ShortformMediaFile media = find(mediaId);
    if (!media.isUploadedBy(userId)) {
      throw new MediaException(ShortformErrorCode.MEDIA_FORBIDDEN);
    }
    if (media.isCompleted()) {
      return media;
    }
    // 프론트가 보낸 값은 믿지 않고, 발급 때 저장한 형식·크기와 S3의 실제 파일을 비교한다.
    // 업로드 URL이 유효할 때 시작한 업로드만 S3에 남으므로 완료 시점의 만료는 따지지 않는다.
    StoredObject stored = mediaStorage.findObject(media.objectKey())
        .orElseThrow(() -> new MediaException(ShortformErrorCode.MEDIA_NOT_UPLOADED));
    if (stored.size() != media.fileSize()
        || !media.contentType().equals(normalize(stored.contentType()))) {
      throw new MediaException(ShortformErrorCode.MEDIA_MISMATCH,
          "expected=" + media.contentType() + "/" + media.fileSize()
              + ", actual=" + stored.contentType() + "/" + stored.size());
    }
    // Content-Type은 업로드한 쪽이 정하는 값이라, 파일 앞부분으로 실제 형식인지 한 번 더 본다.
    byte[] head = mediaStorage.readHead(media.objectKey(), MediaSignature.HEAD_BYTES);
    if (!MediaSignature.matches(media.contentType(), head)) {
      throw new MediaException(ShortformErrorCode.MEDIA_MISMATCH,
          "content does not look like " + media.contentType());
    }
    mediaFileRepository.markCompleted(mediaId, LocalDateTime.now());
    return find(mediaId);
  }

  /**
   * 공개된 숏폼에 연결된 파일만 누구나 받는다. 아직 연결 전이거나 비공개 숏폼의 파일은 올린 사람과 MANAGER만 받는다.
   * 볼 수 없으면 있다는 것도 알리지 않도록 404로 답한다.
   */
  @Transactional(readOnly = true)
  public String downloadUrl(ShortformActor actor, Long mediaId) {
    ShortformMediaFile media = find(mediaId);
    if (!media.isCompleted() || !canDownload(actor, media)) {
      throw new MediaException(ShortformErrorCode.MEDIA_NOT_FOUND);
    }
    return mediaStorage.presignDownload(media.objectKey());
  }

  private boolean canDownload(ShortformActor actor, ShortformMediaFile media) {
    if (actor.isManager() || (actor.userId() != null && media.isUploadedBy(actor.userId()))) {
      return true;
    }
    return mediaFileRepository.isLinkedToPublishedShortform(media.id());
  }

  private ShortformMediaFile find(Long mediaId) {
    return mediaFileRepository.findById(mediaId)
        .orElseThrow(() -> new MediaException(ShortformErrorCode.MEDIA_NOT_FOUND));
  }

  private static void requireLogin(UUID userId) {
    if (userId == null) {
      throw new LoginRequiredException();
    }
  }

  private static MediaType mediaTypeOf(String contentType) {
    if (IMAGE_EXTENSIONS.containsKey(contentType)) {
      return MediaType.IMAGE;
    }
    if (VIDEO_EXTENSIONS.containsKey(contentType)) {
      return MediaType.VIDEO;
    }
    throw new MediaException(ShortformErrorCode.INVALID_MEDIA, "contentType=" + contentType);
  }

  private static String objectKeyOf(MediaType mediaType, String contentType) {
    if (mediaType == MediaType.VIDEO) {
      return "shortforms/videos/" + UUID.randomUUID() + VIDEO_EXTENSIONS.get(contentType);
    }
    return "shortforms/images/" + UUID.randomUUID() + IMAGE_EXTENSIONS.get(contentType);
  }

  // "Video/MP4; codecs=..." 같은 값도 같은 형식으로 본다.
  private static String normalize(String contentType) {
    if (contentType == null) {
      return "";
    }
    int semicolon = contentType.indexOf(';');
    String type = semicolon < 0 ? contentType : contentType.substring(0, semicolon);
    return type.strip().toLowerCase(Locale.ROOT);
  }

  /**
   * 업로드 URL 발급 결과.
   *
   * @param headers 프론트가 PUT 할 때 그대로 넣어야 하는 헤더. 다르면 S3가 403을 준다.
   */
  public record UploadTicket(
      Long mediaId, String uploadUrl, Map<String, String> headers, LocalDateTime expiresAt) {
  }
}
