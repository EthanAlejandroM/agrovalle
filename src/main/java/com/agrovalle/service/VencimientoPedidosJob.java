package com.agrovalle.service;

import com.agrovalle.enums.EstadoPedido;
import com.agrovalle.exception.EstadoPedidoInvalidoException;
import com.agrovalle.exception.PedidoNoEncontradoException;
import com.agrovalle.repository.PedidoAgricultorRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


@Component
@ConditionalOnProperty(
    name = "agrovalle.pedidos.job-habilitado", havingValue = "true", matchIfMissing = true)
public class VencimientoPedidosJob {

  private static final Logger log = LoggerFactory.getLogger(VencimientoPedidosJob.class);

  private final PedidoAgricultorRepository pedidoAgricultorRepository;
  private final PedidoEstadoService pedidoEstadoService;
  private final long plazoPagoMinutos;
  private final int tamanoTanda;

  public VencimientoPedidosJob(
      PedidoAgricultorRepository pedidoAgricultorRepository,
      PedidoEstadoService pedidoEstadoService,
      @Value("${agrovalle.pedidos.plazo-pago-minutos:30}") long plazoPagoMinutos,
      @Value("${agrovalle.pedidos.tamano-tanda:50}") int tamanoTanda) {

    if (plazoPagoMinutos <= 0) {
      throw new IllegalArgumentException(
          "agrovalle.pedidos.plazo-pago-minutos debe ser mayor que cero.");
    }
    if (tamanoTanda <= 0) {
      throw new IllegalArgumentException(
          "agrovalle.pedidos.tamano-tanda debe ser mayor que cero.");
    }
    this.pedidoAgricultorRepository = pedidoAgricultorRepository;
    this.pedidoEstadoService = pedidoEstadoService;
    this.plazoPagoMinutos = plazoPagoMinutos;
    this.tamanoTanda = tamanoTanda;
  }

  @Scheduled(fixedDelayString = "${agrovalle.pedidos.intervalo-vencimiento-ms:60000}")
  public void ejecutar() {
    int cancelados = cancelarVencidos(LocalDateTime.now());
    if (cancelados > 0) {
      log.info("Vencimiento de pago: {} orden(es) cancelada(s) y stock devuelto.", cancelados);
    }
  }

  /**
   * @param ahora instante de referencia (se recibe para poder probarlo)
   * @return cantidad de órdenes canceladas en esta ejecución
   */
  int cancelarVencidos(LocalDateTime ahora) {
    LocalDateTime limite = ahora.minusMinutes(plazoPagoMinutos);
    int cancelados = 0;
    int desdeId = 0;

    while (true) {
      List<Integer> ordenes = pedidoAgricultorRepository.buscarOrdenesVencidas(
          EstadoPedido.PENDIENTE, limite, desdeId, PageRequest.of(0, tamanoTanda));

      for (Integer idOrden : ordenes) {
        if (cancelar(idOrden)) {
          cancelados++;
        }
      }

      if (ordenes.size() < tamanoTanda) {
        break;
      }
      desdeId = ordenes.get(ordenes.size() - 1);
    }
    return cancelados;
  }

  private boolean cancelar(Integer idOrden) {
    try {
      pedidoEstadoService.liberarReserva(idOrden);
      return true;
    } catch (EstadoPedidoInvalidoException | PedidoNoEncontradoException e) {
      // Ya la pagaron o la canceló otro proceso entre la consulta y ahora.
      log.debug("Orden {} omitida en el vencimiento: {}", idOrden, e.getMessage());
      return false;
    } catch (RuntimeException e) {
      // Bloqueo, timeout u otro fallo: se deja para la próxima ejecución.
      log.warn("No se pudo cancelar por vencimiento la orden {}: {}", idOrden, e.toString());
      return false;
    }
  }
}
