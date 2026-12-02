package com.agrovalle.controller;

import com.agrovalle.dto.request.CatalogoConsultaSolicitud;
import com.agrovalle.dto.response.PaginaRespuesta;
import com.agrovalle.dto.response.ProductoCatalogoRespuesta;
import com.agrovalle.enums.TipoUsuario;
import com.agrovalle.service.CatalogoService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * HU-20: catálogo de productos. Solo lectura: no hay endpoints de escritura.
 *
 * <p>Parámetros (todos opcionales): {@code pagina} (desde 0), {@code tamano}
 * (1 a 50, por defecto 20), {@code idCategoria}, {@code municipio},
 * {@code texto} y {@code orden} ({@code nombre_asc} por defecto,
 * {@code nombre_desc}, {@code precio_asc}, {@code precio_desc}). Cualquier
 * otro parámetro, como {@code sort}, se ignora.
 *
 * <p>{@code GET /api/v1/catalogo/{idProducto}} devuelve el detalle de un
 * producto con los mismos datos y la misma regla de stock que el listado.
 *
 * <p>El acceso (comprador o agricultor autenticado) lo controla
 * {@code SecurityConfig}.
 */
@RestController
@RequestMapping("/api/v1/catalogo")
public class CatalogoController {

  private static final String ROL_COMPRADOR = "ROLE_" + TipoUsuario.COMPRADOR.name();

  private final CatalogoService catalogoService;

  public CatalogoController(CatalogoService catalogoService) {
    this.catalogoService = catalogoService;
  }

  @GetMapping
  public ResponseEntity<PaginaRespuesta<ProductoCatalogoRespuesta>> listar(
      Authentication auth,
      @Valid @ModelAttribute CatalogoConsultaSolicitud consulta) {

    // T-20.6: Cache-Control: no-store para que ni el navegador ni un proxy
    // muestren una cantidad disponible vieja.
    return ResponseEntity.ok()
        .cacheControl(CacheControl.noStore())
        .body(catalogoService.listar(consulta, esComprador(auth)));
  }

  /**
   * Detalle de un producto del catálogo: los mismos datos de una tarjeta del
   * listado. {@code 404 PRODUCTO_NO_ENCONTRADO} si no existe o ya no tiene stock.
   */
  @GetMapping("/{idProducto}")
  public ResponseEntity<ProductoCatalogoRespuesta> obtener(
      Authentication auth,
      @PathVariable Integer idProducto) {

    return ResponseEntity.ok()
        .cacheControl(CacheControl.noStore())
        .body(catalogoService.obtener(idProducto, esComprador(auth)));
  }

  /**
   * El rol viene de la autoridad que JwtAuthenticationFilter carga desde la
   * base de datos en cada petición, así que no hace falta volver a consultarla.
   */
  private static boolean esComprador(Authentication auth) {
    return auth.getAuthorities().stream()
        .anyMatch(autoridad -> ROL_COMPRADOR.equals(autoridad.getAuthority()));
  }
}
