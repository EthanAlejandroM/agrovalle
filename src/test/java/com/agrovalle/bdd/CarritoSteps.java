package com.agrovalle.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import com.agrovalle.entity.CategoriaProductoFabrica;
import com.agrovalle.enums.UnidadMedida;
import com.agrovalle.repository.CategoriaProductoRepository;
import com.agrovalle.repository.ProductoRepository;
import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Pasos de HU-18 (carrito de compras): modificar la cantidad, eliminar y
 * recalcular subtotal, IVA y total. Recorren la API real con MockMvc: registro
 * e inicio de sesión de un agricultor y un comprador, publicación de productos
 * (POST /api/v1/productos), armado del carrito (POST /api/v1/carrito/items) y
 * las operaciones PUT/DELETE/GET de /api/v1/carrito, sobre H2 en memoria.
 *
 * <p>Los textos de los pasos son propios de esta clase para no duplicar las
 * definiciones de PublicacionProductoSteps y ControlInventarioSteps (Cucumber
 * falla si dos pasos tienen el mismo texto). Los importes se expresan en
 * enteros porque el analizador de números de Cucumber depende del idioma del
 * feature; los redondeos con decimales los cubre CarritoServiceTest.
 */
public class CarritoSteps {

  private static final String URL_REGISTRO = "/api/v1/auth/register";
  private static final String URL_LOGIN = "/api/v1/auth/login";
  private static final String URL_PRODUCTOS = "/api/v1/productos";
  private static final String URL_CARRITO = "/api/v1/carrito";
  private static final String CONTRASENA = "AgroValle123!";
  private static final int ID_CATEGORIA_HORTALIZAS = 1;
  private static final String TOKEN_INVALIDO = "token.jwt.invalido";

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private CategoriaProductoRepository categoriaProductoRepository;

  @Autowired
  private ProductoRepository productoRepository;

  private final Map<String, Integer> idsProducto = new HashMap<>();
  private final Map<String, Integer> precios = new HashMap<>();
  // Estado del carrito tras el Antecedentes (y los Dado del escenario). Sirve
  // para comprobar que una petición rechazada no lo modificó.
  private final Map<String, Integer> cantidadesIniciales = new LinkedHashMap<>();
  private Integer agricultorId;
  private String tokenAgricultor;
  private String tokenComprador;
  // Token con el que se envían las peticiones del Cuando (por defecto, el del comprador).
  private String tokenPeticiones;
  private MvcResult resultado;

  // ---------------------------------------------------------------- Dado

  @Dado("que existe la categoría de producto {string} con identificador {int}")
  public void existeCategoriaConIdentificador(String nombre, int idCategoria) {
    categoriaProductoRepository.save(CategoriaProductoFabrica.crear(
        idCategoria, nombre, "Categoría de pruebas BDD"));
  }

  @Dado("que existe un agricultor que publica productos")
  public void agricultorQuePublica() throws Exception {
    String correo = "agricultor.carrito@agrovalle.test";
    agricultorId = registrarUsuario("AGRICULTOR", "903000001", correo);
    tokenAgricultor = iniciarSesion(correo);
  }

  @Dado("que existe un comprador con sesión iniciada")
  public void compradorConSesion() throws Exception {
    String correo = "comprador.carrito@agrovalle.test";
    registrarUsuario("COMPRADOR", "903000002", correo);
    tokenComprador = iniciarSesion(correo);
    tokenPeticiones = tokenComprador;
  }

  @Dado("que el agricultor tiene publicado el producto {string} "
      + "con precio {int} por {word} y stock de {int}")
  public void productoPublicado(String nombre, int precio, String unidad, int stock)
      throws Exception {
    publicarProducto(nombre, ID_CATEGORIA_HORTALIZAS, precio, unidad, stock);
  }

  @Dado("que el agricultor tiene publicado el producto {string} de la categoría {int} "
      + "con precio {int} por {word} y stock de {int}")
  public void productoPublicadoEnCategoria(
      String nombre, int idCategoria, int precio, String unidad, int stock) throws Exception {
    publicarProducto(nombre, idCategoria, precio, unidad, stock);
  }

  @Dado("que el comprador tiene en su carrito el producto {string} con cantidad {int}")
  public void productoEnElCarrito(String nombre, int cantidad) throws Exception {
    String cuerpo = "{\"idProducto\": %d, \"cantidad\": %d}"
        .formatted(idProducto(nombre), cantidad);

    MockHttpServletRequestBuilder peticion = post(URL_CARRITO + "/items")
        .contentType(MediaType.APPLICATION_JSON)
        .content(cuerpo);
    conToken(peticion, tokenComprador);
    MvcResult respuesta = mockMvc.perform(peticion).andReturn();
    exigirEstado(respuesta, 200, "agregar " + nombre + " al carrito");

    cantidadesIniciales.put(nombre, cantidad);
  }

  @Dado("que el cliente envía las peticiones del carrito sin sesión iniciada")
  public void peticionesSinSesion() {
    tokenPeticiones = null;
  }

  @Dado("que el cliente envía las peticiones del carrito con un token JWT inválido")
  public void peticionesConTokenInvalido() {
    tokenPeticiones = TOKEN_INVALIDO;
  }

  @Dado("que el cliente envía las peticiones del carrito con la sesión del agricultor")
  public void peticionesConSesionDelAgricultor() {
    tokenPeticiones = tokenAgricultor;
  }

  // -------------------------------------------------------------- Cuando

  @Cuando("el cliente modifica la cantidad de {string} a {int}")
  public void modificarCantidad(String nombre, int cantidad) throws Exception {
    enviar(put(URL_CARRITO + "/items/" + idProducto(nombre))
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"cantidad\": %d}".formatted(cantidad)));
  }

  @Cuando("el cliente elimina {string} del carrito")
  public void eliminarProducto(String nombre) throws Exception {
    enviar(delete(URL_CARRITO + "/items/" + idProducto(nombre)));
  }

  @Cuando("el cliente vacía el carrito")
  public void vaciarCarrito() throws Exception {
    enviar(delete(URL_CARRITO));
  }

  // ----------------------------------------------------------- Entonces

  @Entonces("la API del carrito responde con estado HTTP {int}")
  public void comprobarEstado(int codigo) throws Exception {
    assertEquals(codigo, resultado.getResponse().getStatus(),
        "Cuerpo de la respuesta: " + cuerpoRespuesta());
  }

  @Entonces("la API del carrito informa el código de error {string}")
  public void comprobarCodigoError(String codigoEsperado) throws Exception {
    String codigo = JsonPath.read(cuerpoRespuesta(), "$.codigo");

    assertEquals(codigoEsperado, codigo);
  }

  @Entonces("la línea de {string} queda con cantidad {int} y subtotal {int}")
  public void comprobarLinea(String nombre, int cantidad, int subtotal) throws Exception {
    String json = cuerpoRespuesta();

    assertDecimal(cantidad, decimalDeLinea(json, nombre, "cantidad"),
        "Cantidad de " + nombre);
    assertDecimal(subtotal, decimalDeLinea(json, nombre, "subtotal"),
        "Subtotal de " + nombre);
  }

  @Entonces("la línea de {string} tiene IVA {int}")
  public void comprobarIvaDeLinea(String nombre, int iva) throws Exception {
    assertDecimal(iva, decimalDeLinea(cuerpoRespuesta(), nombre, "iva"),
        "IVA de " + nombre);
  }

  @Entonces("el carrito tiene {int} producto(s)")
  public void comprobarNumeroDeProductos(int cantidad) throws Exception {
    List<Object> items = JsonPath.read(cuerpoRespuesta(), "$.items");

    assertEquals(cantidad, items.size(), "Productos en el carrito");
  }

  @Entonces("el carrito ya no contiene {string}")
  public void comprobarProductoAusente(String nombre) throws Exception {
    List<Object> lineas = JsonPath.read(cuerpoRespuesta(), filtroDeLinea(nombre));

    assertTrue(lineas.isEmpty(), "El carrito todavía contiene " + nombre + ".");
  }

  @Entonces("el subtotal del carrito es {int}")
  public void comprobarSubtotal(int subtotal) throws Exception {
    assertDecimal(subtotal, decimal(cuerpoRespuesta(), "$.subtotal"), "Subtotal del carrito");
  }

  @Entonces("el IVA del carrito es {int}")
  public void comprobarIva(int iva) throws Exception {
    assertDecimal(iva, decimal(cuerpoRespuesta(), "$.iva"), "IVA del carrito");
  }

  @Entonces("el total del carrito es {int}")
  public void comprobarTotal(int total) throws Exception {
    assertDecimal(total, decimal(cuerpoRespuesta(), "$.total"), "Total del carrito");
  }

  @Entonces("al consultar de nuevo el carrito, {string} tiene cantidad {int}")
  public void comprobarCantidadPersistida(String nombre, int cantidad) throws Exception {
    String json = consultarCarritoDelComprador();

    assertDecimal(cantidad, decimalDeLinea(json, nombre, "cantidad"),
        "Cantidad guardada de " + nombre);
  }

  @Entonces("el carrito del comprador queda sin cambios")
  public void comprobarCarritoSinCambios() throws Exception {
    String json = consultarCarritoDelComprador();
    List<Object> items = JsonPath.read(json, "$.items");

    assertEquals(cantidadesIniciales.size(), items.size(),
        "El número de productos del carrito cambió.");
    for (Map.Entry<String, Integer> inicial : cantidadesIniciales.entrySet()) {
      assertDecimal(inicial.getValue(),
          decimalDeLinea(json, inicial.getKey(), "cantidad"),
          "La cantidad de " + inicial.getKey() + " cambió");
    }
    assertDecimal(subtotalInicial(), decimal(json, "$.subtotal"),
        "El subtotal del carrito cambió");
  }

  @Entonces("el producto {string} sigue publicado en el catálogo")
  public void comprobarProductoPublicado(String nombre) {
    assertTrue(productoRepository.findById(idProducto(nombre)).isPresent(),
        "El producto " + nombre + " ya no existe.");
  }

  // ------------------------------------------------------------ Auxiliares

  private Integer registrarUsuario(String rol, String documento, String correo)
      throws Exception {
    String cuerpo = """
        {
        "nombre": "Usuario BDD %s",
        "ubicacionValle": "Dagua",
        "tipoDocumento": "CC",
        "documento": "%s",
        "telefono": "3001234567",
        "correo": "%s",
        "contrasena": "%s",
        "rol": "%s"
        }
        """.formatted(rol, documento, correo, CONTRASENA, rol);

    MvcResult registro = mockMvc.perform(post(URL_REGISTRO)
        .contentType(MediaType.APPLICATION_JSON)
        .content(cuerpo))
        .andReturn();
    exigirEstado(registro, 201, "registrar al usuario");

    return JsonPath.read(registro.getResponse().getContentAsString(), "$.id");
  }

  private String iniciarSesion(String correo) throws Exception {
    String cuerpo = """
        {
        "correo": "%s",
        "contrasena": "%s"
        }
        """.formatted(correo, CONTRASENA);

    MvcResult login = mockMvc.perform(post(URL_LOGIN)
        .contentType(MediaType.APPLICATION_JSON)
        .content(cuerpo))
        .andReturn();
    exigirEstado(login, 200, "iniciar sesión");

    return JsonPath.read(login.getResponse().getContentAsString(), "$.accessToken");
  }

  private void publicarProducto(
      String nombre, int idCategoria, int precio, String unidad, int stock) throws Exception {
    String cuerpo = """
        {
        "categoriaId": %d,
        "agricultorId": %d,
        "nombre": "%s",
        "tipoProducto": "Hortaliza",
        "unidadMedida": "%s",
        "precio": %d,
        "imagen": "https://ejemplo.com/producto.jpg",
        "fechaCosecha": "%s",
        "cantidadProducida": %d,
        "cantidadDisponible": %d,
        "ubicacionLote": "Finca El Paraíso, Dagua"
        }
        """.formatted(idCategoria, agricultorId, nombre,
        UnidadMedida.valueOf(unidad.toUpperCase(Locale.ROOT)).name(),
        precio, LocalDate.now().minusDays(1), stock, stock);

    MockHttpServletRequestBuilder peticion = post(URL_PRODUCTOS)
        .contentType(MediaType.APPLICATION_JSON)
        .content(cuerpo);
    conToken(peticion, tokenAgricultor);
    MvcResult publicacion = mockMvc.perform(peticion).andReturn();
    exigirEstado(publicacion, 201, "publicar el producto " + nombre);

    Integer idProducto = JsonPath.read(
        publicacion.getResponse().getContentAsString(), "$.idProducto");
    idsProducto.put(nombre, idProducto);
    precios.put(nombre, precio);
  }

  private void enviar(MockHttpServletRequestBuilder peticion) throws Exception {
    conToken(peticion, tokenPeticiones);
    resultado = mockMvc.perform(peticion).andReturn();
  }

  private void conToken(MockHttpServletRequestBuilder peticion, String token) {
    if (token != null) {
      peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
  }

  /** GET del carrito con la sesión del comprador, sin importar el token del Cuando. */
  private String consultarCarritoDelComprador() throws Exception {
    MockHttpServletRequestBuilder peticion = get(URL_CARRITO);
    conToken(peticion, tokenComprador);
    MvcResult consulta = mockMvc.perform(peticion).andReturn();
    exigirEstado(consulta, 200, "consultar el carrito");

    return consulta.getResponse().getContentAsString();
  }

  private String cuerpoRespuesta() throws Exception {
    return resultado.getResponse().getContentAsString();
  }

  private String filtroDeLinea(String nombre) {
    return "$.items[?(@.nombre == '" + nombre + "')]";
  }

  private BigDecimal decimal(String json, String ruta) {
    Object valor = JsonPath.read(json, ruta);
    return new BigDecimal(valor.toString());
  }

  private BigDecimal decimalDeLinea(String json, String nombre, String campo) {
    List<Object> valores = JsonPath.read(json, filtroDeLinea(nombre) + "." + campo);
    if (valores.isEmpty()) {
      throw new AssertionError("El carrito no contiene el producto " + nombre + ".");
    }
    return new BigDecimal(valores.get(0).toString());
  }

  private int subtotalInicial() {
    int subtotal = 0;
    for (Map.Entry<String, Integer> inicial : cantidadesIniciales.entrySet()) {
      subtotal += precios.get(inicial.getKey()) * inicial.getValue();
    }
    return subtotal;
  }

  private void assertDecimal(int esperado, BigDecimal real, String detalle) {
    assertEquals(0, new BigDecimal(esperado).compareTo(real),
        detalle + ": esperado " + esperado + " pero fue " + real);
  }

  private int idProducto(String nombre) {
    Integer id = idsProducto.get(nombre);
    if (id == null) {
      throw new IllegalStateException("No se publicó el producto " + nombre + ".");
    }
    return id;
  }

  private void exigirEstado(MvcResult respuesta, int esperado, String accion) throws Exception {
    if (respuesta.getResponse().getStatus() != esperado) {
      throw new IllegalStateException("No se pudo " + accion + ". Estado "
          + respuesta.getResponse().getStatus() + ": "
          + respuesta.getResponse().getContentAsString());
    }
  }
}
