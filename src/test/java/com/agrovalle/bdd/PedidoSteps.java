package com.agrovalle.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.agrovalle.enums.EstadoLote;
import com.agrovalle.enums.EstadoPedido;
import com.agrovalle.service.PedidoEstadoService;
import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Pasos de HU-19 (realizar pedido y "Mis pedidos"). Recorren la API real con
 * MockMvc sobre H2 en memoria: registro, inicio de sesión, publicación del
 * producto, carrito y POST /api/v1/pedidos. El pago (HU-07) aún no existe, así
 * que "se aprueba / se rechaza el pago" llaman directamente a
 * PedidoEstadoService.confirmarPago y liberarReserva, que es lo que HU-07 usará.
 *
 * La categoría ("que existe la categoría de producto") se reutiliza de
 * PublicacionProductoSteps. Las frases de estos pasos son propias para no
 * chocar con las de otras historias (Cucumber falla si dos pasos coinciden).
 */
public class PedidoSteps {

  private static final String URL_REGISTRO = "/api/v1/auth/register";
  private static final String URL_LOGIN = "/api/v1/auth/login";
  private static final String URL_PRODUCTOS = "/api/v1/productos";
  private static final String URL_CARRITO = "/api/v1/carrito";
  private static final String URL_CARRITO_ITEMS = "/api/v1/carrito/items";
  private static final String URL_PEDIDOS = "/api/v1/pedidos";
  private static final String URL_RECIBIDOS = "/api/v1/pedidos/recibidos";
  private static final String CONTRASENA = "AgroValle123!";
  private static final int ID_CATEGORIA = 1;

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private EntityManager entityManager;

  @Autowired
  private PedidoEstadoService pedidoEstadoService;

  private final Map<String, Sesion> sesiones = new HashMap<>();
  private final Map<String, Integer> idsProducto = new HashMap<>();
  private int secuencia;
  private Integer idOrden;
  private MvcResult resultado;

  /** Usuario registrado que ya inició sesión. */
  private record Sesion(Integer id, String token) {

  }

  // ---------------------------------------------------------------- Dado

  @Dado("que existe el agricultor {string} con el producto {string} "
      + "a {int} pesos y {int} unidades disponibles")
  public void agricultorConProducto(
      String agricultor, String producto, int precio, int unidades) throws Exception {

    Sesion sesion = registrarYAutenticar("AGRICULTOR", agricultor);

    String cuerpo = """
        {
        "categoriaId": %d,
        "agricultorId": %d,
        "nombre": "%s",
        "tipoProducto": "Hortaliza",
        "unidadMedida": "KILOGRAMO",
        "precio": %d,
        "imagen": "https://ejemplo.com/producto.jpg",
        "fechaCosecha": "%s",
        "cantidadProducida": %d,
        "cantidadDisponible": %d,
        "ubicacionLote": "Finca %s, Dagua"
        }
        """.formatted(ID_CATEGORIA, sesion.id(), producto, precio,
        LocalDate.now().minusDays(1), unidades, unidades, agricultor);

    MvcResult publicacion = mockMvc.perform(conToken(
        post(URL_PRODUCTOS).contentType(MediaType.APPLICATION_JSON).content(cuerpo),
        sesion.token())).andReturn();
    exigirEstado(publicacion, 201, "publicar el producto " + producto);

    idsProducto.put(producto, JsonPath.read(
        publicacion.getResponse().getContentAsString(), "$.idProducto"));
  }

  @Dado("que existe el comprador {string} con sesión iniciada")
  public void compradorConSesion(String comprador) throws Exception {
    registrarYAutenticar("COMPRADOR", comprador);
  }

  @Dado("que {string} tiene en su carrito {int} unidades de {string}")
  public void agregarAlCarrito(String comprador, int cantidad, String producto)
      throws Exception {

    String cuerpo = "{\"idProducto\": %d, \"cantidad\": %d}"
        .formatted(idProducto(producto), cantidad);

    MvcResult respuesta = mockMvc.perform(conToken(
        post(URL_CARRITO_ITEMS).contentType(MediaType.APPLICATION_JSON).content(cuerpo),
        sesion(comprador).token())).andReturn();
    exigirEstado(respuesta, 200, "agregar " + producto + " al carrito de " + comprador);
  }

  // -------------------------------------------------------------- Cuando

  @Cuando("{string} realiza el pedido con la dirección {string}")
  public void realizarPedido(String usuario, String direccion) throws Exception {
    enviarPedido(sesion(usuario).token(), direccion);
  }
  
  @Dado("que {string} realiza el pedido con la dirección {string}")
  public void realizarPedidoDado(String usuario, String direccion) throws Exception {
      enviarPedido(sesion(usuario).token(), direccion);
  }

  @Cuando("el agricultor {string} intenta realizar un pedido con la dirección {string}")
  public void agricultorIntentaPedir(String agricultor, String direccion) throws Exception {
    enviarPedido(sesion(agricultor).token(), direccion);
  }

  @Cuando("un visitante sin sesión intenta realizar un pedido con la dirección {string}")
  public void visitanteIntentaPedir(String direccion) throws Exception {
    enviarPedido(null, direccion);
  }

  @Cuando("se aprueba el pago de la orden por su monto total")
  public void aprobarPago() {
    BigDecimal total = entityManager.createQuery(
        "select o.total from OrdenCompra o where o.id = :id", BigDecimal.class)
        .setParameter("id", idOrdenCreada())
        .getSingleResult();

    pedidoEstadoService.confirmarPago(idOrdenCreada(), total);
  }

  @Cuando("se rechaza el pago de la orden")
  public void rechazarPago() {
    pedidoEstadoService.liberarReserva(idOrdenCreada());
  }

  @Cuando("{string} consulta sus pedidos recibidos")
  public void consultarRecibidos(String usuario) throws Exception {
    resultado = mockMvc.perform(conToken(get(URL_RECIBIDOS), sesion(usuario).token()))
        .andReturn();
  }

  // ----------------------------------------------------------- Entonces

  @Entonces("la respuesta del pedido es HTTP {int}")
  public void comprobarEstado(int codigo) throws Exception {
    assertEquals(codigo, resultado.getResponse().getStatus(),
        "Cuerpo de la respuesta: " + resultado.getResponse().getContentAsString());
  }

  @Entonces("la respuesta del pedido informa el error {string}")
  public void comprobarCodigoError(String esperado) throws Exception {
    String codigo = JsonPath.read(resultado.getResponse().getContentAsString(), "$.codigo");

    assertEquals(esperado, codigo);
  }

  @Entonces("la orden tiene un pedido en estado {string} para el agricultor {string}")
  public void comprobarEstadoDelPedido(String estado, String agricultor) {
    EstadoPedido real = entityManager.createQuery(
        "select p.estadoPedido from PedidoAgricultor p "
            + "where p.orden.id = :orden and p.agricultor.id = :agricultor",
        EstadoPedido.class)
        .setParameter("orden", idOrdenCreada())
        .setParameter("agricultor", sesion(agricultor).id())
        .getSingleResult();

    assertEquals(EstadoPedido.valueOf(estado), real);
  }

  @Entonces("el total de la orden es {int} pesos")
  public void comprobarTotal(int total) {
    BigDecimal real = entityManager.createQuery(
        "select o.total from OrdenCompra o where o.id = :id", BigDecimal.class)
        .setParameter("id", idOrdenCreada())
        .getSingleResult();

    assertEquals(0, new BigDecimal(total).compareTo(real), "Total guardado: " + real);
  }

  @Entonces("el stock del producto {string} es de {int} unidades")
  public void comprobarStock(String producto, int unidades) {
    BigDecimal real = entityManager.createQuery(
        "select sum(l.cantidadDisponible) from LoteProduccion l "
            + "where l.producto.idProducto = :id", BigDecimal.class)
        .setParameter("id", idProducto(producto))
        .getSingleResult();

    assertEquals(0, new BigDecimal(unidades).compareTo(real), "Stock guardado: " + real);
  }

  @Entonces("el producto {string} tiene {int} unidades reservadas en lotes")
  public void comprobarReservaPorLote(String producto, int unidades) {
    BigDecimal real = entityManager.createQuery(
        "select sum(dl.cantidadAsignada) from DetalleLote dl "
            + "where dl.detalleCompra.producto.idProducto = :id", BigDecimal.class)
        .setParameter("id", idProducto(producto))
        .getSingleResult();

    assertNotNull(real, "No hay asignaciones de lote para " + producto);
    assertEquals(0, new BigDecimal(unidades).compareTo(real), "Reservado: " + real);
  }

  @Entonces("el envío del pedido guarda la dirección {string}")
  public void comprobarEnvio(String direccion) {
    Long envios = entityManager.createQuery(
        "select count(e) from Envio e "
            + "where e.pedido.orden.id = :orden and e.direccionEntrega = :direccion",
        Long.class)
        .setParameter("orden", idOrdenCreada())
        .setParameter("direccion", direccion)
        .getSingleResult();

    assertEquals(1L, envios);
  }

  @Entonces("el estado de trazabilidad del producto {string} es {string}")
  public void comprobarTrazabilidad(String producto, String estado) {
    EstadoLote ultimo = entityManager.createQuery(
        "select e.estadoLote from EstadoTrazabilidad e "
            + "where e.lote.producto.idProducto = :id "
            + "order by e.fechaHora desc, e.idEstadoTrazabilidad desc",
        EstadoLote.class)
        .setParameter("id", idProducto(producto))
        .setMaxResults(1)
        .getSingleResult();

    assertEquals(EstadoLote.valueOf(estado), ultimo);
  }

  @Entonces("el carrito de {string} queda vacío")
  public void comprobarCarritoVacio(String comprador) throws Exception {
    List<?> items = JsonPath.read(consultarCarrito(comprador), "$.items");

    assertEquals(0, items.size(), "El carrito debía quedar vacío.");
  }

  @Entonces("el carrito de {string} conserva {int} unidades de {string}")
  public void comprobarCarritoConserva(String comprador, int unidades, String producto)
      throws Exception {
    List<Object> cantidades = JsonPath.read(consultarCarrito(comprador),
        "$.items[?(@.idProducto == " + idProducto(producto) + ")].cantidad");

    assertEquals(1, cantidades.size(), "El producto no está en el carrito.");
    assertEquals(0, new BigDecimal(unidades)
        .compareTo(new BigDecimal(String.valueOf(cantidades.get(0)))));
  }

  @Entonces("el total de órdenes registradas es {int}")
  public void comprobarOrdenes(int cantidad) {
    Long ordenes = entityManager.createQuery(
        "select count(o) from OrdenCompra o", Long.class).getSingleResult();

    assertEquals((long) cantidad, ordenes);
  }

  @Entonces("la lista de pedidos recibidos tiene {int} pedido(s)")
  public void comprobarCantidadRecibidos(int cantidad) throws Exception {
    Integer real = JsonPath.read(
        resultado.getResponse().getContentAsString(), "$.contenido.length()");

    assertEquals(cantidad, real);
  }

  @Entonces("el pedido recibido está en estado {string}")
  public void comprobarEstadoRecibido(String estado) throws Exception {
    String real = JsonPath.read(
        resultado.getResponse().getContentAsString(), "$.contenido[0].estado");

    assertEquals(estado, real);
  }

  @Entonces("el pedido recibido incluye {int} producto(s)")
  public void comprobarProductosRecibidos(int cantidad) throws Exception {
    Integer real = JsonPath.read(
        resultado.getResponse().getContentAsString(), "$.contenido[0].items.length()");

    assertEquals(cantidad, real);
  }

  @Entonces("el pedido recibido muestra {int} unidades de {string} "
      + "asignadas a un lote con código y ubicación")
  public void comprobarLoteRecibido(int unidades, String producto) throws Exception {
    String cuerpo = resultado.getResponse().getContentAsString();

    assertEquals(producto, JsonPath.read(cuerpo, "$.contenido[0].items[0].nombreProducto"));

    Object cantidad = JsonPath.read(cuerpo, "$.contenido[0].items[0].lotes[0].cantidad");
    assertEquals(0, new BigDecimal(unidades).compareTo(new BigDecimal(String.valueOf(cantidad))));

    String codigo = JsonPath.read(cuerpo, "$.contenido[0].items[0].lotes[0].codigoLote");
    String ubicacion = JsonPath.read(cuerpo, "$.contenido[0].items[0].lotes[0].ubicacionLote");
    assertFalse(codigo == null || codigo.isBlank(), "El lote debe traer su código.");
    assertFalse(ubicacion == null || ubicacion.isBlank(), "El lote debe traer su ubicación.");
  }

  // ------------------------------------------------------------ Auxiliares

  private Sesion registrarYAutenticar(String rol, String nombre) throws Exception {
    secuencia++;
    String documento = "903%06d".formatted(secuencia);
    String correo = "usuario%d.pedidos@agrovalle.test".formatted(secuencia);

    String registro = """
        {
        "nombre": "%s",
        "ubicacionValle": "Dagua",
        "tipoDocumento": "CC",
        "documento": "%s",
        "telefono": "3001234567",
        "correo": "%s",
        "contrasena": "%s",
        "rol": "%s"
        }
        """.formatted(nombre, documento, correo, CONTRASENA, rol);

    MvcResult respuestaRegistro = mockMvc.perform(post(URL_REGISTRO)
        .contentType(MediaType.APPLICATION_JSON)
        .content(registro)).andReturn();
    exigirEstado(respuestaRegistro, 201, "registrar a " + nombre);
    Integer id = JsonPath.read(
        respuestaRegistro.getResponse().getContentAsString(), "$.id");

    String login = "{\"correo\": \"%s\", \"contrasena\": \"%s\"}"
        .formatted(correo, CONTRASENA);
    MvcResult respuestaLogin = mockMvc.perform(post(URL_LOGIN)
        .contentType(MediaType.APPLICATION_JSON)
        .content(login)).andReturn();
    exigirEstado(respuestaLogin, 200, "iniciar sesión como " + nombre);
    String token = JsonPath.read(
        respuestaLogin.getResponse().getContentAsString(), "$.accessToken");

    Sesion sesion = new Sesion(id, token);
    sesiones.put(nombre, sesion);
    return sesion;
  }

  private void enviarPedido(String token, String direccion) throws Exception {
    String cuerpo = "{\"direccionEntrega\": \"%s\"}".formatted(direccion);

    resultado = mockMvc.perform(conToken(
        post(URL_PEDIDOS).contentType(MediaType.APPLICATION_JSON).content(cuerpo),
        token)).andReturn();

    if (resultado.getResponse().getStatus() == 201) {
      idOrden = JsonPath.read(resultado.getResponse().getContentAsString(), "$.idOrden");
    }
  }

  private String consultarCarrito(String comprador) throws Exception {
    MvcResult carrito = mockMvc.perform(conToken(get(URL_CARRITO), sesion(comprador).token()))
        .andReturn();
    exigirEstado(carrito, 200, "consultar el carrito de " + comprador);
    return carrito.getResponse().getContentAsString();
  }

  private MockHttpServletRequestBuilder conToken(
      MockHttpServletRequestBuilder peticion, String token) {
    if (token != null) {
      peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
    return peticion;
  }

  private Sesion sesion(String nombre) {
    Sesion sesion = sesiones.get(nombre);
    if (sesion == null) {
      throw new IllegalStateException("No hay una sesión iniciada para " + nombre + ".");
    }
    return sesion;
  }

  private int idProducto(String nombre) {
    Integer id = idsProducto.get(nombre);
    if (id == null) {
      throw new IllegalStateException("No se publicó el producto " + nombre + ".");
    }
    return id;
  }

  private Integer idOrdenCreada() {
    if (idOrden == null) {
      throw new IllegalStateException("Ningún pedido de este escenario creó una orden.");
    }
    return idOrden;
  }

  private void exigirEstado(MvcResult respuesta, int esperado, String accion) throws Exception {
    if (respuesta.getResponse().getStatus() != esperado) {
      throw new IllegalStateException("No se pudo " + accion + ". Estado "
          + respuesta.getResponse().getStatus() + ": "
          + respuesta.getResponse().getContentAsString());
    }
  }
}
