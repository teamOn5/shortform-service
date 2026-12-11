package com.teamon5.livepick.shortform.infrastructure.persistence;

import com.teamon5.livepick.shortform.domain.ProductAvailability;
import com.teamon5.livepick.shortform.domain.ShortformProduct;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * shortform_product_read. DDL은 src/main/resources/db/shortform_product_read.sql 이다.
 */
@Entity
@Table(
    name = "shortform_product_read",
    uniqueConstraints = {
        @UniqueConstraint(name = "UK_SHORTFORM_PRODUCT_READ_COMBINATION_UUID", columnNames = "combination_uuid")
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShortformProductReadEntity {

  @Id
  @Column(name = "sku_id", nullable = false)
  private Long skuId;

  @Column(name = "combination_uuid", nullable = false, columnDefinition = "char(36)")
  private String combinationUuid;

  @Column(name = "product_id", nullable = false)
  private Long productId;

  @Column(name = "product_uuid", nullable = false, columnDefinition = "char(36)")
  private String productUuid;

  @Column(name = "shop_id", nullable = false)
  private Long shopId;

  @Column(name = "product_name", nullable = false, length = 200)
  private String productName;

  @Column(name = "option_label", nullable = false, length = 200)
  private String optionLabel;

  @Column(name = "representative_image_url", length = 1000)
  private String representativeImageUrl;

  @Column(name = "regular_unit_price", nullable = false)
  private long regularUnitPrice;

  @Column(name = "sale_unit_price", nullable = false)
  private long saleUnitPrice;

  @Enumerated(EnumType.STRING)
  @Column(name = "availability", nullable = false, length = 20)
  private ProductAvailability availability;

  @Column(name = "last_event_at", nullable = false, columnDefinition = "datetime(6)")
  private LocalDateTime lastEventAt;

  @Column(name = "updated_at", nullable = false, columnDefinition = "datetime(6)")
  private LocalDateTime updatedAt;

  ShortformProduct toDomain() {
    return new ShortformProduct(
        skuId,
        combinationUuid,
        productId,
        productUuid,
        shopId,
        productName,
        optionLabel,
        representativeImageUrl,
        regularUnitPrice,
        saleUnitPrice,
        availability,
        lastEventAt);
  }
}
