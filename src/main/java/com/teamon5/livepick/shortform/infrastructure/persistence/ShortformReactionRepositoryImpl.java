package com.teamon5.livepick.shortform.infrastructure.persistence;

import com.teamon5.livepick.shortform.domain.ShortformReactionRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ShortformReactionRepositoryImpl implements ShortformReactionRepository {

  private final ShortformStatsJpaRepository statsJpaRepository;
  private final ShortformLikeJpaRepository likeJpaRepository;

  @Override
  public void ensureStats(Long shortformId) {
    if (!statsJpaRepository.existsById(shortformId)) {
      statsJpaRepository.save(ShortformStatsEntity.create(shortformId));
    }
  }

  @Override
  public long increaseView(Long shortformId) {
    int updated = statsJpaRepository.increaseView(shortformId, LocalDateTime.now());
    if (updated == 0) {
      throw new IllegalStateException("숏폼 통계 행이 없습니다. shortformId=" + shortformId);
    }
    return statsJpaRepository.findViewCount(shortformId);
  }

  @Override
  public int addLike(Long shortformId, int delta) {
    int updated = statsJpaRepository.addLike(shortformId, delta, LocalDateTime.now());
    if (updated == 0) {
      throw new IllegalStateException("좋아요 수를 바꿀 수 없습니다. shortformId=" + shortformId);
    }
    return statsJpaRepository.findLikeCount(shortformId);
  }

  @Override
  public Optional<Boolean> findLikeActive(UUID userId, Long shortformId) {
    return likeJpaRepository.findById(new ShortformLikeId(userId, shortformId))
        .map(ShortformLikeEntity::isActive);
  }

  @Override
  public void saveFirstLike(UUID userId, Long shortformId) {
    likeJpaRepository.saveAndFlush(ShortformLikeEntity.create(userId, shortformId));
  }

  @Override
  public boolean reactivateLike(UUID userId, Long shortformId) {
    return likeJpaRepository.changeStatus(
        new ShortformLikeId(userId, shortformId),
        ShortformLikeStatus.CANCELED,
        ShortformLikeStatus.ACTIVE,
        LocalDateTime.now()) == 1;
  }

  @Override
  public boolean cancelLike(UUID userId, Long shortformId) {
    return likeJpaRepository.changeStatus(
        new ShortformLikeId(userId, shortformId),
        ShortformLikeStatus.ACTIVE,
        ShortformLikeStatus.CANCELED,
        LocalDateTime.now()) == 1;
  }
}
