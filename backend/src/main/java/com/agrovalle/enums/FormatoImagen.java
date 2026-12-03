package com.agrovalle.enums;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;

/**
 * Formatos de imagen aceptados para los productos (T-02.15).
 *
 * <p>El formato se detecta por los primeros bytes del archivo («firma»), no por
 * el nombre ni por el {@code Content-Type} que envía el navegador, que el
 * cliente puede cambiar a su gusto.
 */
public enum FormatoImagen {

  JPG("jpg", "image/jpeg"),
  PNG("png", "image/png"),
  WEBP("webp", "image/webp");

  private static final byte[] FIRMA_JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
  private static final byte[] FIRMA_PNG = {
      (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
  private static final byte[] FIRMA_RIFF = "RIFF".getBytes(StandardCharsets.US_ASCII);
  private static final byte[] FIRMA_WEBP = "WEBP".getBytes(StandardCharsets.US_ASCII);

  private final String extension;
  private final String tipoContenido;

  FormatoImagen(String extension, String tipoContenido) {
    this.extension = extension;
    this.tipoContenido = tipoContenido;
  }

  public String getExtension() {
    return extension;
  }

  public String getTipoContenido() {
    return tipoContenido;
  }

  /**
   * Detecta el formato por la firma del archivo.
   *
   * @return el formato, o vacío si no es JPG, PNG ni WEBP
   */
  public static Optional<FormatoImagen> detectar(byte[] contenido) {
    if (contenido == null) {
      return Optional.empty();
    }
    if (empiezaCon(contenido, 0, FIRMA_JPG)) {
      return Optional.of(JPG);
    }
    if (empiezaCon(contenido, 0, FIRMA_PNG)) {
      return Optional.of(PNG);
    }
    // WEBP: "RIFF" + 4 bytes de tamaño + "WEBP".
    if (empiezaCon(contenido, 0, FIRMA_RIFF) && empiezaCon(contenido, 8, FIRMA_WEBP)) {
      return Optional.of(WEBP);
    }
    return Optional.empty();
  }

  private static boolean empiezaCon(byte[] contenido, int desde, byte[] firma) {
    return contenido.length >= desde + firma.length
        && Arrays.equals(contenido, desde, desde + firma.length, firma, 0, firma.length);
  }
}
