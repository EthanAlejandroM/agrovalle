package com.agrovalle.dto.response;

import java.math.BigDecimal;

/**
 * Producto del catálogo (HU-20, T-20.3).
 *
 * <p>Solo lleva datos públicos de la oferta: del agricultor se expone el nombre
 * y el municipio, nunca correo, documento, teléfono ni contraseña (V-20.6).
 * {@code cantidadDisponible} es la suma de los lotes con existencias, en la
 * unidad de medida del producto (V-20.4). {@code puedeComprar} le indica a la
 * interfaz si debe mostrar el botón de agregar al carrito: es {@code true}
 * solo para el comprador; el agricultor ve el catálogo pero no compra.
 */
public record ProductoCatalogoRespuesta(
    Integer idProducto,
    String nombre,
    String tipoProducto,
    Integer idCategoria,
    String categoria,
    BigDecimal precio,
    String unidadMedida,
    String municipio,
    BigDecimal cantidadDisponible,
    String nombreAgricultor,
    String imagen,
    boolean puedeComprar) {

}
