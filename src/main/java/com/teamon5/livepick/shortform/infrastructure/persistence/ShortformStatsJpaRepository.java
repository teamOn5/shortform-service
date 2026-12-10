package com.teamon5.livepick.shortform.infrastructure.persistence;

import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ShortformStatsJpaRepository extends JpaRepository<ShortformStatsEntity, Long> {

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("update ShortformStatsEntity s"
      + " set s.viewCount = s.viewCount + 1, s.updatedAt = :now"
      + " where s.shortformId = :shortformId")
  int increaseView(@Param("shortformId") Long shortformId, @Param("now") LocalDateTime now);

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("update ShortformStatsEntity s"
      + " set s.likeCount = s.likeCount + :delta, s.updatedAt = :now"
      + " where s.shortformId = :shortformId and s.likeCount + :delta >= 0")
  int addLike(
      @Param("shortformId") Long shortformId,
      @Param("delta") int delta,
      @Param("now") LocalDateTime now);

  @Query("select s.viewCount from ShortformStatsEntity s where s.shortformId = :shortformId")
  long findViewCount(@Param("shortformId") Long shortformId);

  @Query("select s.likeCount from ShortformStatsEntity s where s.shortformId = :shortformId")
  int findLikeCount(@Param("shortformId") Long shortformId);

  // clearAutomatically는 UPDATE 뒤 영속성 컨텍스트를 비운다.
  // 같은 트랜잭션에서 엔티티를 읽은 뒤 필드를 바꾸면 변경 감지가 동작하지 않는다.
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("update ShortformStatsEntity s"
      + " set s.commentCount = s.commentCount + :delta, s.updatedAt = :now"
      + " where s.shortformId = :shortformId and s.commentCount + :delta >= 0")
  int addComment(
      @Param("shortformId") Long shortformId,
      @Param("delta") int delta,
      @Param("now") LocalDateTime now);
}
