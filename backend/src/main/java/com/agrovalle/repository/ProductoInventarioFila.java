package com.agrovalle.repository;

import com.agrovalle.enums.UnidadMedida;
import java.math.BigDecimal;

/**
 * Fila de la consulta del inventario del agricultor: producto, categoría y
 * stock en una sola fila, construida por la consulta JPQL
 * ({@code select new ...}), sin entidades ni relaciones perezosas (sin N+1).
 *
 * <p>Un producto sin lotes con existencias suma {@code null}; aquí se convierte
 * en 0 para que el inventario lo muestre como agotado.
 */
public record ProductoInventarioFila(
    Integer idProducto,
    String nombre,
    String tipoProducto,
    UnidadMedida unidadMedida,
    BigDecimal precio,
    String imagen,
    Integer idCategoria,
    String categoria,
    BigDecimal cantidadDisponible) {

  public ProductoInventarioFila {
    cantidadDisponible = cantidadDisponible == null ? BigDecimal.ZERO : cantidadDisponible;
  }
}
