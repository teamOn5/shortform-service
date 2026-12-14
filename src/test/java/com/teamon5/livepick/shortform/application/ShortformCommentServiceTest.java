package com.teamon5.livepick.shortform.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.teamon5.livepick.shortform.domain.Shortform;
import com.teamon5.livepick.shortform.domain.ShortformComment;
import com.teamon5.livepick.shortform.domain.ShortformCommentRepository;
import com.teamon5.livepick.shortform.domain.ShortformRepository;
import com.teamon5.livepick.shortform.domain.exception.CommentForbiddenException;
import com.teamon5.livepick.shortform.domain.exception.CommentNotFoundException;
import com.teamon5.livepick.shortform.domain.exception.IllegalShortformStateException;
import com.teamon5.livepick.shortform.domain.exception.InvalidShortformException;
import com.teamon5.livepick.shortform.domain.exception.LoginRequiredException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class ShortformCommentServiceTest {

  private static final UUID SELLER = UUID.fromString("00000000-0000-0000-0000-000000000001");
  private static final UUID USER = UUID.fromString("00000000-0000-0000-0000-000000000003");
  private static final UUID OTHER_USER = UUID.fromString("00000000-0000-0000-0000-000000000008");

  @Mock
  private ShortformRepository shortformRepository;

  @Mock
  private ShortformCommentRepository commentRepository;

  private ShortformCommentService service;

  @BeforeEach
  void setUp() {
    service = new ShortformCommentService(shortformRepository, commentRepository);
  }

  @Test
  void writeSavesVisibleCommentAndIncreasesCount() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(published()));
    when(commentRepository.save(9L, USER, "조명 예뻐요")).thenReturn(comment(1L, USER, "조명 예뻐요", true));

    ShortformComment saved = service.write(9L, USER, "  조명 예뻐요  ");

    assertEquals("조명 예뻐요", saved.body());
    verify(commentRepository).addCommentCount(9L, 1);
  }

  @Test
  void writeRequiresLogin() {
    assertThrows(LoginRequiredException.class, () -> service.write(9L, null, "안녕"));
    verify(commentRepository, never()).save(any(), any(), any());
  }

  @Test
  void unpublishedShortformRejectsWrite() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(Shortform.create(SELLER, "제목", null, 12)));

    assertThrows(IllegalShortformStateException.class, () -> service.write(9L, USER, "안녕"));
    verify(commentRepository, never()).addCommentCount(9L, 1);
  }

  @Test
  void deleteRejectsAnotherUsersComment() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(published()));
    when(commentRepository.findById(4L)).thenReturn(Optional.of(comment(4L, USER, "내 댓글", true)));

    assertThrows(CommentForbiddenException.class, () -> service.delete(9L, 4L, OTHER_USER));
    verify(commentRepository, never()).addCommentCount(9L, -1);
  }

  @Test
  void deleteDecreasesCountWhenVisibleCommentIsRemoved() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(published()));
    when(commentRepository.findById(4L)).thenReturn(Optional.of(comment(4L, USER, "내 댓글", true)));
    when(commentRepository.markDeleted(4L, 9L, USER)).thenReturn(true);

    service.delete(9L, 4L, USER);

    verify(commentRepository).addCommentCount(9L, -1);
  }

  @Test
  void deleteRejectsCommentOnAnotherShortform() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(published()));
    when(commentRepository.findById(4L)).thenReturn(Optional.of(commentOn(4L, 8L, USER, "다른 숏폼", true)));

    assertThrows(CommentNotFoundException.class, () -> service.delete(9L, 4L, USER));
    verify(commentRepository, never()).markDeleted(4L, 9L, USER);
    verify(commentRepository, never()).addCommentCount(9L, -1);
  }

  @Test
  void deleteRejectsAlreadyDeletedComment() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(published()));
    when(commentRepository.findById(4L)).thenReturn(Optional.of(comment(4L, USER, "지운 댓글", false)));

    assertThrows(CommentNotFoundException.class, () -> service.delete(9L, 4L, USER));
    verify(commentRepository, never()).markDeleted(4L, 9L, USER);
  }

  @Test
  void writeRejectsEmptyBlankAndTooLongBody() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(published()));

    assertThrows(InvalidShortformException.class, () -> service.write(9L, USER, ""));
    assertThrows(InvalidShortformException.class, () -> service.write(9L, USER, "   "));
    assertThrows(InvalidShortformException.class,
        () -> service.write(9L, USER, "가".repeat(ShortformComment.MAX_BODY_LENGTH + 1)));
    verify(commentRepository, never()).save(any(), any(), any());
  }

  @Test
  void listReturnsTheVisiblePageFromTheRepository() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(published()));
    when(commentRepository.findVisible(9L, 0, 20)).thenReturn(List.of(
        comment(2L, USER, "보여요", true)));

    ShortformCommentService.CommentPage page = service.list(9L, 0, 20);

    assertEquals(1, page.comments().size());
    assertEquals("보여요", page.comments().get(0).body());
    assertFalse(page.hasNext());
  }

  @Test
  void listCapsPageSoOffsetStaysInIntRange() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(published()));
    when(commentRepository.findVisible(9L, ShortformCommentService.MAX_PAGE, 50)).thenReturn(List.of());

    service.list(9L, Integer.MAX_VALUE, 50);

    verify(commentRepository).findVisible(9L, ShortformCommentService.MAX_PAGE, 50);
  }

  @Test
  void listHasNextWhenOneExtraVisibleCommentExists() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(published()));
    when(commentRepository.findVisible(9L, 0, 1)).thenReturn(List.of(
        comment(2L, USER, "최신", true),
        comment(1L, USER, "이전", true)));

    ShortformCommentService.CommentPage page = service.list(9L, 0, 1);

    assertEquals(1, page.comments().size());
    assertTrue(page.hasNext());
  }

  private Shortform published() {
    Shortform shortform = Shortform.create(SELLER, "제목", null, 12);
    shortform.publish();
    return shortform;
  }

  private ShortformComment comment(Long id, UUID userId, String body, boolean visible) {
    return commentOn(id, 9L, userId, body, visible);
  }

  private ShortformComment commentOn(Long id, Long shortformId, UUID userId, String body, boolean visible) {
    return new ShortformComment(id, shortformId, userId, body, visible, LocalDateTime.of(2026, 12, 10, 9, 0));
  }
}
