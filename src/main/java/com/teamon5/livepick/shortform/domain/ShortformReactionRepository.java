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

  void saveActiveLike(Long userId, Long shortformId);

  void cancelLike(Long userId, Long shortformId);
}
