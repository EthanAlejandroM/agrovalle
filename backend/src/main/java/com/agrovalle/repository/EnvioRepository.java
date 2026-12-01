package com.agrovalle.repository;

import com.agrovalle.entity.Envio;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EnvioRepository extends JpaRepository<Envio, Integer> {
  @Query("select e from Envio e where e.pedido.id in :idsPedido")
  List<Envio> buscarPorPedidos(@Param("idsPedido") Collection<Integer> idsPedido);
}

