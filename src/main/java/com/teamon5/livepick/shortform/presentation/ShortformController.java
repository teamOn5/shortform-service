package com.teamon5.livepick.shortform.presentation;

import com.teamon5.livepick.shortform.application.ShortformService;
import com.teamon5.livepick.shortform.presentation.dto.CreateShortformRequest;
import com.teamon5.livepick.shortform.presentation.dto.ShortformResponse;
import com.teamon5.livepick.shortform.presentation.dto.UpdateShortformRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shortforms")
@RequiredArgsConstructor
public class ShortformController {

  private final ShortformService shortformService;

  @PostMapping
  public ResponseEntity<ShortformResponse> create(@Valid @RequestBody CreateShortformRequest request) {
    ShortformResponse response = ShortformResponse.from(shortformService.create(request.toCommand()));
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping("/{shortformId}")
  public ShortformResponse get(@PathVariable Long shortformId) {
    return ShortformResponse.from(shortformService.get(shortformId));
  }

  @PatchMapping("/{shortformId}")
  public ShortformResponse update(
      @PathVariable Long shortformId,
      @Valid @RequestBody UpdateShortformRequest request) {
    return ShortformResponse.from(shortformService.update(shortformId, request.toCommand()));
  }

  @PostMapping("/{shortformId}/publish")
  public ShortformResponse publish(@PathVariable Long shortformId) {
    return ShortformResponse.from(shortformService.publish(shortformId));
  }

  @PostMapping("/{shortformId}/hide")
  public ShortformResponse hide(@PathVariable Long shortformId) {
    return ShortformResponse.from(shortformService.hide(shortformId));
  }
}
