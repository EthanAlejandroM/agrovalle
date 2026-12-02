package com.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.agrovalle.dto.request.InventarioConsultaSolicitud;
import com.agrovalle.dto.response.PaginaRespuesta;
import com.agrovalle.dto.response.ProductoInventarioRespuesta;
import com.agrovalle.entity.Usuario;
import com.agrovalle.enums.OrdenCatalogo;
import com.agrovalle.enums.TipoUsuario;
import com.agrovalle.enums.UnidadMedida;
import com.agrovalle.exception.AgricultorNoEncontradoException;
import com.agrovalle.exception.CategoriaNoEncontradaException;
import com.agrovalle.exception.RolAgricultorInvalidoException;
import com.agrovalle.repository.CategoriaProductoRepository;
import com.agrovalle.repository.CriteriosCatalogo;
import com.agrovalle.repository.ProductoInventarioFila;
import com.agrovalle.repository.ProductoRepository;
import com.agrovalle.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/**
 * Reglas del servicio del inventario. Lo que depende de la consulta (solo los
 * productos del agricultor, agotados con stock 0, filtros y orden) se prueba
 * contra H2 en InventarioConsultaRepositoryTest.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("InventarioService - inventario del agricultor")
class InventarioServiceTest {

  private static final String CORREO = "finca@agrovalle.test";

  @Mock
  private UsuarioRepository usuarioRepository;

  @Mock
  private ProductoRepository productoRepository;

  @Mock
  private CategoriaProductoRepository categoriaProductoRepository;

  @InjectMocks
  private InventarioService inventarioService;

  // ---------- Datos de apoyo ----------

  private void usuarioConRol(TipoUsuario rol) {
    Usuario usuario = new Usuario();
    usuario.setId(15);
    usuario.setCorreo(CORREO);
    usuario.setRol(rol);
    when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
  }

  private void repositorioDevuelve(ProductoInventarioFila... filas) {
    when(productoRepository.buscarInventario(eq(15), any(CriteriosCatalogo.class),
        any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(filas), PageRequest.of(0, 20), filas.length));
  }

  private static ProductoInventarioFila tomate(String disponible) {
    return new ProductoInventarioFila(
        7, "Tomate chonto", "Hortaliza", UnidadMedida.KILOGRAMO, new BigDecimal("2500.00"),
        "https://ejemplo.com/tomate.jpg", 1, "Hortalizas",
        disponible == null ? null : new BigDecimal(disponible));
  }

  private CriteriosCatalogo criteriosEnviados() {
    ArgumentCaptor<CriteriosCatalogo> captor = ArgumentCaptor.forClass(CriteriosCatalogo.class);
    verify(productoRepository).buscarInventario(eq(15), captor.capture(), any(Pageable.class));
    return captor.getValue();
  }

  // ---------- Pruebas ----------

  @Test
  @DisplayName("Devuelve los productos del agricultor del token con sus datos")
  void listaElInventario() {
    usuarioConRol(TipoUsuario.AGRICULTOR);
    repositorioDevuelve(tomate("350.00"));

    PaginaRespuesta<ProductoInventarioRespuesta> respuesta =
        inventarioService.listar(CORREO, InventarioConsultaSolicitud.porDefecto());

    ProductoInventarioRespuesta producto = respuesta.contenido().get(0);
    assertEquals(7, producto.idProducto());
    assertEquals("Tomate chonto", producto.nombre());
    assertEquals("Hortalizas", producto.categoria());
    assertEquals("KILOGRAMO", producto.unidadMedida());
    assertEquals(0, new BigDecimal("350.00").compareTo(producto.cantidadDisponible()));
    assertEquals(1, respuesta.totalElementos());
  }

  @Test
  @DisplayName("Un producto sin lotes con existencias llega con cantidad 0")
  void agotadoConCantidadCero() {
    usuarioConRol(TipoUsuario.AGRICULTOR);
    repositorioDevuelve(tomate(null));

    ProductoInventarioRespuesta producto = inventarioService
        .listar(CORREO, InventarioConsultaSolicitud.porDefecto()).contenido().get(0);

    assertEquals(0, BigDecimal.ZERO.compareTo(producto.cantidadDisponible()));
  }

  @Test
  @DisplayName("Envía al repositorio la categoría, el texto sin espacios, el orden y la página")
  void enviaLosCriterios() {
    usuarioConRol(TipoUsuario.AGRICULTOR);
    when(categoriaProductoRepository.existsById(2)).thenReturn(true);
    when(productoRepository.buscarInventario(eq(15), any(CriteriosCatalogo.class),
        eq(PageRequest.of(1, 12))))
        .thenReturn(new PageImpl<>(List.of(), PageRequest.of(1, 12), 0));

    inventarioService.listar(CORREO,
        new InventarioConsultaSolicitud(1, 12, 2, "  mango ", "precio_desc"));

    CriteriosCatalogo criterios = criteriosEnviados();
    assertEquals(2, criterios.idCategoria());
    assertEquals("mango", criterios.texto());
    assertNull(criterios.municipio());
    assertEquals(OrdenCatalogo.PRECIO_DESC, criterios.orden());
  }

  @Test
  @DisplayName("Un texto en blanco no filtra")
  void textoEnBlanco() {
    usuarioConRol(TipoUsuario.AGRICULTOR);
    repositorioDevuelve();

    inventarioService.listar(CORREO, new InventarioConsultaSolicitud(null, null, null, "   ", null));

    assertNull(criteriosEnviados().texto());
  }

  @Test
  @DisplayName("Categoría inexistente: CategoriaNoEncontradaException y no consulta productos")
  void categoriaInexistente() {
    usuarioConRol(TipoUsuario.AGRICULTOR);
    when(categoriaProductoRepository.existsById(99)).thenReturn(false);

    assertThrows(CategoriaNoEncontradaException.class, () -> inventarioService.listar(CORREO,
        new InventarioConsultaSolicitud(null, null, 99, null, null)));

    verifyNoInteractions(productoRepository);
  }

  @Test
  @DisplayName("Un comprador no tiene inventario: RolAgricultorInvalidoException")
  void compradorRechazado() {
    usuarioConRol(TipoUsuario.COMPRADOR);

    assertThrows(RolAgricultorInvalidoException.class,
        () -> inventarioService.listar(CORREO, InventarioConsultaSolicitud.porDefecto()));

    verifyNoInteractions(productoRepository);
  }

  @Test
  @DisplayName("Usuario del token inexistente: AgricultorNoEncontradoException")
  void usuarioInexistente() {
    when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.empty());

    assertThrows(AgricultorNoEncontradoException.class,
        () -> inventarioService.listar(CORREO, InventarioConsultaSolicitud.porDefecto()));

    verifyNoInteractions(productoRepository);
  }
}
