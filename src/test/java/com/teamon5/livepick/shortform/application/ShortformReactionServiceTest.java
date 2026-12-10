package com.teamon5.livepick.shortform.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.teamon5.livepick.shortform.domain.Shortform;
import com.teamon5.livepick.shortform.domain.ShortformReactionRepository;
import com.teamon5.livepick.shortform.domain.ShortformRepository;
import com.teamon5.livepick.shortform.domain.exception.AlreadyLikedException;
import com.teamon5.livepick.shortform.domain.exception.IllegalShortformStateException;
import com.teamon5.livepick.shortform.domain.exception.LoginRequiredException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ShortformReactionServiceTest {

  @Mock
  private ShortformRepository shortformRepository;

  @Mock
  private ShortformReactionRepository reactionRepository;

  private ShortformReactionService service;

  @BeforeEach
  void setUp() {
    service = new ShortformReactionService(shortformRepository, reactionRepository);
  }

  @Test
  void viewIncreasesPublishedShortformOnly() {
    Shortform shortform = published();
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(shortform));
    when(reactionRepository.increaseView(9L)).thenReturn(3L);

    assertEquals(3L, service.increaseView(9L));
    verify(reactionRepository).ensureStats(9L);
  }

  @Test
  void uploadedShortformRejectsView() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(Shortform.create(1L, "제목", null, 12)));

    assertThrows(IllegalShortformStateException.class, () -> service.increaseView(9L));
    verify(reactionRepository, never()).increaseView(9L);
  }

  @Test
  void likeRequiresLoginAndRejectsDuplicate() {
    assertThrows(LoginRequiredException.class, () -> service.like(9L, null));

    Shortform shortform = published();
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(shortform));
    when(reactionRepository.findLikeActive(3L, 9L)).thenReturn(Optional.of(true));

    assertThrows(AlreadyLikedException.class, () -> service.like(9L, 3L));
    verify(reactionRepository, never()).addLike(9L, 1);
  }

  @Test
  void canceledLikeBecomesActiveAgain() {
    Shortform shortform = published();
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(shortform));
    when(reactionRepository.findLikeActive(3L, 9L)).thenReturn(Optional.of(false));
    when(reactionRepository.addLike(9L, 1)).thenReturn(4);

    assertEquals(4, service.like(9L, 3L));
    verify(reactionRepository).saveActiveLike(3L, 9L);
  }

  private Shortform published() {
    Shortform shortform = Shortform.create(1L, "제목", null, 12);
    shortform.publish();
    return shortform;
  }
}
