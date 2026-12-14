package com.teamon5.livepick.shortform.infrastructure.persistence;

import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ShortformMediaFileJpaRepository extends JpaRepository<ShortformMediaFileEntity, Long> {

  // 같은 업로드를 두 번 완료해도 pending 행만 바뀌므로 한 번만 반영된다.
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("update ShortformMediaFileEntity f"
      + " set f.status = 'completed', f.completedAt = :now, f.updatedAt = :now"
      + " where f.id = :mediaId and f.status = 'pending'")
  int markCompleted(@Param("mediaId") Long mediaId, @Param("now") LocalDateTime now);
}
