package com.agrovalle.exception;

/** Supabase Storage no está configurado o no respondió. */
public class AlmacenamientoNoDisponibleException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public AlmacenamientoNoDisponibleException(String mensaje) {
    super(mensaje);
  }

  public AlmacenamientoNoDisponibleException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}
