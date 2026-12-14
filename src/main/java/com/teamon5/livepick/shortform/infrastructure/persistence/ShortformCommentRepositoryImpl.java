package com.teamon5.livepick.shortform.infrastructure.persistence;

import com.teamon5.livepick.shortform.domain.ShortformComment;
import com.teamon5.livepick.shortform.domain.ShortformCommentRepository;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ShortformCommentRepositoryImpl implements ShortformCommentRepository {

  private final ShortformCommentJpaRepository commentJpaRepository;
  private final ShortformStatsJpaRepository statsJpaRepository;
  private final EntityManager entityManager;

  @Override
  public ShortformComment save(Long shortformId, UUID userId, String body) {
    ShortformCommentEntity saved = commentJpaRepository.saveAndFlush(
        ShortformCommentEntity.create(shortformId, userId, body));
    return toDomain(saved);
  }

  @Override
  public Optional<ShortformComment> findById(Long commentId) {
    return commentJpaRepository.findById(commentId).map(this::toDomain);
  }

  @Override
  public List<ShortformComment> findVisible(Long shortformId, int page, int size) {
    List<ShortformCommentEntity> rows = entityManager.createQuery(
            "select c from ShortformCommentEntity c"
                + " where c.shortformId = :shortformId"
                + " and c.status = com.teamon5.livepick.shortform.infrastructure.persistence"
                + ".ShortformCommentStatus.VISIBLE"
                + " order by c.createdAt desc, c.id desc",
            ShortformCommentEntity.class)
        .setParameter("shortformId", shortformId)
        .setFirstResult(page * size)
        .setMaxResults(size + 1)
        .getResultList();
    return rows.stream().map(this::toDomain).toList();
  }

  @Override
  public boolean markDeleted(Long commentId, Long shortformId, UUID userId) {
    return commentJpaRepository.markDeleted(commentId, shortformId, userId, LocalDateTime.now()) == 1;
  }

  @Override
  public void addCommentCount(Long shortformId, int delta) {
    int updated = statsJpaRepository.addComment(shortformId, delta, LocalDateTime.now());
    if (updated == 0) {
      throw new IllegalStateException("댓글 수를 바꿀 수 없습니다. shortformId=" + shortformId);
    }
  }

  private ShortformComment toDomain(ShortformCommentEntity entity) {
    return new ShortformComment(
        entity.getId(),
        entity.getShortformId(),
        entity.getUserId(),
        entity.getBody(),
        entity.getStatus() == ShortformCommentStatus.VISIBLE,
        entity.getCreatedAt());
  }
}
