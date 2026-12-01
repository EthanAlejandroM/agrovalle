package com.agrovalle.repository;

import com.agrovalle.entity.PedidoAgricultor;
import com.agrovalle.enums.EstadoPedido;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoAgricultorRepository extends JpaRepository<PedidoAgricultor, Integer> {

  /**
   * Cambia de estado todos los pedidos de la orden que estén en el estado
   * esperado. Si pago y vencimiento coinciden, solo uno encuentra los pedidos
   * en PENDIENTE; el otro recibe 0 filas afectadas.
   *
   * @return número de pedidos actualizados
   */
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("""
      update PedidoAgricultor p
      set p.estadoPedido = :nuevo
      where p.orden.id = :idOrden and p.estadoPedido = :esperado
      """)
  int cambiarEstado(
      @Param("idOrden") Integer idOrden,
      @Param("esperado") EstadoPedido esperado,
      @Param("nuevo") EstadoPedido nuevo);

  @Query("""
      select distinct p.orden.id
      from PedidoAgricultor p
      where p.estadoPedido = :estado
        and p.fechaCreacion < :limite
        and p.orden.id > :desdeId
      order by p.orden.id
      """)
  List<Integer> buscarOrdenesVencidas(
      @Param("estado") EstadoPedido estado,
      @Param("limite") LocalDateTime limite,
      @Param("desdeId") Integer desdeId,
      Pageable pageable);

  Page<PedidoAgricultor> findByAgricultorId(Integer idAgricultor, Pageable pageable);
}
