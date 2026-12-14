package com.teamon5.livepick.shortform.application;

import com.teamon5.livepick.shortform.domain.ShortformLinkRepository;
import com.teamon5.livepick.shortform.domain.ShortformLinks;
import com.teamon5.livepick.shortform.domain.ShortformRepository;
import com.teamon5.livepick.shortform.domain.exception.ShortformNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShortformLinkService {

  private final ShortformRepository shortformRepository;
  private final ShortformLinkRepository linkRepository;

  public ShortformLinks get(Long shortformId) {
    shortformRepository.findById(shortformId)
        .filter(shortform -> shortform.getDeletedAt() == null)
        .orElseThrow(() -> new ShortformNotFoundException(shortformId));
    return linkRepository.findByShortformId(shortformId);
  }
}
