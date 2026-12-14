package com.teamon5.livepick.shortform.presentation;

import com.msa.common.auth.AuthUser;
import com.msa.common.auth.CurrentUser;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.shortform.application.ShortformMediaService;
import com.teamon5.livepick.shortform.presentation.dto.MediaResponse;
import com.teamon5.livepick.shortform.presentation.dto.MediaUploadUrlRequest;
import com.teamon5.livepick.shortform.presentation.dto.MediaUploadUrlResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "숏폼 미디어", description = "영상·썸네일 업로드와 조회. "
    + "1) upload-url로 presigned URL을 받고 2) 그 주소로 파일을 PUT 한 뒤 3) complete를 호출한다. "
    + "조회는 GET /api/shortforms/media/{mediaId}가 S3로 리다이렉트한다. 메타데이터는 shortform_media_files에 저장한다.")
@RestController
@RequestMapping("/api/shortforms/media")
@RequiredArgsConstructor
public class ShortformMediaController {

  private final ShortformMediaService mediaService;

  @Operation(summary = "업로드 URL 발급", description = "mediaId와 S3 PUT용 presigned URL을 준다. "
      + "PUT 할 때 headers의 Content-Type을 그대로 넣어야 한다. "
      + "이미지(jpeg, png, webp) 10MB, 영상(mp4, mov, webm) 300MB까지. "
      + "X-Account-Id가 없거나 UUID가 아니면 401.")
  @PostMapping("/upload-url")
  public ResponseEntity<ApiResponse<MediaUploadUrlResponse>> issueUploadUrl(
      @Parameter(hidden = true) @CurrentUser(required = false) AuthUser user,
      @Valid @RequestBody MediaUploadUrlRequest request) {
    return ApiResponses.created(MediaUploadUrlResponse.from(mediaService.issueUploadUrl(
        CurrentUsers.accountId(user), request.fileName(), request.contentType(), request.fileSize())));
  }

  @Operation(summary = "업로드 완료", description = "S3에 파일이 있고 형식·크기가 발급 때와 같으면 completed로 바꾼다. "
      + "파일이 없거나 다르면 400, 남이 발급받은 업로드면 403. 이미 완료된 업로드는 그대로 200이다.")
  @PostMapping("/{mediaId}/complete")
  public ResponseEntity<ApiResponse<MediaResponse>> complete(
      @Parameter(description = "shortform_media_files.id") @PathVariable Long mediaId,
      @Parameter(hidden = true) @CurrentUser(required = false) AuthUser user) {
    return ApiResponses.ok(MediaResponse.from(mediaService.complete(CurrentUsers.accountId(user), mediaId)));
  }

  @Operation(summary = "미디어 조회", description = "completed 파일만 잠깐 유효한 S3 주소로 302 리다이렉트한다. "
      + "img, video 태그의 src에 이 주소를 그대로 쓴다. 없거나 업로드가 끝나지 않았으면 404. "
      + "공개된 숏폼에 연결된 파일은 누구나, 그 밖의 파일은 올린 사람과 MANAGER만 받는다(아니면 404).")
  @GetMapping("/{mediaId}")
  public ResponseEntity<Void> download(
      @Parameter(description = "shortform_media_files.id") @PathVariable Long mediaId,
      @Parameter(hidden = true) @CurrentUser(required = false) AuthUser user) {
    return ResponseEntity.status(HttpStatus.FOUND)
        .location(URI.create(mediaService.downloadUrl(CurrentUsers.actor(user), mediaId)))
        .cacheControl(CacheControl.noStore())
        .build();
  }
}
