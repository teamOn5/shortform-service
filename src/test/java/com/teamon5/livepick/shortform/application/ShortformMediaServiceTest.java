package com.teamon5.livepick.shortform.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.msa.common.core.type.MediaType;
import com.teamon5.livepick.shortform.application.MediaStorage.StoredObject;
import com.teamon5.livepick.shortform.application.ShortformMediaService.UploadTicket;
import com.teamon5.livepick.shortform.domain.MediaFileStatus;
import com.teamon5.livepick.shortform.domain.ShortformMediaFile;
import com.teamon5.livepick.shortform.domain.ShortformMediaFileRepository;
import com.teamon5.livepick.shortform.domain.exception.LoginRequiredException;
import com.teamon5.livepick.shortform.domain.exception.MediaException;
import com.teamon5.livepick.shortform.domain.exception.ShortformErrorCode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ShortformMediaServiceTest {

  private static final UUID USER = UUID.fromString("00000000-0000-0000-0000-000000000007");
  private static final UUID OTHER_USER = UUID.fromString("00000000-0000-0000-0000-000000000008");
  private static final ShortformActor UPLOADER = new ShortformActor(USER, "SELLER");
  private static final ShortformActor ANONYMOUS = new ShortformActor(null, null);
  private static final byte[] PNG_HEAD = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13};

  @Mock
  private ShortformMediaFileRepository repository;

  @Mock
  private MediaStorage storage;

  private ShortformMediaService service;

  @BeforeEach
  void setUp() {
    service = new ShortformMediaService(repository, storage);
    when(storage.uploadExpiration()).thenReturn(Duration.ofMinutes(5));
  }

  @Test
  void issueUploadUrlSavesPendingAndReturnsPresignedPut() {
    when(repository.savePending(eq(USER), eq(MediaType.VIDEO), eq("clip.MP4"), anyString(),
        eq("video/mp4"), eq(1024L), any())).thenReturn(media(1L, MediaFileStatus.PENDING, "k"));
    when(storage.presignUpload(anyString(), eq("video/mp4"), eq(Duration.ofMinutes(5))))
        .thenReturn("https://bucket.s3/presigned-put");

    UploadTicket ticket = service.issueUploadUrl(USER, " clip.MP4 ", "Video/MP4", 1024L);

    assertEquals(1L, ticket.mediaId());
    assertEquals("https://bucket.s3/presigned-put", ticket.uploadUrl());
    assertEquals("video/mp4", ticket.headers().get("Content-Type"));
    ArgumentCaptor<String> key = ArgumentCaptor.forClass(String.class);
    verify(storage).presignUpload(key.capture(), eq("video/mp4"), any());
    assertTrue(key.getValue().startsWith("shortforms/videos/"));
    assertTrue(key.getValue().endsWith(".mp4"));
  }

  @Test
  void issueUploadUrlRejectsUnsupportedTypeAndTooLargeFile() {
    MediaException wrongType = assertThrows(MediaException.class,
        () -> service.issueUploadUrl(USER, "a.gif", "image/gif", 10L));
    assertEquals(ShortformErrorCode.INVALID_MEDIA, wrongType.getErrorCode());

    MediaException tooLarge = assertThrows(MediaException.class,
        () -> service.issueUploadUrl(USER, "a.png", "image/png", ShortformMediaService.MAX_IMAGE_SIZE + 1));
    assertEquals(ShortformErrorCode.INVALID_MEDIA, tooLarge.getErrorCode());

    verify(repository, never()).savePending(any(), any(), anyString(), anyString(), anyString(),
        anyLong(), any());
  }

  @Test
  void issueUploadUrlRequiresLogin() {
    assertThrows(LoginRequiredException.class,
        () -> service.issueUploadUrl(null, "a.png", "image/png", 10L));
  }

  @Test
  void completeMarksCompletedWhenStoredObjectMatches() {
    ShortformMediaFile pending = media(1L, MediaFileStatus.PENDING, "shortforms/images/a.png");
    ShortformMediaFile completed = media(1L, MediaFileStatus.COMPLETED, "shortforms/images/a.png");
    when(repository.findById(1L)).thenReturn(Optional.of(pending), Optional.of(completed));
    when(storage.findObject("shortforms/images/a.png"))
        .thenReturn(Optional.of(new StoredObject(1024L, "image/png")));
    when(storage.readHead("shortforms/images/a.png", MediaSignature.HEAD_BYTES)).thenReturn(PNG_HEAD);

    ShortformMediaFile result = service.complete(USER, 1L);

    assertSame(completed, result);
    verify(repository).markCompleted(eq(1L), any(LocalDateTime.class));
  }

  @Test
  void completeFailsWhenFileMissingOrDifferent() {
    ShortformMediaFile pending = media(1L, MediaFileStatus.PENDING, "k");
    when(repository.findById(1L)).thenReturn(Optional.of(pending));

    when(storage.findObject("k")).thenReturn(Optional.empty());
    MediaException missing = assertThrows(MediaException.class, () -> service.complete(USER, 1L));
    assertEquals(ShortformErrorCode.MEDIA_NOT_UPLOADED, missing.getErrorCode());

    when(storage.findObject("k")).thenReturn(Optional.of(new StoredObject(999L, "image/png")));
    MediaException mismatch = assertThrows(MediaException.class, () -> service.complete(USER, 1L));
    assertEquals(ShortformErrorCode.MEDIA_MISMATCH, mismatch.getErrorCode());

    verify(repository, never()).markCompleted(anyLong(), any());
  }

  @Test
  void completeRejectsFileWhoseContentIsNotTheDeclaredType() {
    when(repository.findById(1L)).thenReturn(Optional.of(media(1L, MediaFileStatus.PENDING, "k")));
    when(storage.findObject("k")).thenReturn(Optional.of(new StoredObject(1024L, "image/png")));
    when(storage.readHead("k", MediaSignature.HEAD_BYTES))
        .thenReturn("MZ-not-a-png".getBytes(java.nio.charset.StandardCharsets.US_ASCII));

    MediaException e = assertThrows(MediaException.class, () -> service.complete(USER, 1L));

    assertEquals(ShortformErrorCode.MEDIA_MISMATCH, e.getErrorCode());
    verify(repository, never()).markCompleted(anyLong(), any());
  }

  @Test
  void completeByAnotherUserIsForbidden() {
    when(repository.findById(1L)).thenReturn(Optional.of(media(1L, MediaFileStatus.PENDING, "k")));

    MediaException e = assertThrows(MediaException.class, () -> service.complete(OTHER_USER, 1L));

    assertEquals(ShortformErrorCode.MEDIA_FORBIDDEN, e.getErrorCode());
  }

  @Test
  void downloadUrlOnlyForCompletedMedia() {
    when(repository.findById(1L)).thenReturn(Optional.of(media(1L, MediaFileStatus.COMPLETED, "k")));
    when(repository.findById(2L)).thenReturn(Optional.of(media(2L, MediaFileStatus.PENDING, "p")));
    when(repository.findById(3L)).thenReturn(Optional.empty());
    when(storage.presignDownload("k")).thenReturn("https://bucket.s3/presigned-get");

    assertEquals("https://bucket.s3/presigned-get", service.downloadUrl(UPLOADER, 1L));
    assertEquals(ShortformErrorCode.MEDIA_NOT_FOUND,
        assertThrows(MediaException.class, () -> service.downloadUrl(UPLOADER, 2L)).getErrorCode());
    assertEquals(ShortformErrorCode.MEDIA_NOT_FOUND,
        assertThrows(MediaException.class, () -> service.downloadUrl(UPLOADER, 3L)).getErrorCode());
  }

  @Test
  void mediaNotLinkedToPublishedShortformIsOnlyForUploaderAndManager() {
    when(repository.findById(1L)).thenReturn(Optional.of(media(1L, MediaFileStatus.COMPLETED, "k")));
    when(repository.isLinkedToPublishedShortform(1L)).thenReturn(false);
    when(storage.presignDownload("k")).thenReturn("https://bucket.s3/presigned-get");

    assertEquals(ShortformErrorCode.MEDIA_NOT_FOUND,
        assertThrows(MediaException.class, () -> service.downloadUrl(ANONYMOUS, 1L)).getErrorCode());
    assertEquals(ShortformErrorCode.MEDIA_NOT_FOUND, assertThrows(MediaException.class,
        () -> service.downloadUrl(new ShortformActor(OTHER_USER, "SELLER"), 1L)).getErrorCode());
    assertEquals("https://bucket.s3/presigned-get", service.downloadUrl(UPLOADER, 1L));
    assertEquals("https://bucket.s3/presigned-get",
        service.downloadUrl(new ShortformActor(OTHER_USER, "MANAGER"), 1L));
  }

  @Test
  void mediaLinkedToPublishedShortformIsPublic() {
    when(repository.findById(1L)).thenReturn(Optional.of(media(1L, MediaFileStatus.COMPLETED, "k")));
    when(repository.isLinkedToPublishedShortform(1L)).thenReturn(true);
    when(storage.presignDownload("k")).thenReturn("https://bucket.s3/presigned-get");

    assertEquals("https://bucket.s3/presigned-get", service.downloadUrl(ANONYMOUS, 1L));
  }

  private static ShortformMediaFile media(Long id, MediaFileStatus status, String key) {
    LocalDateTime now = LocalDateTime.of(2026, 12, 14, 10, 0);
    return new ShortformMediaFile(id, USER, MediaType.IMAGE, status, "a.png", key, "image/png", 1024L,
        now.plusMinutes(5), status == MediaFileStatus.COMPLETED ? now : null, now);
  }
}
