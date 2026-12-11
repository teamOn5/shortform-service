package com.teamon5.livepick.shortform.domain;

/**
 * 숏폼에 연결한 판매 상품의 구매 가능 상태. product-service의 상품 상태, 옵션 조합 상태, 노출 여부, 재고로 정해진다.
 */
public enum ProductAvailability {
  AVAILABLE,
  SOLD_OUT,
  NOT_FOR_SALE
}
