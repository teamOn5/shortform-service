package com.teamon5.livepick.shortform.infrastructure.persistence;

import com.teamon5.livepick.shortform.domain.ShortformLinkRepository;
import com.teamon5.livepick.shortform.domain.ShortformLinks;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ShortformLinkRepositoryImpl implements ShortformLinkRepository {

  private final ShortformMediaJpaRepository mediaJpaRepository;
  private final ShortformTagJpaRepository tagJpaRepository;
  private final ShortformSkuJpaRepository skuJpaRepository;
  private final ShortformLiveClipJpaRepository liveClipJpaRepository;

  @Override
  public ShortformLinks findByShortformId(Long shortformId) {
    List<ShortformLinks.Media> media = mediaJpaRepository.findByShortformId(shortformId).stream()
        .map(entity -> new ShortformLinks.Media(entity.getId().getMediaId(), entity.getRole().value()))
        .sorted(Comparator.comparing(ShortformLinks.Media::role).thenComparing(ShortformLinks.Media::mediaId))
        .toList();
    List<ShortformLinks.Tag> tags = tagJpaRepository.findByShortformId(shortformId).stream()
        .map(entity -> new ShortformLinks.Tag(entity.getId().getTagId()))
        .sorted(Comparator.comparing(ShortformLinks.Tag::tagId))
        .toList();
    List<ShortformLinks.Sku> skus = skuJpaRepository.findByShortformId(shortformId).stream()
        .map(entity -> new ShortformLinks.Sku(entity.getId().getSkuId(), entity.getSortOrder()))
        .sorted(Comparator.comparingInt(ShortformLinks.Sku::sortOrder).thenComparing(ShortformLinks.Sku::skuId))
        .toList();
    ShortformLinks.LiveClip liveClip = liveClipJpaRepository.findById(shortformId)
        .map(entity -> new ShortformLinks.LiveClip(
            entity.getLiveId(),
            entity.getClipStartSeconds(),
            entity.getClipEndSeconds()))
        .orElse(null);
    return new ShortformLinks(media, tags, skus, liveClip);
  }
}
