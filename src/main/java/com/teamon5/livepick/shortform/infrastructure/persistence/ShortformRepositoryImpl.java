package com.teamon5.livepick.shortform.infrastructure.persistence;

import com.teamon5.livepick.shortform.domain.Shortform;
import com.teamon5.livepick.shortform.domain.ShortformRepository;
import com.teamon5.livepick.shortform.domain.exception.ShortformNotFoundException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ShortformRepositoryImpl implements ShortformRepository {

  private final ShortformJpaRepository shortformJpaRepository;

  @Override
  public Shortform save(Shortform shortform) {
    if (shortform.getId() == null) {
      return shortformJpaRepository.save(ShortformEntity.from(shortform)).toDomain();
    }

    ShortformEntity entity = shortformJpaRepository.findById(shortform.getId())
        .orElseThrow(() -> new ShortformNotFoundException(shortform.getId()));
    entity.apply(shortform);
    return shortformJpaRepository.save(entity).toDomain();
  }

  @Override
  public Optional<Shortform> findById(Long id) {
    return shortformJpaRepository.findById(id).map(ShortformEntity::toDomain);
  }
}
