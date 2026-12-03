package com.agrovalle.exception;

/**
 * El almacenamiento de imágenes (Supabase Storage) no está configurado o no
 * respondió. Solo afecta la subida de imágenes; el resto de la API sigue
 * funcionando.
 */
public class AlmacenamientoNoDisponibleException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public AlmacenamientoNoDisponibleException(String mensaje) {
    super(mensaje);
  }

  public AlmacenamientoNoDisponibleException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}
