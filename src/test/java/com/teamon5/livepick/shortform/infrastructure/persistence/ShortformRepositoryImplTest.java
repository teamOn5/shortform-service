package com.teamon5.livepick.shortform.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.teamon5.livepick.shortform.domain.Shortform;
import com.teamon5.livepick.shortform.domain.ShortformRepository;
import com.teamon5.livepick.shortform.domain.ShortformStatus;
import com.teamon5.livepick.shortform.domain.exception.ShortformNotFoundException;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestPropertySource;
import java.util.UUID;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(ShortformRepositoryImpl.class)
@TestPropertySource(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class ShortformRepositoryImplTest {

  private static final UUID SELLER = UUID.fromString("00000000-0000-0000-0000-000000000007");

  @Autowired
  private ShortformRepository shortformRepository;

  @Autowired
  private EntityManager entityManager;

  @Test
  void saveThenFindByIdReturnsGeneratedIdAndOriginalFields() {
    LocalDateTime createdAt = LocalDateTime.of(2026, 12, 10, 9, 0);
    Shortform created = Shortform.restore(
        null,
        "11111111-1111-1111-1111-111111111111",
        SELLER,
        "제목",
        "설명",
        15,
        ShortformStatus.UPLOADED,
        null,
        createdAt,
        createdAt,
        null);

    Shortform saved = shortformRepository.save(created);
    Shortform found = shortformRepository.findById(saved.getId()).orElseThrow();

    assertNotNull(found.getId());
    assertEquals("11111111-1111-1111-1111-111111111111", found.getPublicId());
    assertEquals(SELLER, found.getSellerId());
    assertEquals("제목", found.getTitle());
    assertEquals("설명", found.getDescription());
    assertEquals(15, found.getDurationSeconds());
    assertEquals(ShortformStatus.UPLOADED, found.getStatus());
    assertEquals(createdAt, found.getCreatedAt());
  }

  @Test
  void saveUpdatesChangedFieldsAndKeepsPublicIdAndCreatedAt() {
    Shortform saved = shortformRepository.save(Shortform.create(SELLER, "제목", "설명", 15));
    String publicId = saved.getPublicId();
    LocalDateTime createdAt = saved.getCreatedAt();

    saved.changeInfo("새 제목", "새 설명");
    saved.publish();
    Shortform updated = shortformRepository.save(saved);

    assertEquals("새 제목", updated.getTitle());
    assertEquals("새 설명", updated.getDescription());
    assertEquals(ShortformStatus.PUBLISHED, updated.getStatus());
    assertNotNull(updated.getPublishedAt());
    assertEquals(publicId, updated.getPublicId());
    assertEquals(createdAt, updated.getCreatedAt());
  }

  @Test
  void statusIsStoredAsDatabaseStringAndReadBackAsSameEnum() {
    Shortform saved = shortformRepository.save(Shortform.create(SELLER, "제목", "설명", 15));
    saved.publish();
    shortformRepository.save(saved);
    entityManager.flush();
    entityManager.clear();

    String stored = entityManager.createNativeQuery(
            "select status from shortforms where id = :id")
        .setParameter("id", saved.getId())
        .getSingleResult()
        .toString();
    Shortform reloaded = shortformRepository.findById(saved.getId()).orElseThrow();

    assertEquals(ShortformStatus.PUBLISHED.value(), stored);
    assertEquals(ShortformStatus.PUBLISHED, reloaded.getStatus());
  }

  @Test
  void saveRejectsUpdateWhenIdDoesNotExist() {
    LocalDateTime now = LocalDateTime.of(2026, 12, 10, 9, 0);
    Shortform missing = Shortform.restore(
        999L,
        "22222222-2222-2222-2222-222222222222",
        SELLER,
        "제목",
        null,
        15,
        ShortformStatus.UPLOADED,
        null,
        now,
        now,
        null);

    assertThrows(ShortformNotFoundException.class, () -> shortformRepository.save(missing));
  }

  @Test
  void saveRejectsDuplicatePublicId() {
    Shortform first = shortformRepository.save(Shortform.create(SELLER, "제목", "설명", 15));
    LocalDateTime now = LocalDateTime.of(2026, 12, 10, 9, 0);
    Shortform duplicate = Shortform.restore(
        null,
        first.getPublicId(),
        SELLER,
        "다른 제목",
        null,
        15,
        ShortformStatus.UPLOADED,
        null,
        now,
        now,
        null);

    assertThrows(DataIntegrityViolationException.class, () -> {
      shortformRepository.save(duplicate);
      entityManager.flush();
    });
  }
}
