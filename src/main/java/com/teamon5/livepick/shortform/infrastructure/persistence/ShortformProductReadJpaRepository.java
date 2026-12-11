package com.teamon5.livepick.shortform.infrastructure.persistence;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface ShortformProductReadJpaRepository extends JpaRepository<ShortformProductReadEntity, Long> {

  List<ShortformProductReadEntity> findBySkuIdInOrderBySkuIdAsc(Collection<Long> skuIds);
}
