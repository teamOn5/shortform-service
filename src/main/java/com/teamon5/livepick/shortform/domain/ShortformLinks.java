package com.teamon5.livepick.shortform.domain;

import java.util.List;

public record ShortformLinks(
    List<Media> media,
    List<Tag> tags,
    List<Sku> skus,
    LiveClip liveClip) {

  public record Media(Long mediaId, String role) {
  }

  public record Tag(Long tagId) {
  }

  public record Sku(Long skuId, int sortOrder) {
  }

  public record LiveClip(Long liveId, int clipStartSeconds, int clipEndSeconds) {
  }
}
