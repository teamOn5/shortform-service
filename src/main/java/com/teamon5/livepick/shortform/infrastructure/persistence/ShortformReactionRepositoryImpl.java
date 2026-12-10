package com.teamon5.livepick.shortform.infrastructure.persistence;

import com.teamon5.livepick.shortform.domain.ShortformReactionRepository;
import java.time.LocalDateTime;
import java.util.Optional;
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
    statsJpaRepository.increaseView(shortformId, LocalDateTime.now());
    return statsJpaRepository.findViewCount(shortformId);
  }

  @Override
  public int addLike(Long shortformId, int delta) {
    statsJpaRepository.addLike(shortformId, delta, LocalDateTime.now());
    return statsJpaRepository.findLikeCount(shortformId);
  }

  @Override
  public Optional<Boolean> findLikeActive(Long userId, Long shortformId) {
    return likeJpaRepository.findById(new ShortformLikeId(userId, shortformId))
        .map(ShortformLikeEntity::isActive);
  }

  @Override
  public void saveActiveLike(Long userId, Long shortformId) {
    ShortformLikeId id = new ShortformLikeId(userId, shortformId);
    ShortformLikeEntity like = likeJpaRepository.findById(id)
        .orElseGet(() -> ShortformLikeEntity.create(userId, shortformId));
    like.activate();
    likeJpaRepository.saveAndFlush(like);
  }

  @Override
  public void cancelLike(Long userId, Long shortformId) {
    ShortformLikeEntity like = likeJpaRepository.findById(new ShortformLikeId(userId, shortformId))
        .orElseThrow();
    like.cancel();
    likeJpaRepository.saveAndFlush(like);
  }
}
