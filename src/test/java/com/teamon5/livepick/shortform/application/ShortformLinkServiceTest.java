package com.teamon5.livepick.shortform.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.teamon5.livepick.shortform.domain.Shortform;
import com.teamon5.livepick.shortform.domain.ShortformLinkRepository;
import com.teamon5.livepick.shortform.domain.ShortformLinks;
import com.teamon5.livepick.shortform.domain.ShortformRepository;
import com.teamon5.livepick.shortform.domain.ShortformStatus;
import com.teamon5.livepick.shortform.domain.exception.ShortformNotFoundException;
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
class ShortformLinkServiceTest {

  private static final UUID SELLER = UUID.fromString("00000000-0000-0000-0000-000000000001");
  private static final UUID OTHER = UUID.fromString("00000000-0000-0000-0000-000000000002");
  private static final ShortformActor OWNER = new ShortformActor(SELLER, "SELLER");
  private static final ShortformActor ANONYMOUS = new ShortformActor(null, null);

  @Mock
  private ShortformRepository shortformRepository;

  @Mock
  private ShortformLinkRepository linkRepository;

  private ShortformLinkService service;

  @BeforeEach
  void setUp() {
    service = new ShortformLinkService(shortformRepository, linkRepository);
  }

  @Test
  void getReturnsMediaTagsSkusAndLiveClip() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(Shortform.create(SELLER, "제목", null, 12)));
    ShortformLinks links = new ShortformLinks(
        List.of(new ShortformLinks.Media(3L, "video")),
        List.of(new ShortformLinks.Tag(8L)),
        List.of(new ShortformLinks.Sku(4L, 0)),
        new ShortformLinks.LiveClip(5L, 1, 9));
    when(linkRepository.findByShortformId(9L)).thenReturn(links);

    ShortformLinks found = service.get(OWNER, 9L);

    assertEquals(3L, found.media().get(0).mediaId());
    assertEquals(8L, found.tags().get(0).tagId());
    assertEquals(4L, found.skus().get(0).skuId());
    assertEquals(5L, found.liveClip().liveId());
  }

  @Test
  void getAllowsMissingLiveClip() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(Shortform.create(SELLER, "제목", null, 12)));
    when(linkRepository.findByShortformId(9L)).thenReturn(new ShortformLinks(List.of(), List.of(), List.of(), null));

    assertNull(service.get(OWNER, 9L).liveClip());
  }

  @Test
  void getRejectsDeletedShortform() {
    Shortform deleted = Shortform.restore(
        9L,
        "11111111-1111-1111-1111-111111111111",
        SELLER,
        "제목",
        null,
        12,
        ShortformStatus.UPLOADED,
        null,
        LocalDateTime.of(2026, 12, 11, 9, 0),
        LocalDateTime.of(2026, 12, 11, 9, 0),
        LocalDateTime.of(2026, 12, 11, 10, 0));
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(deleted));

    assertThrows(ShortformNotFoundException.class, () -> service.get(OWNER, 9L));
    verify(linkRepository, never()).findByShortformId(9L);
  }

  @Test
  void unpublishedLinksAreHiddenFromOthers() {
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(Shortform.create(SELLER, "제목", null, 12)));

    assertThrows(ShortformNotFoundException.class, () -> service.get(ANONYMOUS, 9L));
    assertThrows(ShortformNotFoundException.class,
        () -> service.get(new ShortformActor(OTHER, "SELLER"), 9L));
    verify(linkRepository, never()).findByShortformId(9L);
  }

  @Test
  void hiddenLinksAreVisibleToManagerAndPublishedToEveryone() {
    Shortform hidden = Shortform.create(SELLER, "제목", null, 12);
    hidden.publish();
    hidden.hide();
    Shortform published = Shortform.create(SELLER, "제목", null, 12);
    published.publish();
    when(shortformRepository.findById(9L)).thenReturn(Optional.of(hidden));
    when(shortformRepository.findById(10L)).thenReturn(Optional.of(published));
    when(linkRepository.findByShortformId(anyLong()))
        .thenReturn(new ShortformLinks(List.of(), List.of(), List.of(), null));

    assertThrows(ShortformNotFoundException.class, () -> service.get(ANONYMOUS, 9L));
    assertNull(service.get(new ShortformActor(OTHER, "MANAGER"), 9L).liveClip());
    assertNull(service.get(ANONYMOUS, 10L).liveClip());
  }
}
