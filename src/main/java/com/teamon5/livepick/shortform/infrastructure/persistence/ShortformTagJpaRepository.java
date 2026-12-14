package com.teamon5.livepick.shortform.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ShortformTagJpaRepository extends JpaRepository<ShortformTagEntity, ShortformTagId> {

  @Query("select t from ShortformTagEntity t where t.id.shortformId = :shortformId")
  List<ShortformTagEntity> findByShortformId(@Param("shortformId") Long shortformId);
}
