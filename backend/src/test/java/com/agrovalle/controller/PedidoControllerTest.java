package com.agrovalle.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.agrovalle.dto.request.RealizarPedidoSolicitud;
import com.agrovalle.dto.response.PaginaRespuesta;
import com.agrovalle.dto.response.PedidoRecibidoRespuesta;
import com.agrovalle.dto.response.PedidoRespuesta;
import com.agrovalle.exception.CarritoVacioException;
import com.agrovalle.exception.RolAgricultorInvalidoException;
import com.agrovalle.exception.RolCompradorInvalidoException;
import com.agrovalle.exception.StockInsuficienteException;
import com.agrovalle.service.PedidoConsultaService;
import com.agrovalle.service.PedidoService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(PedidoController.class)
@ActiveProfiles("test")
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("PedidoController - POST /api/v1/pedidos y GET /api/v1/pedidos/recibidos (HU-19)")
class PedidoControllerTest {

  private static final String URL = "/api/v1/pedidos";
  private static final String CORREO = "comprador@agrovalle.com";

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private PedidoService pedidoService;

  @MockitoBean
  private PedidoConsultaService pedidoConsultaService;

  private ResultActions enviar(String cuerpo) throws Exception {
    return mockMvc.perform(post(URL)
        .principal(new UsernamePasswordAuthenticationToken(CORREO, null))
        .contentType(MediaType.APPLICATION_JSON)
        .content(cuerpo));
  }

  private static String cuerpo(String direccion) {
    return "{\"direccionEntrega\": \"" + direccion + "\"}";
  }

  private static PedidoRespuesta respuesta() {
    return new PedidoRespuesta(
        7,
        new BigDecimal("10000.00"),
        new BigDecimal("0.00"),
        new BigDecimal("10000.00"),
        List.of(new PedidoRespuesta.PedidoAgricultorResumen(
            11, 2, "Finca El Paraíso", "PENDIENTE", new BigDecimal("10000.00"))));
  }

  @Test
  @DisplayName("Pedido exitoso: 201 con la orden y los pedidos PENDIENTE; usa el correo del token")
  void creaElPedido() throws Exception {
    when(pedidoService.realizar(eq(CORREO), any(RealizarPedidoSolicitud.class)))
        .thenReturn(respuesta());

    enviar(cuerpo("Calle 5 # 10-20, Cali"))
        .andExpect(status().isCreated())
        .andExpect(header().string("Cache-Control", "no-store"))
        .andExpect(jsonPath("$.idOrden").value(7))
        .andExpect(jsonPath("$.total").value(10000.00))
        .andExpect(jsonPath("$.pedidos[0].estado").value("PENDIENTE"))
        .andExpect(jsonPath("$.pedidos[0].nombreAgricultor").value("Finca El Paraíso"));

    verify(pedidoService).realizar(
        CORREO, new RealizarPedidoSolicitud("Calle 5 # 10-20, Cali"));
  }

  @Test
  @DisplayName("Dirección en blanco: 400 VALIDACION_FALLIDA y no llega al servicio")
  void rechazaDireccionEnBlanco() throws Exception {
    enviar(cuerpo("   "))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("VALIDACION_FALLIDA"));

    verifyNoInteractions(pedidoService);
  }

  @Test
  @DisplayName("Dirección de más de 255 caracteres: 400 VALIDACION_FALLIDA")
  void rechazaDireccionLarga() throws Exception {
    enviar(cuerpo("a".repeat(256)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("VALIDACION_FALLIDA"));

    verifyNoInteractions(pedidoService);
  }

  @Test
  @DisplayName("Dirección ausente: 400 VALIDACION_FALLIDA")
  void rechazaDireccionAusente() throws Exception {
    enviar("{}")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("VALIDACION_FALLIDA"));

    verifyNoInteractions(pedidoService);
  }

  @Test
  @DisplayName("Sin cuerpo: 400 SOLICITUD_ILEGIBLE")
  void rechazaSinCuerpo() throws Exception {
    mockMvc.perform(post(URL)
            .principal(new UsernamePasswordAuthenticationToken(CORREO, null))
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("SOLICITUD_ILEGIBLE"));

    verifyNoInteractions(pedidoService);
  }

  @Test
  @DisplayName("Carrito vacío: 400 CARRITO_VACIO")
  void rechazaCarritoVacio() throws Exception {
    when(pedidoService.realizar(eq(CORREO), any()))
        .thenThrow(new CarritoVacioException("El carrito está vacío."));

    enviar(cuerpo("Calle 5 # 10-20"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("CARRITO_VACIO"));
  }

  @Test
  @DisplayName("Un agricultor no puede comprar: 403 ROL_COMPRADOR_INVALIDO")
  void rechazaAgricultor() throws Exception {
    when(pedidoService.realizar(eq(CORREO), any()))
        .thenThrow(new RolCompradorInvalidoException());

    enviar(cuerpo("Calle 5 # 10-20"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.codigo").value("ROL_COMPRADOR_INVALIDO"));
  }

  @Test
  @DisplayName("Stock insuficiente: 409 STOCK_INSUFICIENTE")
  void rechazaStockInsuficiente() throws Exception {
    when(pedidoService.realizar(eq(CORREO), any()))
        .thenThrow(new StockInsuficienteException("Stock insuficiente para: Tomate."));

    enviar(cuerpo("Calle 5 # 10-20"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.codigo").value("STOCK_INSUFICIENTE"));
  }

  @Test
  @DisplayName("Conflicto de concurrencia: 409 CONFLICTO_CONCURRENCIA")
  void conflictoDeConcurrencia() throws Exception {
    when(pedidoService.realizar(eq(CORREO), any()))
        .thenThrow(new ObjectOptimisticLockingFailureException(Object.class, 1));

    enviar(cuerpo("Calle 5 # 10-20"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.codigo").value("CONFLICTO_CONCURRENCIA"));
  }

  // ---------------------------------------------------------------------
  // GET /api/v1/pedidos/recibidos ("Mis pedidos" del agricultor, T-19.14)
  // ---------------------------------------------------------------------

  private static final String URL_RECIBIDOS = "/api/v1/pedidos/recibidos";

  private ResultActions consultarRecibidos(String parametros) throws Exception {
    return mockMvc.perform(get(URL_RECIBIDOS + parametros)
        .principal(new UsernamePasswordAuthenticationToken(CORREO, null)));
  }

  private static PaginaRespuesta<PedidoRecibidoRespuesta> paginaConUnPedido() {
    PedidoRecibidoRespuesta pedido = new PedidoRecibidoRespuesta(
        11, 7, LocalDateTime.of(2026, 11, 28, 10, 0), "PENDIENTE",
        new BigDecimal("75000.00"), "Calle 5 # 10-20, Cali",
        List.of(new PedidoRecibidoRespuesta.Item(
            3, "Tomate chonto", new BigDecimal("30.00"), new BigDecimal("2500.00"),
            new BigDecimal("75000.00"),
            List.of(new PedidoRecibidoRespuesta.LoteAsignado(
                1, "LOTE-001", "Finca El Paraíso, Dagua", new BigDecimal("30.00"))))));
    return new PaginaRespuesta<>(List.of(pedido), 0, 20, 1, 1);
  }

  private Pageable pageableEnviado() {
    ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
    verify(pedidoConsultaService).recibidos(eq(CORREO), captor.capture());
    return captor.getValue();
  }

  @Test
  @DisplayName("Mis pedidos: 200 con los pedidos y sus lotes; página 0, tamaño 20, más recientes primero")
  void listaLosPedidosRecibidos() throws Exception {
    when(pedidoConsultaService.recibidos(eq(CORREO), any(Pageable.class)))
        .thenReturn(paginaConUnPedido());

    consultarRecibidos("")
        .andExpect(status().isOk())
        .andExpect(header().string("Cache-Control", "no-store"))
        .andExpect(jsonPath("$.totalElementos").value(1))
        .andExpect(jsonPath("$.contenido[0].estado").value("PENDIENTE"))
        .andExpect(jsonPath("$.contenido[0].items[0].lotes[0].codigoLote").value("LOTE-001"))
        .andExpect(jsonPath("$.contenido[0].items[0].lotes[0].ubicacionLote")
            .value("Finca El Paraíso, Dagua"));

    Pageable pageable = pageableEnviado();
    assertEquals(0, pageable.getPageNumber());
    assertEquals(20, pageable.getPageSize());
    assertEquals(Sort.by(Sort.Order.desc("fechaCreacion"), Sort.Order.desc("id")),
        pageable.getSort());
  }

  @Test
  @DisplayName("Mis pedidos: acota la página (>= 0) y el tamaño (entre 1 y 100)")
  void acotaPaginaYTamano() throws Exception {
    when(pedidoConsultaService.recibidos(eq(CORREO), any(Pageable.class)))
        .thenReturn(paginaConUnPedido());

    consultarRecibidos("?pagina=-3&tamano=1000").andExpect(status().isOk());

    Pageable pageable = pageableEnviado();
    assertEquals(0, pageable.getPageNumber());
    assertEquals(100, pageable.getPageSize());
  }

  @Test
  @DisplayName("Mis pedidos: un tamaño de 0 se sube a 1")
  void tamanoMinimo() throws Exception {
    when(pedidoConsultaService.recibidos(eq(CORREO), any(Pageable.class)))
        .thenReturn(paginaConUnPedido());

    consultarRecibidos("?tamano=0").andExpect(status().isOk());

    assertEquals(1, pageableEnviado().getPageSize());
  }

  @Test
  @DisplayName("Mis pedidos: el cliente no puede cambiar el orden con ?sort=")
  void ignoraElOrdenDelCliente() throws Exception {
    when(pedidoConsultaService.recibidos(eq(CORREO), any(Pageable.class)))
        .thenReturn(paginaConUnPedido());

    consultarRecibidos("?sort=agricultor.contrasenaHash,asc").andExpect(status().isOk());

    assertEquals(Sort.by(Sort.Order.desc("fechaCreacion"), Sort.Order.desc("id")),
        pageableEnviado().getSort());
  }

  @Test
  @DisplayName("Mis pedidos: un comprador recibe 403 ROL_AGRICULTOR_INVALIDO")
  void recibidosRechazaComprador() throws Exception {
    when(pedidoConsultaService.recibidos(eq(CORREO), any(Pageable.class)))
        .thenThrow(new RolAgricultorInvalidoException("Solo el agricultor puede consultar."));

    consultarRecibidos("")
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.codigo").value("ROL_AGRICULTOR_INVALIDO"));
  }

  @Test
  @DisplayName("Mis pedidos: un parámetro no numérico responde 400 PARAMETRO_INVALIDO")
  void recibidosRechazaParametroInvalido() throws Exception {
    consultarRecibidos("?pagina=abc")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("PARAMETRO_INVALIDO"));

    verifyNoInteractions(pedidoConsultaService);
  }
}
