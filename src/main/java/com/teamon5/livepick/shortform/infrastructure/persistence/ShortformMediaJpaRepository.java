package com.teamon5.livepick.shortform.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ShortformMediaJpaRepository extends JpaRepository<ShortformMediaEntity, ShortformMediaId> {

  @Query("select m from ShortformMediaEntity m where m.id.shortformId = :shortformId")
  List<ShortformMediaEntity> findByShortformId(@Param("shortformId") Long shortformId);
}
