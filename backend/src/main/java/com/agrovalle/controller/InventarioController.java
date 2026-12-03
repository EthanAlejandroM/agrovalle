package com.agrovalle.controller;

import com.agrovalle.dto.request.InventarioConsultaSolicitud;
import com.agrovalle.dto.response.PaginaRespuesta;
import com.agrovalle.dto.response.ProductoInventarioDetalleRespuesta;
import com.agrovalle.dto.response.ProductoInventarioRespuesta;
import com.agrovalle.service.InventarioService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Inventario del agricultor (complemento de HU-13): {@code GET
 * /api/v1/productos/mios} devuelve todos los productos que publicó el
 * agricultor autenticado, con o sin stock.
 *
 * <p>Parámetros (todos opcionales): {@code pagina} (desde 0), {@code tamano}
 * (1 a 50, por defecto 20), {@code idCategoria}, {@code texto} y {@code orden}
 * ({@code nombre_asc} por defecto, {@code nombre_desc}, {@code precio_asc},
 * {@code precio_desc}).
 *
 * <p>{@code GET /api/v1/productos/mios/{idProducto}} (T-13.24) devuelve uno de
 * sus productos con todos sus lotes y el estado de cada uno, para la pantalla
 * «Editar producto publicado». Otro agricultor recibe 403 y un producto que no
 * existe, 404.
 *
 * <p>Va en su propio controlador para no cambiar {@link ProductoController},
 * que maneja la publicación y la actualización de productos y lotes.
 */
@RestController
@RequestMapping("/api/v1/productos/mios")
public class InventarioController {

  private final InventarioService inventarioService;

  public InventarioController(InventarioService inventarioService) {
    this.inventarioService = inventarioService;
  }

  @GetMapping
  public ResponseEntity<PaginaRespuesta<ProductoInventarioRespuesta>> listar(
      Principal principal,
      @Valid @ModelAttribute InventarioConsultaSolicitud consulta) {

    // no-store: el agricultor debe ver siempre el stock actual de sus lotes.
    return ResponseEntity.ok()
        .cacheControl(CacheControl.noStore())
        .body(inventarioService.listar(principal.getName(), consulta));
  }

  @GetMapping("/{idProducto}")
  public ResponseEntity<ProductoInventarioDetalleRespuesta> detalle(
      @PathVariable Integer idProducto,
      Principal principal) {

    // no-store: la edición debe partir siempre del stock y el estado actuales.
    return ResponseEntity.ok()
        .cacheControl(CacheControl.noStore())
        .body(inventarioService.detalle(idProducto, principal.getName()));
  }
}
