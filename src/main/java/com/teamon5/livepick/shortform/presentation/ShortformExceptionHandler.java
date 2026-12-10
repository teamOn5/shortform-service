package com.teamon5.livepick.shortform.presentation;

import com.teamon5.livepick.shortform.domain.exception.AlreadyLikedException;
import com.teamon5.livepick.shortform.domain.exception.CommentForbiddenException;
import com.teamon5.livepick.shortform.domain.exception.CommentNotFoundException;
import com.teamon5.livepick.shortform.domain.exception.IllegalShortformStateException;
import com.teamon5.livepick.shortform.domain.exception.InvalidShortformException;
import com.teamon5.livepick.shortform.domain.exception.LoginRequiredException;
import com.teamon5.livepick.shortform.domain.exception.NotLikedException;
import com.teamon5.livepick.shortform.domain.exception.ShortformNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackageClasses = ShortformController.class)
public class ShortformExceptionHandler {

  @ExceptionHandler({ShortformNotFoundException.class, CommentNotFoundException.class})
  public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(exception.getMessage()));
  }

  @ExceptionHandler(CommentForbiddenException.class)
  public ResponseEntity<ErrorResponse> handleForbidden(CommentForbiddenException exception) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(exception.getMessage()));
  }

  @ExceptionHandler({InvalidShortformException.class, IllegalShortformStateException.class})
  public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException exception) {
    return ResponseEntity.badRequest().body(new ErrorResponse(exception.getMessage()));
  }

  @ExceptionHandler(LoginRequiredException.class)
  public ResponseEntity<ErrorResponse> handleUnauthorized(LoginRequiredException exception) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(exception.getMessage()));
  }

  @ExceptionHandler({AlreadyLikedException.class, NotLikedException.class})
  public ResponseEntity<ErrorResponse> handleConflict(RuntimeException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(exception.getMessage()));
  }

  public record ErrorResponse(String message) {
  }
}
