package com.teamon5.livepick.shortform.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ShortformSkuJpaRepository extends JpaRepository<ShortformSkuEntity, ShortformSkuId> {

  @Query("select s from ShortformSkuEntity s where s.id.shortformId = :shortformId")
  List<ShortformSkuEntity> findByShortformId(@Param("shortformId") Long shortformId);
}
