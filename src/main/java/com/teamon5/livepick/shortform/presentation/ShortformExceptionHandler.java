package com.teamon5.livepick.shortform.presentation;

import com.teamon5.livepick.shortform.domain.exception.IllegalShortformStateException;
import com.teamon5.livepick.shortform.domain.exception.InvalidShortformException;
import com.teamon5.livepick.shortform.domain.exception.ShortformNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackageClasses = ShortformController.class)
public class ShortformExceptionHandler {

  @ExceptionHandler(ShortformNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(ShortformNotFoundException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(exception.getMessage()));
  }

  @ExceptionHandler({InvalidShortformException.class, IllegalShortformStateException.class})
  public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException exception) {
    return ResponseEntity.badRequest().body(new ErrorResponse(exception.getMessage()));
  }

  public record ErrorResponse(String message) {
  }
}
