package com.teamon5.livepick.shortform.application;

import com.teamon5.livepick.shortform.application.command.CreateShortformCommand;
import com.teamon5.livepick.shortform.application.command.UpdateShortformCommand;
import com.teamon5.livepick.shortform.domain.Shortform;
import com.teamon5.livepick.shortform.domain.ShortformReactionRepository;
import com.teamon5.livepick.shortform.domain.ShortformRepository;
import com.teamon5.livepick.shortform.domain.exception.ShortformNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ShortformService {

  private final ShortformRepository shortformRepository;
  private final ShortformReactionRepository reactionRepository;

  public Shortform create(CreateShortformCommand command) {
    Shortform shortform = Shortform.create(
        command.sellerId(),
        command.title(),
        command.description(),
        command.durationSeconds());
    Shortform saved = shortformRepository.save(shortform);
    reactionRepository.ensureStats(saved.getId());
    return saved;
  }

  @Transactional(readOnly = true)
  public Shortform get(Long shortformId) {
    return find(shortformId);
  }

  public Shortform update(Long shortformId, UpdateShortformCommand command) {
    Shortform shortform = find(shortformId);
    shortform.changeInfo(command.title(), command.description());
    return shortformRepository.save(shortform);
  }

  public Shortform publish(Long shortformId) {
    Shortform shortform = find(shortformId);
    shortform.publish();
    return shortformRepository.save(shortform);
  }

  public Shortform hide(Long shortformId) {
    Shortform shortform = find(shortformId);
    shortform.hide();
    return shortformRepository.save(shortform);
  }

  private Shortform find(Long shortformId) {
    return shortformRepository.findById(shortformId)
        .filter(shortform -> shortform.getDeletedAt() == null)
        .orElseThrow(() -> new ShortformNotFoundException(shortformId));
  }
}
