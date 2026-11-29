package com.agrovalle.repository;

import com.agrovalle.entity.DetalleLote;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DetalleLoteRepository extends JpaRepository<DetalleLote, Integer> {

  /** Todas las asignaciones de lote de una orden, con el lote ya cargado. */
  @Query("""
      select dl from DetalleLote dl
      join fetch dl.lote
      where dl.detalleCompra.orden.id = :idOrden
      """)
  List<DetalleLote> buscarPorOrden(@Param("idOrden") Integer idOrden);

  @Query("""
      select dl from DetalleLote dl
      join fetch dl.lote l
      join fetch dl.detalleCompra dc
      join fetch dc.producto p
      where dc.orden.id in :idsOrden
        and p.agricultor.id = :idAgricultor
      order by dc.id, l.fechaCosecha, l.idLote
      """)
  List<DetalleLote> buscarDeAgricultorEnOrdenes(
      @Param("idAgricultor") Integer idAgricultor,
      @Param("idsOrden") Collection<Integer> idsOrden);
}
