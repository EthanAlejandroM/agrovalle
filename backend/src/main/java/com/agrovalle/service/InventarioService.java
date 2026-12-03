package com.agrovalle.service;

import com.agrovalle.dto.request.InventarioConsultaSolicitud;
import com.agrovalle.dto.response.PaginaRespuesta;
import com.agrovalle.dto.response.ProductoInventarioDetalleRespuesta;
import com.agrovalle.dto.response.ProductoInventarioRespuesta;
import com.agrovalle.entity.EstadoTrazabilidad;
import com.agrovalle.entity.LoteProduccion;
import com.agrovalle.entity.Producto;
import com.agrovalle.entity.Usuario;
import com.agrovalle.enums.EstadoLote;
import com.agrovalle.enums.OrdenCatalogo;
import com.agrovalle.enums.TipoUsuario;
import com.agrovalle.exception.AgricultorNoAutorizadoException;
import com.agrovalle.exception.AgricultorNoEncontradoException;
import com.agrovalle.exception.CategoriaNoEncontradaException;
import com.agrovalle.exception.ProductoNoEncontradoException;
import com.agrovalle.exception.RolAgricultorInvalidoException;
import com.agrovalle.repository.CategoriaProductoRepository;
import com.agrovalle.repository.CriteriosCatalogo;
import com.agrovalle.repository.EstadoTrazabilidadRepository;
import com.agrovalle.repository.LoteProduccionRepository;
import com.agrovalle.repository.ProductoInventarioFila;
import com.agrovalle.repository.ProductoRepository;
import com.agrovalle.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Inventario del agricultor: todos los productos que publicó, con o sin stock
 * (complemento de HU-13, control de inventario).
 *
 * <p>El agricultor sale siempre del token: no se recibe un id por parámetro,
 * así que nadie puede consultar el inventario de otro. Como el catálogo, lee
 * siempre de la base de datos (sin caché).
 */
@Service
public class InventarioService {

  private final UsuarioRepository usuarioRepository;
  private final ProductoRepository productoRepository;
  private final CategoriaProductoRepository categoriaProductoRepository;
  private final LoteProduccionRepository loteProduccionRepository;
  private final EstadoTrazabilidadRepository estadoTrazabilidadRepository;

  public InventarioService(
      UsuarioRepository usuarioRepository,
      ProductoRepository productoRepository,
      CategoriaProductoRepository categoriaProductoRepository,
      LoteProduccionRepository loteProduccionRepository,
      EstadoTrazabilidadRepository estadoTrazabilidadRepository) {

    this.usuarioRepository = usuarioRepository;
    this.productoRepository = productoRepository;
    this.categoriaProductoRepository = categoriaProductoRepository;
    this.loteProduccionRepository = loteProduccionRepository;
    this.estadoTrazabilidadRepository = estadoTrazabilidadRepository;
  }

  /**
   * @param correoAutenticado correo del token validado
   * @param consulta filtros, orden y página ya validados por el controlador
   */
  @Transactional(readOnly = true)
  public PaginaRespuesta<ProductoInventarioRespuesta> listar(
      String correoAutenticado, InventarioConsultaSolicitud consulta) {

    Usuario agricultor = agricultorAutenticado(correoAutenticado);

    // Igual que en el catálogo: filtrar por una categoría que no existe es un error.
    Integer idCategoria = consulta.idCategoria();
    if (idCategoria != null && !categoriaProductoRepository.existsById(idCategoria)) {
      throw new CategoriaNoEncontradaException(
          "No existe la categoría con id " + idCategoria + ".");
    }

    CriteriosCatalogo criterios = new CriteriosCatalogo(
        idCategoria,
        null,
        normalizar(consulta.texto()),
        OrdenCatalogo.desde(consulta.orden()));

    Page<ProductoInventarioFila> pagina = productoRepository.buscarInventario(
        agricultor.getId(), criterios, PageRequest.of(consulta.pagina(), consulta.tamano()));

    List<ProductoInventarioRespuesta> contenido = pagina.getContent().stream()
        .map(InventarioService::aRespuesta)
        .toList();

    return PaginaRespuesta.de(pagina, contenido);
  }

  /**
   * Un producto del agricultor con todos sus lotes y el estado de cada uno
   * (T-13.24). Primero se valida la existencia (404) y luego la propiedad
   * (403), igual que al editar el producto.
   *
   * @param idProducto        producto a consultar
   * @param correoAutenticado correo del token validado
   */
  @Transactional(readOnly = true)
  public ProductoInventarioDetalleRespuesta detalle(Integer idProducto, String correoAutenticado) {
    Usuario agricultor = agricultorAutenticado(correoAutenticado);

    Producto producto = productoRepository.findById(idProducto)
        .orElseThrow(() -> new ProductoNoEncontradoException(
            "El producto seleccionado no existe."));

    if (!agricultor.getId().equals(producto.getAgricultor().getId())) {
      throw new AgricultorNoAutorizadoException(
          "No puede consultar productos de otro agricultor.");
    }

    List<LoteProduccion> lotes = loteProduccionRepository.lotesDelProducto(idProducto);
    Map<Integer, EstadoLote> estados = estadosActuales(lotes);

    List<ProductoInventarioDetalleRespuesta.Lote> respuestaLotes = lotes.stream()
        .map(lote -> new ProductoInventarioDetalleRespuesta.Lote(
            lote.getIdLote(),
            lote.getCodigoLote(),
            lote.getFechaCosecha(),
            lote.getCantidadProducida(),
            lote.getCantidadDisponible(),
            lote.getUbicacionLote(),
            estados.get(lote.getIdLote()).name()))
        .toList();

    BigDecimal disponible = lotes.stream()
        .map(LoteProduccion::getCantidadDisponible)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    return new ProductoInventarioDetalleRespuesta(
        producto.getIdProducto(),
        producto.getNombre(),
        producto.getTipoProducto(),
        producto.getCategoria().getIdCategoria(),
        producto.getCategoria().getNombre(),
        producto.getPrecio(),
        producto.getUnidadMedida().name(),
        disponible,
        producto.getImagen(),
        respuestaLotes);
  }

  /** Usuario del token, que debe ser agricultor (el rol se lee de la base de datos). */
  private Usuario agricultorAutenticado(String correoAutenticado) {
    Usuario agricultor = usuarioRepository.findByCorreo(correoAutenticado)
        .orElseThrow(() -> new AgricultorNoEncontradoException(
            "No se encontró el usuario autenticado."));

    if (agricultor.getRol() != TipoUsuario.AGRICULTOR) {
      throw new RolAgricultorInvalidoException(
          "Solo un agricultor puede consultar su inventario.");
    }
    return agricultor;
  }

  /**
   * Estado actual de cada lote: su último registro de trazabilidad, leído para
   * todos los lotes en una sola consulta. Un lote sin trazabilidad (datos
   * antiguos) toma el estado de su stock, igual que al actualizar el lote.
   */
  private Map<Integer, EstadoLote> estadosActuales(List<LoteProduccion> lotes) {
    Map<Integer, EstadoLote> estados = new HashMap<>();
    if (lotes.isEmpty()) {
      return estados;
    }

    List<Integer> ids = lotes.stream().map(LoteProduccion::getIdLote).toList();
    // Viene del más reciente al más antiguo: el primero de cada lote gana.
    for (EstadoTrazabilidad registro : estadoTrazabilidadRepository.historialDeLotes(ids)) {
      estados.putIfAbsent(registro.getLote().getIdLote(), registro.getEstadoLote());
    }

    for (LoteProduccion lote : lotes) {
      estados.computeIfAbsent(lote.getIdLote(),
          id -> lote.getCantidadDisponible().compareTo(BigDecimal.ZERO) > 0
              ? EstadoLote.DISPONIBLE
              : EstadoLote.AGOTADO);
    }
    return estados;
  }

  private static ProductoInventarioRespuesta aRespuesta(ProductoInventarioFila fila) {
    return new ProductoInventarioRespuesta(
        fila.idProducto(),
        fila.nombre(),
        fila.tipoProducto(),
        fila.idCategoria(),
        fila.categoria(),
        fila.precio(),
        fila.unidadMedida().name(),
        fila.cantidadDisponible(),
        fila.imagen());
  }

  /** Quita los espacios de los extremos; un texto en blanco no filtra. */
  private static String normalizar(String valor) {
    if (valor == null || valor.isBlank()) {
      return null;
    }
    return valor.strip();
  }
}
