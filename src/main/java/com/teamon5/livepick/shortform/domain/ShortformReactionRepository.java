package com.teamon5.livepick.shortform.domain;

import java.util.Optional;

/**
 * 조회수와 좋아요는 shortforms 본문이 아니라 shortform_stats, shortform_likes에 둔다.
 */
public interface ShortformReactionRepository {

  void ensureStats(Long shortformId);

  long increaseView(Long shortformId);

  int addLike(Long shortformId, int delta);

  Optional<Boolean> findLikeActive(Long userId, Long shortformId);

  /** 처음 누르는 좋아요. 이미 행이 있으면 DataIntegrityViolationException. */
  void saveFirstLike(Long userId, Long shortformId);

  /** canceled → active. 실제로 바뀌었으면 true. */
  boolean reactivateLike(Long userId, Long shortformId);

  /** active → canceled. 실제로 바뀌었으면 true. */
  boolean cancelLike(Long userId, Long shortformId);
}
