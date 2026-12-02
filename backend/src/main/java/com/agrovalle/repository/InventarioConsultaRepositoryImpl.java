package com.agrovalle.repository;

import com.agrovalle.enums.OrdenCatalogo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;

/**
 * Consulta del inventario del agricultor ({@code GET /api/v1/productos/mios}).
 *
 * <p>A diferencia del catálogo (HU-20), parte de los productos del agricultor y
 * une sus lotes con existencias con un {@code left join}: así aparecen también
 * los productos sin lotes o con todos sus lotes agotados, con stock 0. Es una
 * sola consulta por página, más el conteo cuando hace falta.
 *
 * <p>Seguridad: el agricultor sale del token (lo resuelve el servicio), los
 * valores del usuario viajan como parámetros, el ORDER BY sale de un
 * {@code switch} sobre {@link OrdenCatalogo} y en la búsqueda por texto se
 * escapan {@code %} y {@code _}, como en el catálogo.
 */
public class InventarioConsultaRepositoryImpl implements InventarioConsultaRepository {

  private static final char ESCAPE = '!';

  private static final String SELECCION = """
      select new com.agrovalle.repository.ProductoInventarioFila(
        p.idProducto, p.nombre, p.tipoProducto, p.unidadMedida, p.precio, p.imagen,
        c.idCategoria, c.nombre,
        sum(l.cantidadDisponible))
      from Producto p
        join p.categoria c
        left join LoteProduccion l on l.producto = p and l.cantidadDisponible > 0
      """;

  private static final String CONTEO = """
      select count(p)
      from Producto p
        join p.categoria c
      """;

  private static final String AGRUPACION = """
      group by p.idProducto, p.nombre, p.tipoProducto, p.unidadMedida, p.precio, p.imagen,
        c.idCategoria, c.nombre
      """;

  private final EntityManager entityManager;

  public InventarioConsultaRepositoryImpl(EntityManager entityManager) {
    this.entityManager = entityManager;
  }

  @Override
  public Page<ProductoInventarioFila> buscarInventario(
      Integer idAgricultor, CriteriosCatalogo criterios, Pageable pageable) {

    Map<String, Object> parametros = new LinkedHashMap<>();
    String filtros = filtros(idAgricultor, criterios, parametros);

    TypedQuery<ProductoInventarioFila> consulta = entityManager.createQuery(
        SELECCION + filtros + AGRUPACION + ordenamiento(criterios.orden()),
        ProductoInventarioFila.class);
    parametros.forEach(consulta::setParameter);
    consulta.setFirstResult((int) pageable.getOffset());
    consulta.setMaxResults(pageable.getPageSize());

    List<ProductoInventarioFila> contenido = consulta.getResultList();

    return PageableExecutionUtils.getPage(contenido, pageable, () -> {
      TypedQuery<Long> conteo = entityManager.createQuery(CONTEO + filtros, Long.class);
      parametros.forEach(conteo::setParameter);
      return conteo.getSingleResult();
    });
  }

  /** El agricultor siempre filtra; categoría y texto son opcionales. */
  private static String filtros(
      Integer idAgricultor, CriteriosCatalogo criterios, Map<String, Object> parametros) {

    StringBuilder filtros = new StringBuilder("where p.agricultor.id = :idAgricultor\n");
    parametros.put("idAgricultor", idAgricultor);

    if (criterios.idCategoria() != null) {
      filtros.append("  and c.idCategoria = :idCategoria\n");
      parametros.put("idCategoria", criterios.idCategoria());
    }
    if (criterios.texto() != null) {
      filtros.append("  and lower(p.nombre) like :texto escape '")
          .append(ESCAPE)
          .append("'\n");
      parametros.put("texto",
          "%" + CatalogoConsultaRepositoryImpl.escaparLike(
              criterios.texto().toLowerCase(Locale.ROOT)) + "%");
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
}
