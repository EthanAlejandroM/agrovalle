package com.agrovalle.repository;

import com.agrovalle.enums.OrdenCatalogo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;

/**
 * Consulta del catálogo (HU-20, T-20.2).
 *
 * <p>Una sola consulta por página: parte de los lotes con existencias, une el
 * producto, la categoría y el agricultor, y agrupa por producto sumando
 * {@code cantidad_disponible}. Es la misma definición de stock que la consulta
 * compartida de HU-18 ({@code LoteProduccionRepository.stockPorProductos}), pero
 * resuelta en la misma sentencia para que la página y su stock salgan de la
 * misma lectura. Como solo entran lotes con {@code cantidad_disponible > 0} y
 * la unión es interna, todo producto del resultado suma más que 0 (equivale al
 * {@code HAVING SUM > 0} del planning); ese filtro, además, es el del índice
 * parcial {@code idx_lote_producto_disponible} (T-20.1).
 *
 * <p>La consulta de conteo solo se ejecuta cuando hace falta (por ejemplo, no
 * se ejecuta si la primera página no se llena).
 *
 * <p>Seguridad: los valores del usuario viajan siempre como parámetros y el
 * ORDER BY sale de un {@code switch} sobre {@link OrdenCatalogo}, nunca de texto
 * recibido. En la búsqueda por texto se escapan {@code %} y {@code _}
 * (V-20.11).
 */
public class CatalogoConsultaRepositoryImpl implements CatalogoConsultaRepository {

  /** Carácter de escape del LIKE; se escapa a sí mismo si llega en el texto. */
  private static final char ESCAPE = '!';

  private static final String SELECCION = """
      select new com.agrovalle.repository.ProductoCatalogoFila(
        p.idProducto, p.nombre, p.tipoProducto, p.unidadMedida, p.precio, p.imagen,
        c.idCategoria, c.nombre, a.nombre, a.ubicacionValle,
        sum(l.cantidadDisponible))
      """;

  private static final String ORIGEN = """
      from LoteProduccion l
        join l.producto p
        join p.categoria c
        join p.agricultor a
      where l.cantidadDisponible > 0
      """;

  private static final String AGRUPACION = """
      group by p.idProducto, p.nombre, p.tipoProducto, p.unidadMedida, p.precio, p.imagen,
        c.idCategoria, c.nombre, a.id, a.nombre, a.ubicacionValle
      """;

  private final EntityManager entityManager;

  public CatalogoConsultaRepositoryImpl(EntityManager entityManager) {
    this.entityManager = entityManager;
  }

  @Override
  public Page<ProductoCatalogoFila> buscarCatalogo(
      CriteriosCatalogo criterios, Pageable pageable) {

    Map<String, Object> parametros = new LinkedHashMap<>();
    String filtros = filtros(criterios, parametros);

    TypedQuery<ProductoCatalogoFila> consulta = entityManager.createQuery(
        SELECCION + ORIGEN + filtros + AGRUPACION + ordenamiento(criterios.orden()),
        ProductoCatalogoFila.class);
    parametros.forEach(consulta::setParameter);
    consulta.setFirstResult((int) pageable.getOffset());
    consulta.setMaxResults(pageable.getPageSize());

    List<ProductoCatalogoFila> contenido = consulta.getResultList();

    return PageableExecutionUtils.getPage(
        contenido, pageable, () -> contar(filtros, parametros));
  }

  /**
   * Detalle de un producto: la misma selección, origen y agrupación del listado,
   * filtrada por id, así que un producto sin stock tampoco aparece aquí.
   */
  @Override
  public Optional<ProductoCatalogoFila> buscarProductoCatalogo(Integer idProducto) {
    return entityManager.createQuery(
            SELECCION + ORIGEN + "  and p.idProducto = :idProducto\n" + AGRUPACION,
            ProductoCatalogoFila.class)
        .setParameter("idProducto", idProducto)
        .getResultStream()
        .findFirst();
  }

  private long contar(String filtros, Map<String, Object> parametros) {
    TypedQuery<Long> conteo = entityManager.createQuery(
        "select count(distinct p.idProducto) " + ORIGEN + filtros, Long.class);
    parametros.forEach(conteo::setParameter);
    return conteo.getSingleResult();
  }

  /** Arma las condiciones opcionales y deja sus valores en {@code parametros}. */
  private static String filtros(CriteriosCatalogo criterios, Map<String, Object> parametros) {
    StringBuilder filtros = new StringBuilder();

    if (criterios.idCategoria() != null) {
      filtros.append("  and c.idCategoria = :idCategoria\n");
      parametros.put("idCategoria", criterios.idCategoria());
    }
    if (criterios.municipio() != null) {
      filtros.append("  and lower(a.ubicacionValle) = :municipio\n");
      parametros.put("municipio", criterios.municipio().toLowerCase(Locale.ROOT));
    }
    if (criterios.texto() != null) {
      filtros.append("  and lower(p.nombre) like :texto escape '")
          .append(ESCAPE)
          .append("'\n");
      parametros.put("texto", "%" + escaparLike(criterios.texto().toLowerCase(Locale.ROOT)) + "%");
    }
    return filtros.toString();
  }

  /** El id del producto desempata para que la paginación sea estable. */
  private static String ordenamiento(OrdenCatalogo orden) {
    return switch (orden) {
        case NOMBRE_ASC -> "order by p.nombre asc, p.idProducto asc";
        case NOMBRE_DESC -> "order by p.nombre desc, p.idProducto asc";
        case PRECIO_ASC -> "order by p.precio asc, p.idProducto asc";
        case PRECIO_DESC -> "order by p.precio desc, p.idProducto asc";
    };
  }

  /** Hace que {@code %}, {@code _} y el propio escape se busquen como texto literal. */
  static String escaparLike(String texto) {
    StringBuilder escapado = new StringBuilder(texto.length());
    for (char caracter : texto.toCharArray()) {
      if (caracter == ESCAPE || caracter == '%' || caracter == '_') {
        escapado.append(ESCAPE);
      }
      escapado.append(caracter);
    }
    return escapado.toString();
  }
}
