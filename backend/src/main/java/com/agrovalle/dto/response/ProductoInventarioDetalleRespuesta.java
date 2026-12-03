package com.agrovalle.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Producto del agricultor con todos sus lotes. */
public record ProductoInventarioDetalleRespuesta(
    Integer idProducto,
    String nombre,
    String tipoProducto,
    Integer idCategoria,
    String categoria,
    BigDecimal precio,
    String unidadMedida,
    BigDecimal cantidadDisponible,
    String imagen,
    List<Lote> lotes) {

  /** {@code estado} es el último registro de trazabilidad y decide qué campos se pueden editar. */
  public record Lote(
      Integer idLote,
      String codigoLote,
      LocalDate fechaCosecha,
      BigDecimal cantidadProducida,
      BigDecimal cantidadDisponible,
      String ubicacionLote,
      String estado) {
  }
}
