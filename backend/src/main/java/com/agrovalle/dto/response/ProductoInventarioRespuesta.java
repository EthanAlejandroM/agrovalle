package com.agrovalle.dto.response;

import java.math.BigDecimal;

/**
 * Producto del inventario del agricultor ({@code GET /api/v1/productos/mios}).
 *
 * <p>Incluye también los productos sin stock: en ese caso
 * {@code cantidadDisponible} es 0 y la interfaz los muestra como agotados.
 * {@code cantidadDisponible} es la suma de los lotes con existencias, en la
 * unidad de medida del producto, igual que en el catálogo (HU-20).
 */
public record ProductoInventarioRespuesta(
    Integer idProducto,
    String nombre,
    String tipoProducto,
    Integer idCategoria,
    String categoria,
    BigDecimal precio,
    String unidadMedida,
    BigDecimal cantidadDisponible,
    String imagen) {

}
