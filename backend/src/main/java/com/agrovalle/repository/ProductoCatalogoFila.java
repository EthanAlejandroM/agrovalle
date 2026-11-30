package com.agrovalle.repository;

import com.agrovalle.enums.UnidadMedida;
import java.math.BigDecimal;

/**
 * Fila de la consulta del catálogo (HU-20, T-20.2): producto, categoría,
 * agricultor y stock en una sola fila, construida directamente por la consulta
 * JPQL ({@code select new ...}). Al ser una proyección no hay entidades ni
 * relaciones perezosas que disparen consultas adicionales (sin N+1).
 */
public record ProductoCatalogoFila(
    Integer idProducto,
    String nombre,
    String tipoProducto,
    UnidadMedida unidadMedida,
    BigDecimal precio,
    String imagen,
    Integer idCategoria,
    String categoria,
    String nombreAgricultor,
    String municipio,
    BigDecimal cantidadDisponible) {

}
