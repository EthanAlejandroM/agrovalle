package com.agrovalle.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Fragmento de {@link ProductoRepository} con la consulta del catálogo (HU-20).
 * Se implementa a mano en {@link CatalogoConsultaRepositoryImpl} porque los
 * filtros son opcionales y el orden sale de una lista cerrada.
 */
public interface CatalogoConsultaRepository {

  /**
   * Productos con stock disponible que cumplen los criterios.
   *
   * @param criterios filtros y orden
   * @param pageable página y tamaño; su {@code Sort} se ignora (el orden lo
   *     fija {@link CriteriosCatalogo#orden()})
   */
  Page<ProductoCatalogoFila> buscarCatalogo(CriteriosCatalogo criterios, Pageable pageable);

  /**
   * Un producto del catálogo, con los mismos datos y la misma regla de stock que
   * el listado: si no existe o ya no tiene stock disponible, no se encuentra.
   *
   * @param idProducto id del producto
   */
  Optional<ProductoCatalogoFila> buscarProductoCatalogo(Integer idProducto);
}
