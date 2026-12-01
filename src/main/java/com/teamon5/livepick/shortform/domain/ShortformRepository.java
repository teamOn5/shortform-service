package com.teamon5.livepick.shortform.domain;

import java.util.Optional;

public interface ShortformRepository {

  Shortform save(Shortform shortform);

  Optional<Shortform> findById(Long id);
}
