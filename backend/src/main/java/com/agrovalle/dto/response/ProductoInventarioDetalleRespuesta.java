package com.agrovalle.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Un producto del inventario con todos sus lotes (T-13.24, complemento de
 * HU-13): {@code GET /api/v1/productos/mios/{idProducto}}. Lo usa la pantalla
 * «Editar producto publicado».
 *
 * <p>{@code cantidadDisponible} es la suma de los lotes; un producto sin stock
 * trae 0, igual que el inventario.
 */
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

  /**
   * Un lote del producto. {@code estado} es el último registro de trazabilidad
   * ({@code DISPONIBLE} o {@code AGOTADO}) y decide qué campos se pueden editar
   * con {@code PATCH /api/v1/productos/{idProducto}/lotes/{idLote}}.
   */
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
