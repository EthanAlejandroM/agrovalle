package com.agrovalle.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Parámetros de consulta de {@code GET /api/v1/productos/mios} (inventario del
 * agricultor, complemento de HU-13).
 *
 * <p>Todos son opcionales y siguen las mismas reglas que el catálogo (HU-20):
 * los que no llegan toman su valor por defecto y los que llegan fuera de rango
 * se rechazan con {@code 400 VALIDACION_FALLIDA}. No hay filtro de municipio,
 * porque todos los productos son del mismo agricultor.
 */
public record InventarioConsultaSolicitud(

    @Min(value = 0, message = "La página debe ser mayor o igual que 0.")
    Integer pagina,

    @Min(value = 1, message = "El tamaño de página debe estar entre 1 y "
        + InventarioConsultaSolicitud.TAMANO_MAXIMO + ".")
    @Max(value = InventarioConsultaSolicitud.TAMANO_MAXIMO,
        message = "El tamaño de página debe estar entre 1 y "
            + InventarioConsultaSolicitud.TAMANO_MAXIMO + ".")
    Integer tamano,

    @Positive(message = "El identificador de la categoría debe ser mayor que cero.")
    Integer idCategoria,

    @Size(max = InventarioConsultaSolicitud.LONGITUD_MAXIMA_TEXTO,
        message = "El texto de búsqueda admite máximo "
            + InventarioConsultaSolicitud.LONGITUD_MAXIMA_TEXTO + " caracteres.")
    String texto,

    @Pattern(regexp = "nombre_asc|nombre_desc|precio_asc|precio_desc",
        message = "El orden debe ser nombre_asc, nombre_desc, precio_asc o precio_desc.")
    String orden) {

  public static final int TAMANO_POR_DEFECTO = 20;
  public static final int TAMANO_MAXIMO = 50;
  public static final int LONGITUD_MAXIMA_TEXTO = 100;
  public static final String ORDEN_POR_DEFECTO = "nombre_asc";

  public InventarioConsultaSolicitud {
    pagina = pagina == null ? 0 : pagina;
    tamano = tamano == null ? TAMANO_POR_DEFECTO : tamano;
    orden = orden == null || orden.isBlank() ? ORDEN_POR_DEFECTO : orden;
  }

  /** Consulta sin filtros: primera página, 20 productos, por nombre. */
  public static InventarioConsultaSolicitud porDefecto() {
    return new InventarioConsultaSolicitud(null, null, null, null, null);
  }
}
