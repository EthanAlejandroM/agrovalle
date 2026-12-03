package com.agrovalle.enums;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("FormatoImagen - detección por la firma del archivo")
class FormatoImagenTest {

  static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00, 0x10};
  static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00};
  static final byte[] WEBP = "RIFF$\u0000\u0000\u0000WEBPVP8 "
      .getBytes(StandardCharsets.ISO_8859_1);

  @Test
  @DisplayName("Reconoce JPG, PNG y WEBP con su extensión y tipo MIME")
  void reconoceLosFormatosAceptados() {
    assertEquals(Optional.of(FormatoImagen.JPG), FormatoImagen.detectar(JPG));
    assertEquals(Optional.of(FormatoImagen.PNG), FormatoImagen.detectar(PNG));
    assertEquals(Optional.of(FormatoImagen.WEBP), FormatoImagen.detectar(WEBP));
    assertEquals("image/webp", FormatoImagen.WEBP.getTipoContenido());
    assertEquals("jpg", FormatoImagen.JPG.getExtension());
  }

  @Test
  @DisplayName("Rechaza otros archivos aunque se llamen .jpg, archivos cortos y null")
  void rechazaOtrosArchivos() {
    assertTrue(FormatoImagen.detectar("<svg></svg>".getBytes(StandardCharsets.UTF_8)).isEmpty());
    assertTrue(FormatoImagen.detectar("GIF89a".getBytes(StandardCharsets.US_ASCII)).isEmpty());
    // RIFF sin "WEBP" (por ejemplo, un audio WAV).
    assertTrue(FormatoImagen.detectar("RIFF$\u0000\u0000\u0000WAVE"
        .getBytes(StandardCharsets.ISO_8859_1)).isEmpty());
    assertTrue(FormatoImagen.detectar(new byte[] {(byte) 0xFF}).isEmpty());
    assertTrue(FormatoImagen.detectar(null).isEmpty());
  }
}
