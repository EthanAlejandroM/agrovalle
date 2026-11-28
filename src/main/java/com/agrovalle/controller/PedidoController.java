package com.agrovalle.controller;

import com.agrovalle.dto.request.RealizarPedidoSolicitud;
import com.agrovalle.dto.response.PaginaRespuesta;
import com.agrovalle.dto.response.PedidoRecibidoRespuesta;
import com.agrovalle.dto.response.PedidoRespuesta;
import com.agrovalle.service.PedidoConsultaService;
import com.agrovalle.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoController {

  private static final int TAMANO_MAXIMO = 100;

  private final PedidoService pedidoService;
  private final PedidoConsultaService pedidoConsultaService;

  public PedidoController(
      PedidoService pedidoService, PedidoConsultaService pedidoConsultaService) {
    this.pedidoService = pedidoService;
    this.pedidoConsultaService = pedidoConsultaService;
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


  @GetMapping("/recibidos")
  public ResponseEntity<PaginaRespuesta<PedidoRecibidoRespuesta>> recibidos(
      Authentication auth,
      @RequestParam(defaultValue = "0") int pagina,
      @RequestParam(defaultValue = "20") int tamano) {

    PageRequest pageable = PageRequest.of(
        Math.max(pagina, 0),
        Math.min(Math.max(tamano, 1), TAMANO_MAXIMO),
        Sort.by(Sort.Order.desc("fechaCreacion"), Sort.Order.desc("id")));

    return ResponseEntity.ok()
        .cacheControl(CacheControl.noStore())
        .body(pedidoConsultaService.recibidos(auth.getName(), pageable));
  }
}

