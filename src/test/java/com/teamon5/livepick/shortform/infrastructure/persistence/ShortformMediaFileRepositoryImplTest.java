package com.teamon5.livepick.shortform.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.msa.common.core.type.MediaType;
import com.teamon5.livepick.shortform.domain.MediaFileStatus;
import com.teamon5.livepick.shortform.domain.ShortformMediaFile;
import com.teamon5.livepick.shortform.domain.ShortformMediaFileRepository;
import com.teamon5.livepick.shortform.domain.Shortform;
import com.teamon5.livepick.shortform.domain.ShortformRepository;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import java.util.UUID;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({ShortformMediaFileRepositoryImpl.class, ShortformRepositoryImpl.class})
@TestPropertySource(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class ShortformMediaFileRepositoryImplTest {

  private static final UUID USER = UUID.fromString("00000000-0000-0000-0000-000000000007");

  @Autowired
  private ShortformMediaFileRepository repository;

  @Autowired
  private ShortformRepository shortformRepository;

  @Autowired
  private EntityManager entityManager;

  @Test
  void savePendingThenCompleteOnlyOnce() {
    LocalDateTime expiresAt = LocalDateTime.of(2026, 12, 14, 10, 5);
    ShortformMediaFile saved = repository.savePending(
        USER, MediaType.VIDEO, "clip.mp4", "shortforms/videos/a.mp4", "video/mp4", 1024L, expiresAt);

    assertNotNull(saved.id());
    assertEquals(MediaFileStatus.PENDING, saved.status());
    assertEquals(MediaType.VIDEO, saved.mediaType());

    assertTrue(repository.markCompleted(saved.id(), LocalDateTime.now()));
    assertFalse(repository.markCompleted(saved.id(), LocalDateTime.now()));

    ShortformMediaFile found = repository.findById(saved.id()).orElseThrow();
    assertEquals(MediaFileStatus.COMPLETED, found.status());
    assertNotNull(found.completedAt());
    assertEquals("shortforms/videos/a.mp4", found.objectKey());
  }

  @Test
  void linkedOnlyWhenAttachedShortformIsPublished() {
    ShortformMediaFile media = repository.savePending(
        USER, MediaType.VIDEO, "clip.mp4", "shortforms/videos/b.mp4", "video/mp4", 1024L,
        LocalDateTime.of(2026, 12, 14, 10, 5));
    assertFalse(repository.isLinkedToPublishedShortform(media.id()));

    Shortform draft = shortformRepository.save(Shortform.create(USER, "제목", null, 15));
    entityManager.createNativeQuery(
            "insert into shortform_media (media_id, shortform_id, role) values (?, ?, 'video')")
        .setParameter(1, media.id())
        .setParameter(2, draft.getId())
        .executeUpdate();
    assertFalse(repository.isLinkedToPublishedShortform(media.id()));

    draft.publish();
    shortformRepository.save(draft);
    assertTrue(repository.isLinkedToPublishedShortform(media.id()));

    draft.hide();
    shortformRepository.save(draft);
    assertFalse(repository.isLinkedToPublishedShortform(media.id()));
  }
}
