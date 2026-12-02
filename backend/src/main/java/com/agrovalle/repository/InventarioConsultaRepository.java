package com.agrovalle.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Fragmento de {@link ProductoRepository} con la consulta del inventario del
 * agricultor. Se implementa a mano en {@link InventarioConsultaRepositoryImpl}
 * porque los filtros son opcionales y el orden sale de una lista cerrada.
 */
public interface InventarioConsultaRepository {

  /**
   * Todos los productos de un agricultor, con o sin stock, que cumplen los
   * criterios.
   *
   * @param idAgricultor id del agricultor dueño de los productos
   * @param criterios filtros y orden; el municipio se ignora (todos los
   *     productos son del mismo agricultor)
   * @param pageable página y tamaño; su {@code Sort} se ignora
   */
  Page<ProductoInventarioFila> buscarInventario(
      Integer idAgricultor, CriteriosCatalogo criterios, Pageable pageable);
}
