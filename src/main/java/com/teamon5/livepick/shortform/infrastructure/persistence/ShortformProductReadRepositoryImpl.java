package com.teamon5.livepick.shortform.infrastructure.persistence;

import com.teamon5.livepick.shortform.domain.ShortformProduct;
import com.teamon5.livepick.shortform.domain.ShortformProductReadRepository;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShortformProductReadRepositoryImpl implements ShortformProductReadRepository {

  private final ShortformProductReadJpaRepository jpaRepository;

  @Override
  public Optional<ShortformProduct> findBySkuId(Long skuId) {
    if (skuId == null) {
      return Optional.empty();
    }
    return jpaRepository.findById(skuId).map(ShortformProductReadEntity::toDomain);
  }

  @Override
  public List<ShortformProduct> findBySkuIds(Collection<Long> skuIds) {
    if (skuIds == null || skuIds.isEmpty()) {
      return List.of();
    }
    List<Long> ids = skuIds.stream().filter(Objects::nonNull).distinct().toList();
    if (ids.isEmpty()) {
      return List.of();
    }
    return jpaRepository.findBySkuIdInOrderBySkuIdAsc(ids).stream()
        .map(ShortformProductReadEntity::toDomain)
        .toList();
  }
}
