package com.agrovalle.exception;

/** La imagen enviada falta, está vacía o no es JPG, PNG ni WEBP. */
public class ImagenInvalidaException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public ImagenInvalidaException(String mensaje) {
    super(mensaje);
  }
}
