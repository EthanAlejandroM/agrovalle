package com.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.agrovalle.dto.response.ProductoInventarioDetalleRespuesta;
import com.agrovalle.entity.CategoriaProducto;
import com.agrovalle.entity.CategoriaProductoFabrica;
import com.agrovalle.entity.EstadoTrazabilidad;
import com.agrovalle.entity.LoteProduccion;
import com.agrovalle.entity.Producto;
import com.agrovalle.entity.Usuario;
import com.agrovalle.enums.EstadoLote;
import com.agrovalle.enums.TipoUsuario;
import com.agrovalle.enums.UnidadMedida;
import com.agrovalle.exception.AgricultorNoAutorizadoException;
import com.agrovalle.exception.AgricultorNoEncontradoException;
import com.agrovalle.exception.ProductoNoEncontradoException;
import com.agrovalle.exception.RolAgricultorInvalidoException;
import com.agrovalle.repository.CategoriaProductoRepository;
import com.agrovalle.repository.EstadoTrazabilidadRepository;
import com.agrovalle.repository.LoteProduccionRepository;
import com.agrovalle.repository.ProductoRepository;
import com.agrovalle.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** GET /api/v1/productos/mios/{idProducto}: un producto del agricultor con sus lotes (T-13.24). */
@ExtendWith(MockitoExtension.class)
@DisplayName("InventarioService - detalle de un producto con sus lotes")
class InventarioDetalleServiceTest {

  private static final String CORREO = "finca@agrovalle.test";
  private static final int ID_AGRICULTOR = 15;
  private static final int ID_PRODUCTO = 7;

  @Mock
  private UsuarioRepository usuarioRepository;

  @Mock
  private ProductoRepository productoRepository;

  @Mock
  private CategoriaProductoRepository categoriaProductoRepository;

  @Mock
  private LoteProduccionRepository loteProduccionRepository;

  @Mock
  private EstadoTrazabilidadRepository estadoTrazabilidadRepository;

  @InjectMocks
  private InventarioService inventarioService;

  // ---------- Datos de apoyo ----------

  private static Usuario usuario(int id, TipoUsuario rol) {
    Usuario usuario = new Usuario();
    usuario.setId(id);
    usuario.setCorreo(CORREO);
    usuario.setRol(rol);
    return usuario;
  }

  private void sesion(TipoUsuario rol) {
    when(usuarioRepository.findByCorreo(CORREO))
        .thenReturn(Optional.of(usuario(ID_AGRICULTOR, rol)));
  }

  private void productoDe(int idDueno) {
    CategoriaProducto categoria =
        CategoriaProductoFabrica.crear(2, "Verduras y Hortalizas", "Pruebas");

    Producto producto = new Producto();
    producto.setIdProducto(ID_PRODUCTO);
    producto.setNombre("Maíz");
    producto.setTipoProducto("Dulce");
    producto.setCategoria(categoria);
    producto.setAgricultor(usuario(idDueno, TipoUsuario.AGRICULTOR));
    producto.setUnidadMedida(UnidadMedida.KILOGRAMO);
    producto.setPrecio(new BigDecimal("5000.00"));
    producto.setImagen("https://cdn.test/7/maiz.jpg");
    when(productoRepository.findById(ID_PRODUCTO)).thenReturn(Optional.of(producto));
  }

  private static LoteProduccion lote(int id, String producida, String disponible) {
    LoteProduccion lote = new LoteProduccion();
    lote.setIdLote(id);
    lote.setCodigoLote("LOT-" + id);
    lote.setFechaCosecha(LocalDate.of(2026, 11, 15));
    lote.setCantidadProducida(new BigDecimal(producida));
    lote.setCantidadDisponible(new BigDecimal(disponible));
    lote.setUbicacionLote("Vereda La Elvira, Finca La Esperanza, Palmira");
    return lote;
  }

  private static EstadoTrazabilidad registro(LoteProduccion lote, EstadoLote estado, int minuto) {
    EstadoTrazabilidad registro = new EstadoTrazabilidad();
    registro.setLote(lote);
    registro.setEstadoLote(estado);
    registro.setFechaHora(OffsetDateTime.parse("2026-12-01T10:00:00-05:00").plusMinutes(minuto));
    return registro;
  }

  // ---------- Casos ----------

  @Test
  @DisplayName("Devuelve el producto con todos sus lotes y el estado actual de cada uno")
  void productoConLotes() {
    sesion(TipoUsuario.AGRICULTOR);
    productoDe(ID_AGRICULTOR);
    LoteProduccion disponible = lote(1, "500", "5");
    LoteProduccion agotado = lote(2, "500", "0");
    when(loteProduccionRepository.lotesDelProducto(ID_PRODUCTO))
        .thenReturn(List.of(disponible, agotado));
    // Del más reciente al más antiguo, como la consulta: el primero de cada lote es el actual.
    when(estadoTrazabilidadRepository.historialDeLotes(List.of(1, 2))).thenReturn(List.of(
        registro(agotado, EstadoLote.AGOTADO, 30),
        registro(disponible, EstadoLote.DISPONIBLE, 20),
        registro(agotado, EstadoLote.DISPONIBLE, 10)));

    ProductoInventarioDetalleRespuesta respuesta = inventarioService.detalle(ID_PRODUCTO, CORREO);

    assertEquals("Maíz", respuesta.nombre());
    assertEquals("Dulce", respuesta.tipoProducto());
    assertEquals(2, respuesta.idCategoria());
    assertEquals("KILOGRAMO", respuesta.unidadMedida());
    assertEquals(0, new BigDecimal("5").compareTo(respuesta.cantidadDisponible()));
    assertEquals(2, respuesta.lotes().size());
    assertEquals("LOT-1", respuesta.lotes().get(0).codigoLote());
    assertEquals("DISPONIBLE", respuesta.lotes().get(0).estado());
    assertEquals("AGOTADO", respuesta.lotes().get(1).estado());
    assertEquals("Vereda La Elvira, Finca La Esperanza, Palmira",
        respuesta.lotes().get(1).ubicacionLote());
  }

  @Test
  @DisplayName("Lote sin trazabilidad (datos antiguos): el estado sale de su stock")
  void loteSinTrazabilidad() {
    sesion(TipoUsuario.AGRICULTOR);
    productoDe(ID_AGRICULTOR);
    when(loteProduccionRepository.lotesDelProducto(ID_PRODUCTO))
        .thenReturn(List.of(lote(1, "500", "40"), lote(2, "300", "0")));
    when(estadoTrazabilidadRepository.historialDeLotes(List.of(1, 2))).thenReturn(List.of());

    ProductoInventarioDetalleRespuesta respuesta = inventarioService.detalle(ID_PRODUCTO, CORREO);

    assertEquals("DISPONIBLE", respuesta.lotes().get(0).estado());
    assertEquals("AGOTADO", respuesta.lotes().get(1).estado());
  }

  @Test
  @DisplayName("Producto sin lotes: lista vacía, stock 0 y no consulta la trazabilidad")
  void productoSinLotes() {
    sesion(TipoUsuario.AGRICULTOR);
    productoDe(ID_AGRICULTOR);
    when(loteProduccionRepository.lotesDelProducto(ID_PRODUCTO)).thenReturn(List.of());

    ProductoInventarioDetalleRespuesta respuesta = inventarioService.detalle(ID_PRODUCTO, CORREO);

    assertTrue(respuesta.lotes().isEmpty());
    assertEquals(0, BigDecimal.ZERO.compareTo(respuesta.cantidadDisponible()));
    verify(estadoTrazabilidadRepository, never()).historialDeLotes(any());
  }

  @Test
  @DisplayName("Producto de otro agricultor: AgricultorNoAutorizadoException (403) y no lee lotes")
  void productoAjeno() {
    sesion(TipoUsuario.AGRICULTOR);
    productoDe(99);

    assertThrows(AgricultorNoAutorizadoException.class,
        () -> inventarioService.detalle(ID_PRODUCTO, CORREO));

    verifyNoInteractions(loteProduccionRepository, estadoTrazabilidadRepository);
  }

  @Test
  @DisplayName("Producto inexistente: ProductoNoEncontradoException (404)")
  void productoInexistente() {
    sesion(TipoUsuario.AGRICULTOR);
    when(productoRepository.findById(ID_PRODUCTO)).thenReturn(Optional.empty());

    assertThrows(ProductoNoEncontradoException.class,
        () -> inventarioService.detalle(ID_PRODUCTO, CORREO));

    verifyNoInteractions(loteProduccionRepository);
  }

  @Test
  @DisplayName("Un comprador no tiene inventario: RolAgricultorInvalidoException (403)")
  void comprador() {
    sesion(TipoUsuario.COMPRADOR);

    assertThrows(RolAgricultorInvalidoException.class,
        () -> inventarioService.detalle(ID_PRODUCTO, CORREO));

    verifyNoInteractions(productoRepository, loteProduccionRepository);
  }

  @Test
  @DisplayName("Usuario del token inexistente: AgricultorNoEncontradoException (404)")
  void usuarioInexistente() {
    when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.empty());

    assertThrows(AgricultorNoEncontradoException.class,
        () -> inventarioService.detalle(ID_PRODUCTO, CORREO));

    verifyNoInteractions(productoRepository);
  }
}
