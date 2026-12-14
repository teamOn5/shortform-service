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
import java.util.Optional;
import java.util.UUID;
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
    return reactionRepository.increaseView(shortformId);
  }

  public int like(Long shortformId, UUID userId) {
    requireUser(userId);
    requirePublished(shortformId);
    Optional<Boolean> active = reactionRepository.findLikeActive(userId, shortformId);
    if (active.isEmpty()) {
      saveFirstLike(userId, shortformId);
    } else if (!reactionRepository.reactivateLike(userId, shortformId)) {
      // 이미 active였거나, 동시에 들어온 다른 요청이 먼저 바꿈
      throw new AlreadyLikedException();
    }
    return reactionRepository.addLike(shortformId, 1);
  }

  public int unlike(Long shortformId, UUID userId) {
    requireUser(userId);
    requirePublished(shortformId);
    if (!reactionRepository.cancelLike(userId, shortformId)) {
      throw new NotLikedException();
    }
    return reactionRepository.addLike(shortformId, -1);
  }

  private void saveFirstLike(UUID userId, Long shortformId) {
    try {
      reactionRepository.saveFirstLike(userId, shortformId);
    } catch (DataIntegrityViolationException exception) {
      throw new AlreadyLikedException();
    }
  }

  private void requireUser(UUID userId) {
    if (userId == null) {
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
