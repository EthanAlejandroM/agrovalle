package com.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.agrovalle.dto.response.PaginaRespuesta;
import com.agrovalle.dto.response.PedidoRecibidoRespuesta;
import com.agrovalle.entity.DetalleCompra;
import com.agrovalle.entity.DetalleLote;
import com.agrovalle.entity.Envio;
import com.agrovalle.entity.LoteProduccion;
import com.agrovalle.entity.OrdenCompra;
import com.agrovalle.entity.PedidoAgricultor;
import com.agrovalle.entity.Producto;
import com.agrovalle.entity.Usuario;
import com.agrovalle.enums.EstadoPedido;
import com.agrovalle.enums.TipoUsuario;
import com.agrovalle.exception.AgricultorNoEncontradoException;
import com.agrovalle.exception.RolAgricultorInvalidoException;
import com.agrovalle.repository.DetalleLoteRepository;
import com.agrovalle.repository.EnvioRepository;
import com.agrovalle.repository.PedidoAgricultorRepository;
import com.agrovalle.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
@DisplayName("PedidoConsultaService - Mis pedidos del agricultor (HU-19 / T-19.14)")
class PedidoConsultaServiceTest {

  private static final String CORREO = "agricultor@agrovalle.com";
  private static final int ID_AGRICULTOR = 2;
  private static final Pageable PAGINA = PageRequest.of(0, 20);

  @Mock
  private UsuarioRepository usuarioRepository;

  @Mock
  private PedidoAgricultorRepository pedidoAgricultorRepository;

  @Mock
  private EnvioRepository envioRepository;

  @Mock
  private DetalleLoteRepository detalleLoteRepository;

  @InjectMocks
  private PedidoConsultaService pedidoConsultaService;

  // ---------- Datos de apoyo ----------

  private Usuario usuario(TipoUsuario rol) {
    Usuario usuario = new Usuario();
    usuario.setId(ID_AGRICULTOR);
    usuario.setCorreo(CORREO);
    usuario.setRol(rol);
    return usuario;
  }

  private PedidoAgricultor pedido(int id, int idOrden, EstadoPedido estado, String subtotal) {
    OrdenCompra orden = new OrdenCompra();
    orden.setId(idOrden);

    PedidoAgricultor pedido = new PedidoAgricultor();
    pedido.setId(id);
    pedido.setOrden(orden);
    pedido.setEstadoPedido(estado);
    pedido.setSubtotalPedido(new BigDecimal(subtotal));
    pedido.setFechaCreacion(LocalDateTime.of(2026, 11, 28, 10, 0));
    return pedido;
  }

  private Envio envio(PedidoAgricultor pedido, String direccion) {
    Envio envio = new Envio();
    envio.setPedido(pedido);
    envio.setDireccionEntrega(direccion);
    return envio;
  }

  private DetalleCompra detalle(
      int id, int idOrden, int idProducto, String nombre, String cantidad, String precio) {
    OrdenCompra orden = new OrdenCompra();
    orden.setId(idOrden);

    Producto producto = new Producto();
    producto.setIdProducto(idProducto);
    producto.setNombre(nombre);

    BigDecimal cant = new BigDecimal(cantidad);
    BigDecimal prec = new BigDecimal(precio);

    DetalleCompra detalle = new DetalleCompra();
    detalle.setId(id);
    detalle.setOrden(orden);
    detalle.setProducto(producto);
    detalle.setCantidad(cant);
    detalle.setPrecioUnitario(prec);
    detalle.setTotal(cant.multiply(prec));
    return detalle;
  }

  private DetalleLote asignacion(DetalleCompra detalle, int idLote, String codigo, String cantidad) {
    LoteProduccion lote = new LoteProduccion();
    lote.setIdLote(idLote);
    lote.setCodigoLote(codigo);
    lote.setUbicacionLote("Finca El Paraíso, Dagua");

    DetalleLote asignacion = new DetalleLote();
    asignacion.setDetalleCompra(detalle);
    asignacion.setLote(lote);
    asignacion.setCantidadAsignada(new BigDecimal(cantidad));
    return asignacion;
  }

  private void autenticarAgricultor() {
    when(usuarioRepository.findByCorreo(CORREO))
        .thenReturn(Optional.of(usuario(TipoUsuario.AGRICULTOR)));
  }

  // ---------- Pruebas ----------

  @Test
  @DisplayName("Muestra el pedido con estado, subtotal, dirección y la línea repartida en dos lotes")
  void mapeaPedidoConLotes() {
    autenticarAgricultor();
    PedidoAgricultor pedido = pedido(11, 100, EstadoPedido.PENDIENTE, "75000.00");
    when(pedidoAgricultorRepository.findByAgricultorId(ID_AGRICULTOR, PAGINA))
        .thenReturn(new PageImpl<>(List.of(pedido), PAGINA, 1));
    when(envioRepository.buscarPorPedidos(List.of(11)))
        .thenReturn(List.of(envio(pedido, "Calle 5 # 10-20, Cali")));

    DetalleCompra tomate = detalle(50, 100, 7, "Tomate chonto", "30.00", "2500.00");
    when(detalleLoteRepository.buscarDeAgricultorEnOrdenes(ID_AGRICULTOR, Set.of(100)))
        .thenReturn(List.of(
            asignacion(tomate, 1, "LOTE-001", "20.00"),
            asignacion(tomate, 2, "LOTE-002", "10.00")));

    PaginaRespuesta<PedidoRecibidoRespuesta> respuesta =
        pedidoConsultaService.recibidos(CORREO, PAGINA);

    assertEquals(1, respuesta.contenido().size());
    PedidoRecibidoRespuesta p = respuesta.contenido().get(0);
    assertEquals(11, p.idPedido());
    assertEquals(100, p.idOrden());
    assertEquals("PENDIENTE", p.estado());
    assertEquals(0, new BigDecimal("75000.00").compareTo(p.subtotal()));
    assertEquals("Calle 5 # 10-20, Cali", p.direccionEntrega());

    assertEquals(1, p.items().size());
    PedidoRecibidoRespuesta.Item item = p.items().get(0);
    assertEquals(7, item.idProducto());
    assertEquals("Tomate chonto", item.nombreProducto());
    assertEquals(0, new BigDecimal("30.00").compareTo(item.cantidad()));

    assertEquals(2, item.lotes().size());
    assertEquals("LOTE-001", item.lotes().get(0).codigoLote());
    assertEquals("Finca El Paraíso, Dagua", item.lotes().get(0).ubicacionLote());
    assertEquals(0, new BigDecimal("20.00").compareTo(item.lotes().get(0).cantidad()));
    assertEquals("LOTE-002", item.lotes().get(1).codigoLote());
    assertEquals(0, new BigDecimal("10.00").compareTo(item.lotes().get(1).cantidad()));
  }

  @Test
  @DisplayName("Un pedido con dos productos muestra dos líneas, cada una con sus lotes")
  void variasLineasEnUnPedido() {
    autenticarAgricultor();
    PedidoAgricultor pedido = pedido(11, 100, EstadoPedido.PAGADO, "9000.00");
    when(pedidoAgricultorRepository.findByAgricultorId(ID_AGRICULTOR, PAGINA))
        .thenReturn(new PageImpl<>(List.of(pedido), PAGINA, 1));
    when(envioRepository.buscarPorPedidos(List.of(11)))
        .thenReturn(List.of(envio(pedido, "Calle 5")));

    DetalleCompra tomate = detalle(50, 100, 7, "Tomate chonto", "2.00", "2500.00");
    DetalleCompra cebolla = detalle(51, 100, 8, "Cebolla larga", "1.00", "4000.00");
    when(detalleLoteRepository.buscarDeAgricultorEnOrdenes(ID_AGRICULTOR, Set.of(100)))
        .thenReturn(List.of(
            asignacion(tomate, 1, "LOTE-001", "2.00"),
            asignacion(cebolla, 3, "LOTE-003", "1.00")));

    List<PedidoRecibidoRespuesta.Item> items =
        pedidoConsultaService.recibidos(CORREO, PAGINA).contenido().get(0).items();

    assertEquals(2, items.size());
    assertEquals("Tomate chonto", items.get(0).nombreProducto());
    assertEquals("LOTE-001", items.get(0).lotes().get(0).codigoLote());
    assertEquals("Cebolla larga", items.get(1).nombreProducto());
    assertEquals("LOTE-003", items.get(1).lotes().get(0).codigoLote());
  }

  @Test
  @DisplayName("Con varios pedidos, cada uno recibe solo las asignaciones de su orden")
  void asignacionesPorOrden() {
    autenticarAgricultor();
    PedidoAgricultor reciente = pedido(12, 200, EstadoPedido.PENDIENTE, "5000.00");
    PedidoAgricultor antiguo = pedido(11, 100, EstadoPedido.CANCELADO, "7500.00");
    when(pedidoAgricultorRepository.findByAgricultorId(ID_AGRICULTOR, PAGINA))
        .thenReturn(new PageImpl<>(List.of(reciente, antiguo), PAGINA, 2));
    when(envioRepository.buscarPorPedidos(List.of(12, 11)))
        .thenReturn(List.of(envio(reciente, "Dirección A"), envio(antiguo, "Dirección B")));

    DetalleCompra deAntiguo = detalle(50, 100, 7, "Tomate chonto", "3.00", "2500.00");
    DetalleCompra deReciente = detalle(60, 200, 7, "Tomate chonto", "2.00", "2500.00");
    when(detalleLoteRepository.buscarDeAgricultorEnOrdenes(ID_AGRICULTOR, Set.of(100, 200)))
        .thenReturn(List.of(
            asignacion(deAntiguo, 1, "LOTE-001", "3.00"),
            asignacion(deReciente, 2, "LOTE-002", "2.00")));

    List<PedidoRecibidoRespuesta> pedidos =
        pedidoConsultaService.recibidos(CORREO, PAGINA).contenido();

    // Se conserva el orden que devuelve el repositorio (más recientes primero)
    assertEquals(12, pedidos.get(0).idPedido());
    assertEquals("Dirección A", pedidos.get(0).direccionEntrega());
    assertEquals("LOTE-002", pedidos.get(0).items().get(0).lotes().get(0).codigoLote());

    assertEquals(11, pedidos.get(1).idPedido());
    assertEquals("CANCELADO", pedidos.get(1).estado());
    assertEquals("Dirección B", pedidos.get(1).direccionEntrega());
    assertEquals("LOTE-001", pedidos.get(1).items().get(0).lotes().get(0).codigoLote());
  }

  @Test
  @DisplayName("Devuelve los datos de paginación de la página consultada")
  void devuelveDatosDePaginacion() {
    autenticarAgricultor();
    Pageable segunda = PageRequest.of(1, 5);
    PedidoAgricultor pedido = pedido(11, 100, EstadoPedido.PENDIENTE, "5000.00");
    when(pedidoAgricultorRepository.findByAgricultorId(ID_AGRICULTOR, segunda))
        .thenReturn(new PageImpl<>(List.of(pedido), segunda, 12));
    when(envioRepository.buscarPorPedidos(List.of(11))).thenReturn(List.of());
    when(detalleLoteRepository.buscarDeAgricultorEnOrdenes(ID_AGRICULTOR, Set.of(100)))
        .thenReturn(List.of());

    PaginaRespuesta<PedidoRecibidoRespuesta> respuesta =
        pedidoConsultaService.recibidos(CORREO, segunda);

    assertEquals(1, respuesta.pagina());
    assertEquals(5, respuesta.tamano());
    assertEquals(12, respuesta.totalElementos());
    assertEquals(3, respuesta.totalPaginas());
  }

  @Test
  @DisplayName("Sin pedidos devuelve una lista vacía y no consulta envíos ni lotes")
  void sinPedidos() {
    autenticarAgricultor();
    when(pedidoAgricultorRepository.findByAgricultorId(ID_AGRICULTOR, PAGINA))
        .thenReturn(new PageImpl<>(List.of(), PAGINA, 0));

    PaginaRespuesta<PedidoRecibidoRespuesta> respuesta =
        pedidoConsultaService.recibidos(CORREO, PAGINA);

    assertTrue(respuesta.contenido().isEmpty());
    assertEquals(0, respuesta.totalElementos());
    verifyNoInteractions(envioRepository, detalleLoteRepository);
  }

  @Test
  @DisplayName("Un COMPRADOR no puede consultar pedidos recibidos: RolAgricultorInvalidoException")
  void rechazaComprador() {
    when(usuarioRepository.findByCorreo(CORREO))
        .thenReturn(Optional.of(usuario(TipoUsuario.COMPRADOR)));

    assertThrows(RolAgricultorInvalidoException.class,
        () -> pedidoConsultaService.recibidos(CORREO, PAGINA));

    verifyNoInteractions(pedidoAgricultorRepository, envioRepository, detalleLoteRepository);
  }

  @Test
  @DisplayName("Usuario del token inexistente: AgricultorNoEncontradoException")
  void rechazaUsuarioInexistente() {
    when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.empty());

    assertThrows(AgricultorNoEncontradoException.class,
        () -> pedidoConsultaService.recibidos(CORREO, PAGINA));

    verifyNoInteractions(pedidoAgricultorRepository, envioRepository, detalleLoteRepository);
  }
}
