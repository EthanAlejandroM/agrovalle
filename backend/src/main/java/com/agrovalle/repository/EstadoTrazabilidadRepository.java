package com.agrovalle.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.agrovalle.entity.EstadoTrazabilidad;
import com.agrovalle.entity.LoteProduccion;

public interface EstadoTrazabilidadRepository extends JpaRepository<EstadoTrazabilidad, Integer> {

  /** Último registro de trazabilidad del lote = su estado actual. */
  Optional<EstadoTrazabilidad> findFirstByLoteOrderByFechaHoraDescIdEstadoTrazabilidadDesc(
      LoteProduccion lote);

  /** Historial de varios lotes en una consulta, del más reciente al más antiguo. */
  @Query("""
      select e from EstadoTrazabilidad e
      where e.lote.idLote in :idsLotes
      order by e.fechaHora desc, e.idEstadoTrazabilidad desc
      """)
  List<EstadoTrazabilidad> historialDeLotes(@Param("idsLotes") Collection<Integer> idsLotes);

}
