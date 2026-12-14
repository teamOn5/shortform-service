package com.teamon5.livepick.shortform.domain;

import java.util.Optional;
import java.util.UUID;

/**
 * 조회수와 좋아요는 shortforms 본문이 아니라 shortform_stats, shortform_likes에 둔다.
 */
public interface ShortformReactionRepository {

  void ensureStats(Long shortformId);

  long increaseView(Long shortformId);

  int addLike(Long shortformId, int delta);

  Optional<Boolean> findLikeActive(UUID userId, Long shortformId);

  /** 처음 누르는 좋아요. 이미 행이 있으면 DataIntegrityViolationException. */
  void saveFirstLike(UUID userId, Long shortformId);

  /** canceled → active. 실제로 바뀌었으면 true. */
  boolean reactivateLike(UUID userId, Long shortformId);

  /** active → canceled. 실제로 바뀌었으면 true. */
  boolean cancelLike(UUID userId, Long shortformId);
}
