package com.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.agrovalle.enums.EstadoPedido;
import com.agrovalle.exception.EstadoPedidoInvalidoException;
import com.agrovalle.repository.PedidoAgricultorRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
@ExtendWith(MockitoExtension.class)
@DisplayName("VencimientoPedidosJob - cancelación por plazo de pago vencido (HU-19)")
class VencimientoPedidosJobTest {

  private static final LocalDateTime AHORA = LocalDateTime.of(2026, 11, 28, 12, 0);
  private static final long PLAZO_MINUTOS = 30;

  @Mock
  private PedidoAgricultorRepository pedidoAgricultorRepository;

  @Mock
  private PedidoEstadoService pedidoEstadoService;

  private VencimientoPedidosJob job(int tamanoTanda) {
    return new VencimientoPedidosJob(
        pedidoAgricultorRepository, pedidoEstadoService, PLAZO_MINUTOS, tamanoTanda);
  }

  @Test
  @DisplayName("Cancela cada orden vencida y busca solo las anteriores a ahora - plazo")
  void cancelaLasOrdenesVencidas() {
    when(pedidoAgricultorRepository.buscarOrdenesVencidas(
        eq(EstadoPedido.PENDIENTE), any(), eq(0), any(Pageable.class)))
        .thenReturn(List.of(5, 6));

    int cancelados = job(10).cancelarVencidos(AHORA);

    assertEquals(2, cancelados);
    verify(pedidoEstadoService).liberarReserva(5);
    verify(pedidoEstadoService).liberarReserva(6);

    ArgumentCaptor<LocalDateTime> limite = ArgumentCaptor.forClass(LocalDateTime.class);
    verify(pedidoAgricultorRepository).buscarOrdenesVencidas(
        eq(EstadoPedido.PENDIENTE), limite.capture(), eq(0), any(Pageable.class));
    assertEquals(AHORA.minusMinutes(PLAZO_MINUTOS), limite.getValue());
  }

  @Test
  @DisplayName("Sin órdenes vencidas no toca el stock")
  void sinVencidasNoHaceNada() {
    when(pedidoAgricultorRepository.buscarOrdenesVencidas(
        eq(EstadoPedido.PENDIENTE), any(), eq(0), any(Pageable.class)))
        .thenReturn(List.of());

    assertEquals(0, job(10).cancelarVencidos(AHORA));

    verifyNoInteractions(pedidoEstadoService);
  }

  @Test
  @DisplayName("Una orden que ya no está PENDIENTE (la pagaron a la vez) se omite y sigue con las demás")
  void omiteLaOrdenYaPagada() {
    when(pedidoAgricultorRepository.buscarOrdenesVencidas(
        eq(EstadoPedido.PENDIENTE), any(), eq(0), any(Pageable.class)))
        .thenReturn(List.of(5, 6, 7));
    // Con Mockito estricto hay que declarar también las órdenes que sí se cancelan;
    // si no, llamar a liberarReserva(5) con solo el stub de la 6 lanza PotentialStubbingProblem.
    doNothing().when(pedidoEstadoService).liberarReserva(5);
    doThrow(new EstadoPedidoInvalidoException("La orden no tiene pedidos pendientes."))
        .when(pedidoEstadoService).liberarReserva(6);
    doNothing().when(pedidoEstadoService).liberarReserva(7);

    int cancelados = job(10).cancelarVencidos(AHORA);

    assertEquals(2, cancelados);
    verify(pedidoEstadoService).liberarReserva(5);
    verify(pedidoEstadoService).liberarReserva(7);
  }

  @Test
  @DisplayName("Un fallo inesperado (bloqueo) en una orden no detiene la tanda")
  void unFalloNoDetieneLaTanda() {
    when(pedidoAgricultorRepository.buscarOrdenesVencidas(
        eq(EstadoPedido.PENDIENTE), any(), eq(0), any(Pageable.class)))
        .thenReturn(List.of(5, 6));
    doThrow(new CannotAcquireLockException("timeout"))
        .when(pedidoEstadoService).liberarReserva(5);

    int cancelados = job(10).cancelarVencidos(AHORA);

    assertEquals(1, cancelados);
    verify(pedidoEstadoService).liberarReserva(6);
  }

  @Test
  @DisplayName("Procesa por tandas: pide la siguiente desde el último id y para al agotarse")
  void procesaPorTandas() {
    when(pedidoAgricultorRepository.buscarOrdenesVencidas(
        eq(EstadoPedido.PENDIENTE), any(), eq(0), eq(PageRequest.of(0, 2))))
        .thenReturn(List.of(1, 2));
    when(pedidoAgricultorRepository.buscarOrdenesVencidas(
        eq(EstadoPedido.PENDIENTE), any(), eq(2), eq(PageRequest.of(0, 2))))
        .thenReturn(List.of(3));

    int cancelados = job(2).cancelarVencidos(AHORA);

    assertEquals(3, cancelados);
    InOrder orden = inOrder(pedidoEstadoService);
    orden.verify(pedidoEstadoService).liberarReserva(1);
    orden.verify(pedidoEstadoService).liberarReserva(2);
    orden.verify(pedidoEstadoService).liberarReserva(3);
    verify(pedidoAgricultorRepository, never()).buscarOrdenesVencidas(
        any(), any(), eq(3), any());
  }

  @Test
  @DisplayName("Una orden que falla no se reintenta en la misma ejecución, aunque la tanda esté llena")
  void unaOrdenFallidaNoCreaBucle() {
    when(pedidoAgricultorRepository.buscarOrdenesVencidas(
        eq(EstadoPedido.PENDIENTE), any(), eq(0), any(Pageable.class)))
        .thenReturn(List.of(1, 2));
    when(pedidoAgricultorRepository.buscarOrdenesVencidas(
        eq(EstadoPedido.PENDIENTE), any(), eq(2), any(Pageable.class)))
        .thenReturn(List.of());
    doThrow(new CannotAcquireLockException("timeout"))
        .when(pedidoEstadoService).liberarReserva(1);
    doThrow(new CannotAcquireLockException("timeout"))
        .when(pedidoEstadoService).liberarReserva(2);

    assertEquals(0, job(2).cancelarVencidos(AHORA));
  }

  @Test
  @DisplayName("Rechaza un plazo o una tanda menores o iguales a cero")
  void validaLaConfiguracion() {
    assertThrows(IllegalArgumentException.class,
        () -> new VencimientoPedidosJob(
            pedidoAgricultorRepository, pedidoEstadoService, 0, 10));
    assertThrows(IllegalArgumentException.class,
        () -> new VencimientoPedidosJob(
            pedidoAgricultorRepository, pedidoEstadoService, 30, 0));
  }
}