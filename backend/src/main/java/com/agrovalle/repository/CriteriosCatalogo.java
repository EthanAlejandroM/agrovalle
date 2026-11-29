package com.agrovalle.repository;

import com.agrovalle.enums.OrdenCatalogo;

/**
 * Filtros ya normalizados del catálogo. Un filtro {@code null} no se aplica.
 *
 * @param idCategoria categoría exacta
 * @param municipio municipio del agricultor ({@code usuario.ubicacion_valle}),
 *     sin distinguir mayúsculas
 * @param texto texto que debe contener el nombre del producto, sin distinguir
 *     mayúsculas; se busca de forma literal ({@code %} y {@code _} no son comodines)
 * @param orden orden de la página; nunca {@code null}
 */
public record CriteriosCatalogo(
    Integer idCategoria,
    String municipio,
    String texto,
    OrdenCatalogo orden) {

  public static CriteriosCatalogo sinFiltros() {
    return new CriteriosCatalogo(null, null, null, OrdenCatalogo.NOMBRE_ASC);
  }
}
