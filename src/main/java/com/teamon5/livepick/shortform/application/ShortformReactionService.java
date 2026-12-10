package com.teamon5.livepick.shortform.application;

import com.teamon5.livepick.shortform.domain.Shortform;
import com.teamon5.livepick.shortform.domain.ShortformReactionRepository;
import com.teamon5.livepick.shortform.domain.ShortformRepository;
import com.teamon5.livepick.shortform.domain.ShortformStatus;
import com.teamon5.livepick.shortform.domain.exception.AlreadyLikedException;
import com.teamon5.livepick.shortform.domain.exception.IllegalShortformStateException;
import com.teamon5.livepick.shortform.domain.exception.LoginRequiredException;
import com.teamon5.livepick.shortform.domain.exception.NotLikedException;
import com.teamon5.livepick.shortform.domain.exception.ShortformNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ShortformReactionService {

  private final ShortformRepository shortformRepository;
  private final ShortformReactionRepository reactionRepository;

  public long increaseView(Long shortformId) {
    requirePublished(shortformId);
    reactionRepository.ensureStats(shortformId);
    return reactionRepository.increaseView(shortformId);
  }

  public int like(Long shortformId, Long userId) {
    requireUser(userId);
    requirePublished(shortformId);
    reactionRepository.ensureStats(shortformId);
    Boolean active = reactionRepository.findLikeActive(userId, shortformId).orElse(null);
    if (Boolean.TRUE.equals(active)) {
      throw new AlreadyLikedException();
    }
    if (active == null) {
      saveFirstLike(userId, shortformId);
    } else {
      reactionRepository.saveActiveLike(userId, shortformId);
    }
    return reactionRepository.addLike(shortformId, 1);
  }

  public int unlike(Long shortformId, Long userId) {
    requireUser(userId);
    requirePublished(shortformId);
    boolean active = reactionRepository.findLikeActive(userId, shortformId).orElse(false);
    if (!active) {
      throw new NotLikedException();
    }
    reactionRepository.cancelLike(userId, shortformId);
    return reactionRepository.addLike(shortformId, -1);
  }

  private void saveFirstLike(Long userId, Long shortformId) {
    try {
      reactionRepository.saveActiveLike(userId, shortformId);
    } catch (DataIntegrityViolationException exception) {
      throw new AlreadyLikedException();
    }
  }

  private void requireUser(Long userId) {
    if (userId == null || userId <= 0) {
      throw new LoginRequiredException();
    }
  }

  private Shortform requirePublished(Long shortformId) {
    Shortform shortform = shortformRepository.findById(shortformId)
        .orElseThrow(() -> new ShortformNotFoundException(shortformId));
    if (shortform.getDeletedAt() != null) {
      throw new ShortformNotFoundException(shortformId);
    }
    if (shortform.getStatus() != ShortformStatus.PUBLISHED) {
      throw new IllegalShortformStateException("공개된 숏폼만 조회수와 좋아요를 받을 수 있습니다.");
    }
    return shortform;
  }
}
