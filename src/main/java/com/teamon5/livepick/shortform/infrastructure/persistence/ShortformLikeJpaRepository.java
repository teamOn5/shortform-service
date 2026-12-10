package com.teamon5.livepick.shortform.infrastructure.persistence;

import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ShortformLikeJpaRepository extends JpaRepository<ShortformLikeEntity, ShortformLikeId> {

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("update ShortformLikeEntity l"
      + " set l.status = :to, l.updatedAt = :now"
      + " where l.id = :id and l.status = :from")
  int changeStatus(
      @Param("id") ShortformLikeId id,
      @Param("from") ShortformLikeStatus from,
      @Param("to") ShortformLikeStatus to,
      @Param("now") LocalDateTime now);
}
