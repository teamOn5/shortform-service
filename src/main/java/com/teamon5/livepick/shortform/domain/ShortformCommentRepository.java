package com.teamon5.livepick.shortform.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShortformCommentRepository {

  ShortformComment save(Long shortformId, UUID userId, String body);

  Optional<ShortformComment> findById(Long commentId);

  /**
   * visible 댓글만 최신순으로 가져온다. 다음 페이지가 있는지 보려고 size보다 하나 더 가져온다.
   */
  List<ShortformComment> findVisible(Long shortformId, int page, int size);

  /** status가 visible인 행만 deleted로 바꾼다. 바뀐 행이 1이면 true. */
  boolean markDeleted(Long commentId, Long shortformId, UUID userId);

  void addCommentCount(Long shortformId, int delta);
}
