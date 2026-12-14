package com.teamon5.livepick.shortform.application;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class MediaSignatureTest {

  @Test
  void acceptsKnownFileHeads() {
    assertTrue(MediaSignature.matches("image/jpeg", bytes(0xFF, 0xD8, 0xFF, 0xE0)));
    assertTrue(MediaSignature.matches("image/png", bytes(0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A)));
    assertTrue(MediaSignature.matches("image/webp", ascii("RIFF\0\0\0\0WEBP")));
    assertTrue(MediaSignature.matches("video/mp4", ascii("\0\0\0\u0018ftypmp42")));
    assertTrue(MediaSignature.matches("video/quicktime", ascii("\0\0\0\u0014ftypqt  ")));
    assertTrue(MediaSignature.matches("video/webm", bytes(0x1A, 0x45, 0xDF, 0xA3, 0x01)));
  }

  @Test
  void rejectsContentThatDoesNotMatchTheDeclaredType() {
    assertFalse(MediaSignature.matches("video/mp4", bytes(0xFF, 0xD8, 0xFF, 0xE0, 0, 0, 0, 0)));
    assertFalse(MediaSignature.matches("image/png", ascii("MZ executable")));
    assertFalse(MediaSignature.matches("image/webp", ascii("RIFF\0\0\0\0WAVE")));
    assertFalse(MediaSignature.matches("image/jpeg", new byte[0]));
    assertFalse(MediaSignature.matches("image/jpeg", null));
    assertFalse(MediaSignature.matches("application/pdf", ascii("%PDF-1.7")));
  }

  private static byte[] bytes(int... values) {
    byte[] result = new byte[values.length];
    for (int i = 0; i < values.length; i++) {
      result[i] = (byte) values[i];
    }
    return result;
  }

  private static byte[] ascii(String value) {
    return value.getBytes(StandardCharsets.ISO_8859_1);
  }
}
