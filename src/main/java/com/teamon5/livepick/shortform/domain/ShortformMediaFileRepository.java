package com.teamon5.livepick.shortform.domain;

import com.msa.common.core.type.MediaType;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface ShortformMediaFileRepository {

  /** 업로드 URL을 발급할 때 pending 상태로 저장한다. */
  ShortformMediaFile savePending(
      UUID uploaderId,
      MediaType mediaType,
      String originalFileName,
      String objectKey,
      String contentType,
      long fileSize,
      LocalDateTime uploadExpiresAt);

  Optional<ShortformMediaFile> findById(Long mediaId);

  /** 공개(published)됐고 삭제되지 않은 숏폼 하나 이상에 연결돼 있으면 true. */
  boolean isLinkedToPublishedShortform(Long mediaId);

  /** pending 행만 completed로 바꾼다. 바뀐 행이 1이면 true. */
  boolean markCompleted(Long mediaId, LocalDateTime now);
}
