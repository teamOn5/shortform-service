package com.teamon5.livepick.shortform.infrastructure.persistence;

import com.teamon5.livepick.shortform.domain.ShortformStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ShortformMediaJpaRepository extends JpaRepository<ShortformMediaEntity, ShortformMediaId> {

  @Query("select count(m) > 0 from ShortformMediaEntity m, ShortformEntity s"
      + " where m.id.mediaId = :mediaId and s.id = m.id.shortformId"
      + " and s.status = :status and s.deletedAt is null")
  boolean existsLinkedShortform(@Param("mediaId") Long mediaId, @Param("status") ShortformStatus status);

  @Query("select m from ShortformMediaEntity m where m.id.shortformId = :shortformId")
  List<ShortformMediaEntity> findByShortformId(@Param("shortformId") Long shortformId);
}
