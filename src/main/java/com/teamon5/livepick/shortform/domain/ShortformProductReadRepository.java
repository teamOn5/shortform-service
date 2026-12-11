package com.teamon5.livepick.shortform.domain;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * 숏폼 상품 조회 모델 읽기 전용 저장소. 갱신은 상품 이벤트 처리에서 한다.
 */
public interface ShortformProductReadRepository {

  Optional<ShortformProduct> findBySkuId(Long skuId);

  /**
   * 조회 모델에 없는 SKU는 결과에서 빠진다. 순서는 sku_id 오름차순이다.
   */
  List<ShortformProduct> findBySkuIds(Collection<Long> skuIds);
}
