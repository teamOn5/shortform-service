package com.teamon5.livepick.shortform.infrastructure.persistence;

import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ShortformCommentJpaRepository extends JpaRepository<ShortformCommentEntity, Long> {

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("update ShortformCommentEntity c"
      + " set c.status = com.teamon5.livepick.shortform.infrastructure.persistence"
      + ".ShortformCommentStatus.DELETED, c.updatedAt = :now"
      + " where c.id = :commentId and c.shortformId = :shortformId and c.userId = :userId"
      + " and c.status = com.teamon5.livepick.shortform.infrastructure.persistence"
      + ".ShortformCommentStatus.VISIBLE")
  int markDeleted(
      @Param("commentId") Long commentId,
      @Param("shortformId") Long shortformId,
      @Param("userId") Long userId,
      @Param("now") LocalDateTime now);
}
