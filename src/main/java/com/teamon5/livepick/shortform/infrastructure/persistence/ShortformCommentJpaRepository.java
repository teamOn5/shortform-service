package com.teamon5.livepick.shortform.infrastructure.persistence;

import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ShortformCommentJpaRepository extends JpaRepository<ShortformCommentEntity, Long> {

  // clearAutomatically는 UPDATE 뒤 영속성 컨텍스트를 비운다.
  // 같은 트랜잭션에서 엔티티를 읽은 뒤 필드를 바꾸면 변경 감지가 동작하지 않는다.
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
      @Param("userId") UUID userId,
      @Param("now") LocalDateTime now);
}
