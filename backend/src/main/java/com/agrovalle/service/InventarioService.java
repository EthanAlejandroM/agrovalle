package com.agrovalle.service;

import com.agrovalle.dto.request.InventarioConsultaSolicitud;
import com.agrovalle.dto.response.PaginaRespuesta;
import com.agrovalle.dto.response.ProductoInventarioRespuesta;
import com.agrovalle.entity.Usuario;
import com.agrovalle.enums.OrdenCatalogo;
import com.agrovalle.enums.TipoUsuario;
import com.agrovalle.exception.AgricultorNoEncontradoException;
import com.agrovalle.exception.CategoriaNoEncontradaException;
import com.agrovalle.exception.RolAgricultorInvalidoException;
import com.agrovalle.repository.CategoriaProductoRepository;
import com.agrovalle.repository.CriteriosCatalogo;
import com.agrovalle.repository.ProductoInventarioFila;
import com.agrovalle.repository.ProductoRepository;
import com.agrovalle.repository.UsuarioRepository;
import java.util.List;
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

  public InventarioService(
      UsuarioRepository usuarioRepository,
      ProductoRepository productoRepository,
      CategoriaProductoRepository categoriaProductoRepository) {

    this.usuarioRepository = usuarioRepository;
    this.productoRepository = productoRepository;
    this.categoriaProductoRepository = categoriaProductoRepository;
  }

  /**
   * @param correoAutenticado correo del token validado
   * @param consulta filtros, orden y página ya validados por el controlador
   */
  @Transactional(readOnly = true)
  public PaginaRespuesta<ProductoInventarioRespuesta> listar(
      String correoAutenticado, InventarioConsultaSolicitud consulta) {

    Usuario agricultor = usuarioRepository.findByCorreo(correoAutenticado)
        .orElseThrow(() -> new AgricultorNoEncontradoException(
            "No se encontró el usuario autenticado."));

    // El rol se lee de la base de datos, no del token.
    if (agricultor.getRol() != TipoUsuario.AGRICULTOR) {
      throw new RolAgricultorInvalidoException(
          "Solo un agricultor puede consultar su inventario.");
    }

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
