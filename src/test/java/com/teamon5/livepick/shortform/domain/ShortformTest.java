package com.teamon5.livepick.shortform.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.teamon5.livepick.shortform.domain.exception.IllegalShortformStateException;
import com.teamon5.livepick.shortform.domain.exception.InvalidShortformException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ShortformTest {

  @Test
  void createStartsAsUploaded() {
    Shortform shortform = shortform();

    assertNull(shortform.getId());
    assertNotNull(shortform.getPublicId());
    assertEquals(1L, shortform.getSellerId());
    assertEquals("제목", shortform.getTitle());
    assertEquals(ShortformStatus.UPLOADED, shortform.getStatus());
    assertNull(shortform.getPublishedAt());
    assertNull(shortform.getDeletedAt());
  }

  @Test
  void trimsTitleAndBlankDescription() {
    Shortform shortform = Shortform.create(1L, "  제목  ", "   ", 15);

    assertEquals("제목", shortform.getTitle());
    assertNull(shortform.getDescription());
  }

  @Test
  void rejectsTitleThatTrimsToEmpty() {
    assertThrows(InvalidShortformException.class, () -> Shortform.create(1L, "\0", null, 1));
  }

  @Test
  void rejectsNonPositiveDuration() {
    assertThrows(InvalidShortformException.class, () -> Shortform.create(1L, "제목", null, 0));
  }

  @Test
  void publishFromUploadedThenHide() {
    Shortform shortform = shortform();

    shortform.publish();
    assertEquals(ShortformStatus.PUBLISHED, shortform.getStatus());
    assertNotNull(shortform.getPublishedAt());

    shortform.hide();
    assertEquals(ShortformStatus.HIDDEN, shortform.getStatus());
  }

  @Test
  void publishAgainFromPublishedIsRejected() {
    Shortform shortform = shortform();
    shortform.publish();

    assertThrows(IllegalShortformStateException.class, shortform::publish);
  }

  @Test
  void hideBeforePublishIsRejected() {
    Shortform shortform = shortform();

    assertThrows(IllegalShortformStateException.class, shortform::hide);
  }

  @Test
  void changeInfoUpdatesTitleAndDescription() {
    Shortform shortform = shortform();

    shortform.changeInfo("새 제목", "설명");

    assertEquals("새 제목", shortform.getTitle());
    assertEquals("설명", shortform.getDescription());
    assertEquals(15, shortform.getDurationSeconds());
  }

  @Test
  void changeInfoKeepsStateWhenDescriptionIsTooLong() {
    Shortform shortform = shortform();
    var updatedAt = shortform.getUpdatedAt();
    String tooLong = "가".repeat(Shortform.MAX_DESCRIPTION_LENGTH + 1);

    assertThrows(InvalidShortformException.class, () -> shortform.changeInfo("새 제목", tooLong));

    assertEquals("제목", shortform.getTitle());
    assertEquals("설명", shortform.getDescription());
    assertEquals(updatedAt, shortform.getUpdatedAt());
  }

  @Test
  void restoreRejectsMissingSeller() {
    assertThrows(InvalidShortformException.class, () -> restored(null, ShortformStatus.UPLOADED, null));
  }

  @Test
  void restoreRejectsPublishedWithoutPublishedAt() {
    assertThrows(
        IllegalShortformStateException.class,
        () -> restored(1L, ShortformStatus.PUBLISHED, null));
  }

  @Test
  void restoreRejectsUploadedWithPublishedAt() {
    assertThrows(
        IllegalShortformStateException.class,
        () -> restored(1L, ShortformStatus.UPLOADED, LocalDateTime.of(2026, 1, 2, 0, 0)));
  }

  @Test
  void restoreRejectsHiddenWithoutPublishedAt() {
    assertThrows(
        IllegalShortformStateException.class,
        () -> restored(1L, ShortformStatus.HIDDEN, null));
  }

  @Test
  void statusFromRejectsUnknownValue() {
    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> ShortformStatus.from("archived"));

    assertEquals("알 수 없는 숏폼 상태입니다. status=archived", exception.getMessage());
  }

  @Test
  void statusValueAndFromRoundTrip() {
    for (ShortformStatus status : ShortformStatus.values()) {
      assertEquals(status, ShortformStatus.from(status.value()));
    }
  }

  @Test
  void republishKeepsFirstPublishedAt() {
    LocalDateTime firstPublishedAt = LocalDateTime.of(2026, 1, 2, 3, 4);
    Shortform shortform = restored(1L, ShortformStatus.HIDDEN, firstPublishedAt);

    shortform.publish();

    assertEquals(firstPublishedAt, shortform.getPublishedAt());
    assertEquals(ShortformStatus.PUBLISHED, shortform.getStatus());
  }

  private Shortform shortform() {
    return Shortform.create(1L, "제목", "설명", 15);
  }

  private Shortform restored(Long sellerId, ShortformStatus status, LocalDateTime publishedAt) {
    return Shortform.restore(
        1L,
        "public-id",
        sellerId,
        "제목",
        "설명",
        15,
        status,
        publishedAt,
        LocalDateTime.of(2026, 1, 1, 0, 0),
        LocalDateTime.of(2026, 1, 1, 0, 0),
        null);
  }
}
