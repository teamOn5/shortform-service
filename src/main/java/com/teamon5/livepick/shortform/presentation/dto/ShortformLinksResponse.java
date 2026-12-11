package com.teamon5.livepick.shortform.presentation.dto;

import com.teamon5.livepick.shortform.domain.ShortformLinks;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "숏폼에 연결된 미디어, 태그, 상품, 라이브 클립")
public record ShortformLinksResponse(
    @Schema(description = "영상·썸네일. 숏폼당 role마다 하나") List<Media> media,
    @Schema(description = "연결된 태그 id") List<Tag> tags,
    @Schema(description = "연결된 판매 상품. sortOrder 오름차순") List<Sku> skus,
    @Schema(description = "라이브에서 잘라 만든 경우만 있다") LiveClip liveClip) {

  public static ShortformLinksResponse from(ShortformLinks links) {
    return new ShortformLinksResponse(
        links.media().stream().map(media -> new Media(media.mediaId(), media.role())).toList(),
        links.tags().stream().map(tag -> new Tag(tag.tagId())).toList(),
        links.skus().stream().map(sku -> new Sku(sku.skuId(), sku.sortOrder())).toList(),
        links.liveClip() == null ? null : new LiveClip(
            links.liveClip().liveId(),
            links.liveClip().clipStartSeconds(),
            links.liveClip().clipEndSeconds()));
  }

  public record Media(
      @Schema(description = "media_assets.id") Long mediaId,
      @Schema(description = "video 또는 thumbnail") String role) {
  }

  public record Tag(@Schema(description = "tags.id") Long tagId) {
  }

  public record Sku(
      @Schema(description = "product_skus.id") Long skuId,
      @Schema(description = "노출 순서") int sortOrder) {
  }

  public record LiveClip(
      @Schema(description = "lives.id") Long liveId,
      @Schema(description = "클립 시작 초") int clipStartSeconds,
      @Schema(description = "클립 끝 초") int clipEndSeconds) {
  }
}
