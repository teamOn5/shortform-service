package com.teamon5.livepick.shortform.application;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;

/**
 * 파일 앞부분(매직 바이트)이 Content-Type과 맞는지 본다. 파일 전체를 해석하지는 않으므로
 * "그 형식의 파일처럼 시작하는지"까지만 확인한다.
 */
final class MediaSignature {

  static final int HEAD_BYTES = 12;

  private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
  private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
  private static final byte[] WEBM = {0x1A, 0x45, (byte) 0xDF, (byte) 0xA3};
  // MP4·MOV는 4번째 바이트부터 상자 이름이 온다. 보통 ftyp, 오래된 QuickTime은 moov·mdat 등으로 시작한다.
  private static final Set<String> ISO_BOXES = Set.of("ftyp", "moov", "mdat", "wide", "free", "skip");

  private MediaSignature() {
  }

  static boolean matches(String contentType, byte[] head) {
    if (head == null) {
      return false;
    }
    return switch (contentType) {
      case "image/jpeg" -> startsWith(head, 0, JPEG);
      case "image/png" -> startsWith(head, 0, PNG);
      case "image/webp" -> ascii(head, 0, 4).equals("RIFF") && ascii(head, 8, 4).equals("WEBP");
      case "video/mp4", "video/quicktime" -> ISO_BOXES.contains(ascii(head, 4, 4));
      case "video/webm" -> startsWith(head, 0, WEBM);
      default -> false;
    };
  }

  private static boolean startsWith(byte[] head, int offset, byte[] expected) {
    return head.length >= offset + expected.length
        && Arrays.equals(head, offset, offset + expected.length, expected, 0, expected.length);
  }

  private static String ascii(byte[] head, int offset, int length) {
    if (head.length < offset + length) {
      return "";
    }
    return new String(head, offset, length, StandardCharsets.US_ASCII);
  }
}
