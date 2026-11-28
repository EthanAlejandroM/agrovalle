package com.agrovalle.controller;

import com.agrovalle.dto.request.RealizarPedidoSolicitud;
import com.agrovalle.dto.response.PedidoRespuesta;
import com.agrovalle.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * HU-19: realizar pedido.
 *
 * Es la ruta que usa el botón "Continuar pedido" del carrito: recibe solo la
 * dirección de entrega (los ítems salen del carrito persistido del comprador
 * autenticado) y devuelve la orden creada para que el frontend continúe al pago
 * (HU-07) con el idOrden y el total.
 *
 * Sin sesión o con token inválido responde 401 (SecurityConfig). El rol
 * COMPRADOR se valida en PedidoService (403 ROL_COMPRADOR_INVALIDO) y los
 * errores de negocio los traduce GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoController {

  private final PedidoService pedidoService;

  public PedidoController(PedidoService pedidoService) {
    this.pedidoService = pedidoService;
  }

  @PostMapping
  public ResponseEntity<PedidoRespuesta> realizar(
      Authentication auth,
      @Valid @RequestBody RealizarPedidoSolicitud solicitud) {

    // auth.getName() es el correo del token JWT validado: nunca viene del cuerpo.
    PedidoRespuesta respuesta = pedidoService.realizar(auth.getName(), solicitud);

    return ResponseEntity.status(HttpStatus.CREATED)
        .cacheControl(CacheControl.noStore())
        .body(respuesta);
  }
}
