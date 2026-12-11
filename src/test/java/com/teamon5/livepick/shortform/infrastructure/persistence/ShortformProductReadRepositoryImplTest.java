package com.teamon5.livepick.shortform.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.teamon5.livepick.shortform.domain.ProductAvailability;
import com.teamon5.livepick.shortform.domain.ShortformProduct;
import com.teamon5.livepick.shortform.domain.ShortformProductReadRepository;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(ShortformProductReadRepositoryImpl.class)
@TestPropertySource(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class ShortformProductReadRepositoryImplTest {

  private static final LocalDateTime EVENT_AT = LocalDateTime.of(2026, 12, 11, 10, 0);

  @Autowired
  private ShortformProductReadRepository repository;

  @Autowired
  private EntityManager entityManager;

  @BeforeEach
  void setUp() {
    insert(30L, "c-30", "그레이 / M", null, 39000L, 29000L, "AVAILABLE");
    insert(10L, "c-10", "블랙 / S", "https://cdn.livepick/p/1.jpg", 39000L, 39000L, "SOLD_OUT");
    insert(20L, "c-20", "아이보리 / L", null, 42000L, 35000L, "NOT_FOR_SALE");
    entityManager.flush();
    entityManager.clear();
  }

  @Test
  void findBySkuIdReturnsAllColumns() {
    ShortformProduct found = repository.findBySkuId(10L).orElseThrow();

    assertEquals(10L, found.skuId());
    assertEquals("c-10", found.combinationUuid());
    assertEquals(1L, found.productId());
    assertEquals("p-1", found.productUuid());
    assertEquals(5L, found.shopId());
    assertEquals("겨울 니트", found.productName());
    assertEquals("블랙 / S", found.optionLabel());
    assertEquals("https://cdn.livepick/p/1.jpg", found.representativeImageUrl());
    assertEquals(39000L, found.regularUnitPrice());
    assertEquals(39000L, found.saleUnitPrice());
    assertEquals(ProductAvailability.SOLD_OUT, found.availability());
    assertEquals(EVENT_AT, found.lastEventAt());
  }

  @Test
  void findBySkuIdReturnsEmptyForUnknownOrNull() {
    assertTrue(repository.findBySkuId(999L).isEmpty());
    assertTrue(repository.findBySkuId(null).isEmpty());
  }

  @Test
  void findBySkuIdsSkipsUnknownAndSortsBySkuId() {
    List<ShortformProduct> found = repository.findBySkuIds(List.of(30L, 999L, 10L, 30L));

    assertEquals(List.of(10L, 30L), found.stream().map(ShortformProduct::skuId).toList());
    assertNull(found.get(1).representativeImageUrl());
  }

  @Test
  void findBySkuIdsReturnsEmptyForEmptyOrNullInput() {
    assertTrue(repository.findBySkuIds(List.of()).isEmpty());
    assertTrue(repository.findBySkuIds(null).isEmpty());
    assertTrue(repository.findBySkuIds(Arrays.asList((Long) null)).isEmpty());
  }

  private void insert(
      Long skuId, String combinationUuid, String optionLabel, String imageUrl,
      long regularUnitPrice, long saleUnitPrice, String availability) {
    entityManager.createNativeQuery("insert into shortform_product_read"
            + " (sku_id, combination_uuid, product_id, product_uuid, shop_id, product_name, option_label,"
            + " representative_image_url, regular_unit_price, sale_unit_price, availability,"
            + " last_event_at, updated_at)"
            + " values (?, ?, 1, 'p-1', 5, '겨울 니트', ?, ?, ?, ?, ?, ?, ?)")
        .setParameter(1, skuId)
        .setParameter(2, combinationUuid)
        .setParameter(3, optionLabel)
        .setParameter(4, imageUrl)
        .setParameter(5, regularUnitPrice)
        .setParameter(6, saleUnitPrice)
        .setParameter(7, availability)
        .setParameter(8, EVENT_AT)
        .setParameter(9, EVENT_AT)
        .executeUpdate();
  }
}
