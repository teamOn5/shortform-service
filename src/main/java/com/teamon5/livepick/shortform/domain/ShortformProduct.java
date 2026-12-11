package com.teamon5.livepick.shortform.domain;

import java.time.LocalDateTime;

/**
 * 숏폼 상품 조회 모델(shortform_product_read)의 한 행. 숏폼에 연결한 판매 상품(SKU)을 화면에 보여줄 때 쓴다.
 * skuId는 shortform_skus.sku_id, product-service의 option_combination_id와 같은 값이다.
 */
public record ShortformProduct(
    Long skuId,
    String combinationUuid,
    Long productId,
    String productUuid,
    Long shopId,
    String productName,
    String optionLabel,
    String representativeImageUrl,
    long regularUnitPrice,
    long saleUnitPrice,
    ProductAvailability availability,
    LocalDateTime lastEventAt) {
}
