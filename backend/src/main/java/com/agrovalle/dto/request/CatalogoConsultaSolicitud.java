package com.agrovalle.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Parámetros de consulta de {@code GET /api/v1/catalogo} (HU-20).
 *
 * <p>Todos son opcionales. Los que no llegan toman su valor por defecto en el
 * constructor; los que llegan fuera de rango se rechazan con
 * {@code 400 VALIDACION_FALLIDA} (V-20.8, V-20.9, V-20.11) en lugar de
 * corregirse en silencio.
 */
public record CatalogoConsultaSolicitud(

    @Min(value = 0, message = "La página debe ser mayor o igual que 0.")
    Integer pagina,

    @Min(value = 1, message = "El tamaño de página debe estar entre 1 y "
        + CatalogoConsultaSolicitud.TAMANO_MAXIMO + ".")
    @Max(value = CatalogoConsultaSolicitud.TAMANO_MAXIMO,
        message = "El tamaño de página debe estar entre 1 y "
            + CatalogoConsultaSolicitud.TAMANO_MAXIMO + ".")
    Integer tamano,

    @Positive(message = "El identificador de la categoría debe ser mayor que cero.")
    Integer idCategoria,

    @Size(max = CatalogoConsultaSolicitud.LONGITUD_MAXIMA_FILTRO,
        message = "El municipio admite máximo "
            + CatalogoConsultaSolicitud.LONGITUD_MAXIMA_FILTRO + " caracteres.")
    String municipio,

    @Size(max = CatalogoConsultaSolicitud.LONGITUD_MAXIMA_FILTRO,
        message = "El texto de búsqueda admite máximo "
            + CatalogoConsultaSolicitud.LONGITUD_MAXIMA_FILTRO + " caracteres.")
    String texto,

    @Pattern(regexp = "nombre_asc|nombre_desc|precio_asc|precio_desc",
        message = "El orden debe ser nombre_asc, nombre_desc, precio_asc o precio_desc.")
    String orden) {

  public static final int TAMANO_POR_DEFECTO = 20;
  public static final int TAMANO_MAXIMO = 50;
  public static final int LONGITUD_MAXIMA_FILTRO = 100;
  public static final String ORDEN_POR_DEFECTO = "nombre_asc";

  public CatalogoConsultaSolicitud {
    pagina = pagina == null ? 0 : pagina;
    tamano = tamano == null ? TAMANO_POR_DEFECTO : tamano;
    orden = orden == null || orden.isBlank() ? ORDEN_POR_DEFECTO : orden;
  }

  /** Consulta sin filtros: primera página, 20 productos, por nombre. */
  public static CatalogoConsultaSolicitud porDefecto() {
    return new CatalogoConsultaSolicitud(null, null, null, null, null, null);
  }
}
