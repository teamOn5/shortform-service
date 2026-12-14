package com.teamon5.livepick.shortform.application;

import java.time.Duration;
import java.util.Optional;

/**
 * 파일 저장소(S3) 접근. 서비스는 파일 바이트를 다루지 않고, 서명된 URL만 만들어 프론트에 넘긴다.
 * 실패하면 MediaException(MEDIA_STORAGE_FAILED)을 던진다.
 */
public interface MediaStorage {

  /** 프론트가 이 URL로 PUT 하면 key 위치에 파일이 올라간다. Content-Type 헤더는 서명 때와 같아야 한다. */
  String presignUpload(String key, String contentType, Duration validity);

  /** key 파일을 잠깐 내려받을 수 있는 URL. 유효 시간은 저장소 설정(download-expiration)을 따른다. */
  String presignDownload(String key);

  /** 실제로 올라간 파일의 크기와 형식. 파일이 없으면 empty. */
  Optional<StoredObject> findObject(String key);

  /** 파일 앞부분을 최대 length 바이트 읽는다. 형식 확인용이다. 파일이 이보다 짧으면 있는 만큼만 준다. */
  byte[] readHead(String key, int length);

  /** 업로드 URL 유효 시간. */
  Duration uploadExpiration();

  record StoredObject(long size, String contentType) {
  }
}
