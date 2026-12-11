-- 숏폼 상품 조회 모델 (shortform_db)
-- 숏폼에 연결한 판매 상품(shortform_skus.sku_id)을 화면에 보여줄 때 product-service를 매번 부르지 않도록 둔 복사본이다.
-- 원본은 product-service의 product, product_option_combination, product_image, product_inventory 이다.
-- 갱신은 상품 이벤트를 받아 처리한다 (이벤트 수신 구현은 별도 작업). 같은 이벤트 중복 처리는 shortform_processed_events 로 막는다.
-- 이 테이블은 조회만 하고, 숏폼 서비스의 쓰기 트랜잭션에서 바꾸지 않는다.

CREATE TABLE IF NOT EXISTS `shortform_product_read` (
	`sku_id`	BIGINT	NOT NULL	COMMENT '← product_option_combination.option_combination_id (= shortform_skus.sku_id)',
	`combination_uuid`	CHAR(36)	NOT NULL	COMMENT '← product_option_combination.combination_uuid (API optionCombinationId)',
	`product_id`	BIGINT	NOT NULL	COMMENT '← product.product_id',
	`product_uuid`	CHAR(36)	NOT NULL	COMMENT '← product.product_uuid (API productId)',
	`shop_id`	BIGINT	NOT NULL	COMMENT '← product_detail_read.shop_id',
	`product_name`	VARCHAR(200)	NOT NULL	COMMENT '← product.product_name',
	`option_label`	VARCHAR(200)	NOT NULL	COMMENT '← combination_name, 비어 있으면 옵션 값 이름을 " / "로 연결',
	`representative_image_url`	VARCHAR(1000)	NULL	COMMENT '← product_image (is_representative = 1, deleted_at IS NULL)',
	`regular_unit_price`	BIGINT	NOT NULL	COMMENT 'product.regular_price + additional_price',
	`sale_unit_price`	BIGINT	NOT NULL	COMMENT 'COALESCE(product.sale_price, product.regular_price) + additional_price',
	`availability`	VARCHAR(20)	NOT NULL	COMMENT 'AVAILABLE / SOLD_OUT / NOT_FOR_SALE',
	`last_event_at`	DATETIME(6)	NOT NULL	COMMENT '마지막으로 반영한 상품 이벤트 발생 시각 (이보다 오래된 이벤트는 무시)',
	`updated_at`	DATETIME(6)	NOT NULL	DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)	COMMENT '조회 모델 갱신 시각',
	CONSTRAINT `PK_SHORTFORM_PRODUCT_READ` PRIMARY KEY (`sku_id`),
	CONSTRAINT `UK_SHORTFORM_PRODUCT_READ_COMBINATION_UUID` UNIQUE (`combination_uuid`),
	KEY `IDX_SHORTFORM_PRODUCT_READ_PRODUCT_ID` (`product_id`)
) COMMENT '숏폼 상품 조회 모델 (숏폼에 연결한 판매 상품 표시용)';
