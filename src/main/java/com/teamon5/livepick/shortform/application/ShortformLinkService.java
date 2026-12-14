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

  /** 공개 전이거나 숨긴 숏폼의 연결 정보는 등록한 판매자와 MANAGER만 본다. 아니면 404. */
  public ShortformLinks get(ShortformActor actor, Long shortformId) {
    shortformRepository.findById(shortformId)
        .filter(shortform -> shortform.getDeletedAt() == null)
        .filter(actor::canView)
        .orElseThrow(() -> new ShortformNotFoundException(shortformId));
    return linkRepository.findByShortformId(shortformId);
  }
}
