package com.teamon5.livepick.shortform.application;

import com.teamon5.livepick.shortform.application.command.CreateShortformCommand;
import com.teamon5.livepick.shortform.application.command.UpdateShortformCommand;
import com.teamon5.livepick.shortform.domain.Shortform;
import com.teamon5.livepick.shortform.domain.ShortformReactionRepository;
import com.teamon5.livepick.shortform.domain.ShortformRepository;
import com.teamon5.livepick.shortform.domain.exception.ShortformErrorCode;
import com.teamon5.livepick.shortform.domain.exception.ShortformForbiddenException;
import com.teamon5.livepick.shortform.domain.exception.ShortformNotFoundException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ShortformService {

  private final ShortformRepository shortformRepository;
  private final ShortformReactionRepository reactionRepository;

  public Shortform create(ShortformActor actor, CreateShortformCommand command) {
    Shortform shortform = Shortform.create(
        actor.requireSeller(),
        command.title(),
        command.description(),
        command.durationSeconds());
    Shortform saved = shortformRepository.save(shortform);
    reactionRepository.ensureStats(saved.getId());
    return saved;
  }

  /** 볼 수 없는 숏폼은 있다는 것도 알리지 않도록 404로 답한다. */
  @Transactional(readOnly = true)
  public Shortform get(ShortformActor actor, Long shortformId) {
    Shortform shortform = find(shortformId);
    if (!actor.canView(shortform)) {
      throw new ShortformNotFoundException(shortformId);
    }
    return shortform;
  }

  public Shortform update(ShortformActor actor, Long shortformId, UpdateShortformCommand command) {
    Shortform shortform = findOwned(actor, shortformId);
    shortform.changeInfo(command.title(), command.description());
    return shortformRepository.save(shortform);
  }

  public Shortform publish(ShortformActor actor, Long shortformId) {
    Shortform shortform = findOwned(actor, shortformId);
    shortform.publish();
    return shortformRepository.save(shortform);
  }

  public Shortform hide(ShortformActor actor, Long shortformId) {
    Shortform shortform = findOwned(actor, shortformId);
    shortform.hide();
    return shortformRepository.save(shortform);
  }

  private Shortform findOwned(ShortformActor actor, Long shortformId) {
    UUID userId = actor.requireSeller();
    Shortform shortform = find(shortformId);
    if (!actor.isManager() && !shortform.isOwnedBy(userId)) {
      throw new ShortformForbiddenException(ShortformErrorCode.SHORTFORM_FORBIDDEN);
    }
    return shortform;
  }

  private Shortform find(Long shortformId) {
    return shortformRepository.findById(shortformId)
        .filter(shortform -> shortform.getDeletedAt() == null)
        .orElseThrow(() -> new ShortformNotFoundException(shortformId));
  }
}
