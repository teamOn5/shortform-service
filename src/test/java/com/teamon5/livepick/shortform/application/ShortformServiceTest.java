package com.teamon5.livepick.shortform.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shortform.application.command.CreateShortformCommand;
import com.teamon5.livepick.shortform.application.command.UpdateShortformCommand;
import com.teamon5.livepick.shortform.domain.Shortform;
import com.teamon5.livepick.shortform.domain.ShortformReactionRepository;
import com.teamon5.livepick.shortform.domain.ShortformRepository;
import com.teamon5.livepick.shortform.domain.ShortformStatus;
import com.teamon5.livepick.shortform.domain.exception.LoginRequiredException;
import com.teamon5.livepick.shortform.domain.exception.ShortformErrorCode;
import com.teamon5.livepick.shortform.domain.exception.ShortformNotFoundException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ShortformServiceTest {

  private static final UUID OWNER = UUID.fromString("00000000-0000-0000-0000-000000000001");
  private static final UUID OTHER = UUID.fromString("00000000-0000-0000-0000-000000000002");

  @Mock
  private ShortformRepository shortformRepository;

  @Mock
  private ShortformReactionRepository reactionRepository;

  @InjectMocks
  private ShortformService service;

  @Test
  void createUsesRequesterAsSeller() {
    when(shortformRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

    Shortform created = service.create(
        new ShortformActor(OWNER, "SELLER"), new CreateShortformCommand("제목", null, 15));

    assertEquals(OWNER, created.getSellerId());
  }

  @Test
  void createRequiresLogin() {
    assertThrows(LoginRequiredException.class, () -> service.create(
        new ShortformActor(null, null), new CreateShortformCommand("제목", null, 15)));
  }

  @Test
  void memberCannotCreate() {
    BusinessException e = assertThrows(BusinessException.class, () -> service.create(
        new ShortformActor(OWNER, "MEMBER"), new CreateShortformCommand("제목", null, 15)));

    assertEquals(ShortformErrorCode.SELLER_REQUIRED, e.getErrorCode());
    verify(shortformRepository, never()).save(any());
  }

  @Test
  void otherSellerCannotUpdatePublishOrHide() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(Shortform.create(OWNER, "제목", null, 15)));
    ShortformActor other = new ShortformActor(OTHER, "SELLER");

    assertForbidden(() -> service.update(other, 9L, new UpdateShortformCommand("새 제목", null)));
    assertForbidden(() -> service.publish(other, 9L));
    assertForbidden(() -> service.hide(other, 9L));
    verify(shortformRepository, never()).save(any());
  }

  @Test
  void ownerCanPublish() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(Shortform.create(OWNER, "제목", null, 15)));
    when(shortformRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

    Shortform published = service.publish(new ShortformActor(OWNER, "SELLER"), 9L);

    assertEquals(ShortformStatus.PUBLISHED, published.getStatus());
  }

  @Test
  void managerCanHideAnySellersShortform() {
    Shortform shortform = Shortform.create(OWNER, "제목", null, 15);
    shortform.publish();
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(shortform));
    when(shortformRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

    Shortform hidden = service.hide(new ShortformActor(OTHER, "MANAGER"), 9L);

    assertEquals(ShortformStatus.HIDDEN, hidden.getStatus());
  }

  @Test
  void unpublishedShortformIsOnlyVisibleToOwnerAndManager() {
    Shortform draft = Shortform.create(OWNER, "제목", null, 15);
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(draft));

    assertThrows(ShortformNotFoundException.class, () -> service.get(new ShortformActor(null, null), 9L));
    assertThrows(ShortformNotFoundException.class, () -> service.get(new ShortformActor(OTHER, "SELLER"), 9L));
    assertEquals(draft, service.get(new ShortformActor(OWNER, "SELLER"), 9L));
    assertEquals(draft, service.get(new ShortformActor(OTHER, "MANAGER"), 9L));
  }

  @Test
  void publishedShortformIsVisibleToEveryone() {
    Shortform published = Shortform.create(OWNER, "제목", null, 15);
    published.publish();
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(published));

    assertEquals(published, service.get(new ShortformActor(null, null), 9L));
  }

  private static void assertForbidden(org.junit.jupiter.api.function.Executable call) {
    BusinessException e = assertThrows(BusinessException.class, call);
    assertEquals(ShortformErrorCode.SHORTFORM_FORBIDDEN, e.getErrorCode());
  }
}
