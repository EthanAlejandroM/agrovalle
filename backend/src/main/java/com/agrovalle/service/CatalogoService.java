package com.agrovalle.service;

import com.agrovalle.dto.request.CatalogoConsultaSolicitud;
import com.agrovalle.dto.response.PaginaRespuesta;
import com.agrovalle.dto.response.ProductoCatalogoRespuesta;
import com.agrovalle.enums.OrdenCatalogo;
import com.agrovalle.exception.CategoriaNoEncontradaException;
import com.agrovalle.exception.ProductoNoEncontradoException;
import com.agrovalle.repository.CategoriaProductoRepository;
import com.agrovalle.repository.CriteriosCatalogo;
import com.agrovalle.repository.ProductoCatalogoFila;
import com.agrovalle.repository.ProductoRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * HU-20: catálogo general de productos, de solo lectura.
 *
 * <p>Compradores y agricultores ven los mismos productos: los de todos los
 * agricultores que tienen stock disponible. Siempre se lee de la base de datos
 * (no hay caché de aplicación), así que después de que un agricultor actualiza
 * un lote (HU-13) la siguiente consulta ya muestra la cantidad nueva; si el
 * lote queda en 0 el producto desaparece y si se reabastece vuelve a aparecer
 * (V-20.7).
 */
@Service
public class CatalogoService {

  private final ProductoRepository productoRepository;
  private final CategoriaProductoRepository categoriaProductoRepository;

  public CatalogoService(
      ProductoRepository productoRepository,
      CategoriaProductoRepository categoriaProductoRepository) {

    this.productoRepository = productoRepository;
    this.categoriaProductoRepository = categoriaProductoRepository;
  }

  /**
   * @param consulta filtros, orden y página ya validados por el controlador
   * @param puedeComprar {@code true} si el usuario autenticado es comprador
   */
  @Transactional(readOnly = true)
  public PaginaRespuesta<ProductoCatalogoRespuesta> listar(
      CatalogoConsultaSolicitud consulta, boolean puedeComprar) {

    // V-20.10: filtrar por una categoría que no existe es un error, no una
    // lista vacía; así la interfaz detecta un enlace o un id equivocado.
    Integer idCategoria = consulta.idCategoria();
    if (idCategoria != null && !categoriaProductoRepository.existsById(idCategoria)) {
      throw new CategoriaNoEncontradaException(
          "No existe la categoría con id " + idCategoria + ".");
    }

    CriteriosCatalogo criterios = new CriteriosCatalogo(
        idCategoria,
        normalizar(consulta.municipio()),
        normalizar(consulta.texto()),
        OrdenCatalogo.desde(consulta.orden()));

    Page<ProductoCatalogoFila> pagina = productoRepository.buscarCatalogo(
        criterios, PageRequest.of(consulta.pagina(), consulta.tamano()));

    // V-20.12: si nada coincide, la página llega vacía y se responde 200.
    List<ProductoCatalogoRespuesta> contenido = pagina.getContent().stream()
        .map(fila -> aRespuesta(fila, puedeComprar))
        .toList();

    return PaginaRespuesta.de(pagina, contenido);
  }

  /**
   * Detalle de un producto del catálogo (vista al hacer clic en una tarjeta).
   * Solo se muestra si tiene stock disponible, igual que en el listado; si no
   * existe, no es positivo o se agotó, responde 404 PRODUCTO_NO_ENCONTRADO.
   *
   * @param idProducto id del producto
   * @param puedeComprar {@code true} si el usuario autenticado es comprador
   */
  @Transactional(readOnly = true)
  public ProductoCatalogoRespuesta obtener(Integer idProducto, boolean puedeComprar) {
    if (idProducto == null || idProducto <= 0) {
      throw productoNoEncontrado(idProducto);
    }
    return productoRepository.buscarProductoCatalogo(idProducto)
        .map(fila -> aRespuesta(fila, puedeComprar))
        .orElseThrow(() -> productoNoEncontrado(idProducto));
  }

  private static ProductoNoEncontradoException productoNoEncontrado(Integer idProducto) {
    return new ProductoNoEncontradoException(
        "No hay un producto disponible en el catálogo con id " + idProducto + ".");
  }

  private static ProductoCatalogoRespuesta aRespuesta(
      ProductoCatalogoFila fila, boolean puedeComprar) {

    return new ProductoCatalogoRespuesta(
        fila.idProducto(),
        fila.nombre(),
        fila.tipoProducto(),
        fila.idCategoria(),
        fila.categoria(),
        fila.precio(),
        fila.unidadMedida().name(),
        fila.municipio(),
        fila.cantidadDisponible(),
        fila.nombreAgricultor(),
        fila.imagen(),
        puedeComprar);
  }

  /** Quita los espacios de los extremos; un filtro en blanco no filtra. */
  private static String normalizar(String valor) {
    if (valor == null || valor.isBlank()) {
      return null;
    }
    return valor.strip();
  }
}
