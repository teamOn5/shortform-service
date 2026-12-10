package com.teamon5.livepick.shortform.application;

import com.teamon5.livepick.shortform.domain.Shortform;
import com.teamon5.livepick.shortform.domain.ShortformComment;
import com.teamon5.livepick.shortform.domain.ShortformCommentRepository;
import com.teamon5.livepick.shortform.domain.ShortformRepository;
import com.teamon5.livepick.shortform.domain.ShortformStatus;
import com.teamon5.livepick.shortform.domain.exception.CommentForbiddenException;
import com.teamon5.livepick.shortform.domain.exception.CommentNotFoundException;
import com.teamon5.livepick.shortform.domain.exception.IllegalShortformStateException;
import com.teamon5.livepick.shortform.domain.exception.InvalidShortformException;
import com.teamon5.livepick.shortform.domain.exception.LoginRequiredException;
import com.teamon5.livepick.shortform.domain.exception.ShortformNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ShortformCommentService {

  static final int DEFAULT_SIZE = 20;
  static final int MAX_SIZE = 50;
  static final int MAX_BODY_LENGTH = 1000;

  private final ShortformRepository shortformRepository;
  private final ShortformCommentRepository commentRepository;

  @Transactional(readOnly = true)
  public CommentPage list(Long shortformId, int page, int size) {
    requirePublished(shortformId);
    int safePage = Math.max(page, 0);
    int safeSize = size <= 0 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
    List<ShortformComment> visible = commentRepository.findVisible(shortformId, safePage, safeSize)
        .stream()
        .filter(ShortformComment::visible)
        .toList();
    boolean hasNext = visible.size() > safeSize;
    List<ShortformComment> pageItems = hasNext ? visible.subList(0, safeSize) : visible;
    return new CommentPage(pageItems, hasNext);
  }

  public ShortformComment write(Long shortformId, Long userId, String body) {
    requireUser(userId);
    requirePublished(shortformId);
    String content = body == null ? "" : body.trim();
    if (content.isEmpty() || content.length() > MAX_BODY_LENGTH) {
      throw new InvalidShortformException("댓글은 1~1000자입니다.");
    }
    ShortformComment saved = commentRepository.save(shortformId, userId, content);
    commentRepository.addCommentCount(shortformId, 1);
    return saved;
  }

  public void delete(Long shortformId, Long commentId, Long userId) {
    requireUser(userId);
    requirePublished(shortformId);
    ShortformComment comment = commentRepository.findById(commentId)
        .filter(found -> found.shortformId().equals(shortformId))
        .filter(ShortformComment::visible)
        .orElseThrow(CommentNotFoundException::new);
    if (!comment.userId().equals(userId)) {
      throw new CommentForbiddenException();
    }
    if (!commentRepository.markDeleted(commentId, shortformId, userId)) {
      throw new CommentNotFoundException();
    }
    commentRepository.addCommentCount(shortformId, -1);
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
      throw new IllegalShortformStateException("공개된 숏폼만 댓글을 볼 수 있습니다.");
    }
    return shortform;
  }

  public record CommentPage(List<ShortformComment> comments, boolean hasNext) {
  }
}
