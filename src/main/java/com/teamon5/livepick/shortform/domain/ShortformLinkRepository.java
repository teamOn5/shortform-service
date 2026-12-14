package com.teamon5.livepick.shortform.domain;

public interface ShortformLinkRepository {

  ShortformLinks findByShortformId(Long shortformId);
}
