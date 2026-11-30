package com.agrovalle.enums;

import java.util.Locale;

/**
 * Órdenes permitidos en el catálogo (HU-20, V-20.9). El cliente no puede
 * ordenar por cualquier columna: solo por estos valores, que el repositorio
 * traduce a un ORDER BY fijo.
 */
public enum OrdenCatalogo {
  NOMBRE_ASC,
  NOMBRE_DESC,
  PRECIO_ASC,
  PRECIO_DESC;

  /** Convierte el parámetro de la URL ({@code precio_desc}) en el enum. */
  public static OrdenCatalogo desde(String valor) {
    return valueOf(valor.toUpperCase(Locale.ROOT));
  }
}
