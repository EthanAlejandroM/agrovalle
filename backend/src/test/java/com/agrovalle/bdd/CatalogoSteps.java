package com.agrovalle.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.agrovalle.entity.LoteProduccion;
import com.agrovalle.repository.LoteProduccionRepository;
import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Pasos de HU-20 (catálogo de productos). Recorren la API real con MockMvc y
 * la cadena JWT de BddSecurityConfig: registro e inicio de sesión de
 * agricultores y de un comprador, publicación de productos (POST
 * /api/v1/productos), cambios de stock del lote (PATCH de HU-13) y consulta
 * del catálogo (GET /api/v1/catalogo), sobre H2 en memoria.
 *
 * <p>Los textos de los pasos son propios de esta clase para no chocar con los
 * de otras clases (Cucumber falla si dos pasos tienen el mismo texto). Reutiliza
 * de CarritoSteps el paso que crea la categoría con un identificador fijo.
 */
public class CatalogoSteps {

  private static final String URL_REGISTRO = "/api/v1/auth/register";
  private static final String URL_LOGIN = "/api/v1/auth/login";
  private static final String URL_PRODUCTOS = "/api/v1/productos";
  private static final String URL_CATALOGO = "/api/v1/catalogo";
  private static final String URL_CARRITO = "/api/v1/carrito/items";
  private static final String CONTRASENA = "AgroValle123!";
  private static final Set<String> CAMPOS_SENSIBLES =
      Set.of("correo", "documento", "telefono", "contrasena", "contrasenaHash", "agricultor");

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private LoteProduccionRepository loteProduccionRepository;

  private final Map<String, Sesion> agricultores = new HashMap<>();
  private final Map<String, Integer> idsProducto = new HashMap<>();
  private final Map<String, Integer> idsLote = new HashMap<>();
  private Sesion comprador;
  private int consecutivo;
  private MvcResult resultado;

  // ---------------------------------------------------------------- Dado

  @Dado("que el agricultor {string} de {string} publica {string} en la categoría {int} "
      + "con precio {int} y {int} unidades disponibles")
  public void agricultorPublica(
      String agricultor, String municipio, String producto, int idCategoria, int precio,
      int cantidad) throws Exception {

    Sesion sesion = agricultores.get(agricultor);
    if (sesion == null) {
      sesion = registrarEIniciarSesion(agricultor, municipio, "AGRICULTOR");
      agricultores.put(agricultor, sesion);
    }

    String cuerpo = """
        {
        "categoriaId": %d,
        "agricultorId": %d,
        "nombre": "%s",
        "tipoProducto": "Agrícola",
        "unidadMedida": "KILOGRAMO",
        "precio": %d,
        "imagen": "https://ejemplo.com/producto.jpg",
        "fechaCosecha": "%s",
        "cantidadProducida": %d,
        "cantidadDisponible": %d,
        "ubicacionLote": "Finca, %s"
        }
        """.formatted(idCategoria, sesion.id(), producto, precio,
        LocalDate.now().minusDays(1), cantidad, cantidad, municipio);

    MvcResult publicacion = mockMvc.perform(conToken(post(URL_PRODUCTOS)
            .contentType(MediaType.APPLICATION_JSON)
            .content(cuerpo), sesion.token()))
        .andReturn();
    exigirEstado(publicacion, 201, "publicar el producto " + producto);

    idsProducto.put(producto,
        JsonPath.read(publicacion.getResponse().getContentAsString(), "$.idProducto"));
    // La respuesta solo trae idProducto; el lote recién creado es el de id mayor.
    idsLote.put(producto, loteProduccionRepository.findAll().stream()
        .map(LoteProduccion::getIdLote)
        .max(Integer::compare)
        .orElseThrow(() -> new IllegalStateException("No se creó el lote inicial.")));
  }

  @Dado("que existe un comprador que navega el catálogo")
  public void compradorQueNavega() throws Exception {
    comprador = registrarEIniciarSesion("Comprador BDD catálogo", "Palmira", "COMPRADOR");
  }

  @Dado("que el agricultor {string} deja el lote de {string} en {int} unidades")
  public void agricultorActualizaLote(String agricultor, String producto, int cantidad)
      throws Exception {

    MvcResult actualizacion = mockMvc.perform(conToken(
            patch(URL_PRODUCTOS + "/" + idDe(idsProducto, producto)
                + "/lotes/" + idDe(idsLote, producto))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"cantidadDisponible\": %d}".formatted(cantidad)),
            sesionDe(agricultor).token()))
        .andReturn();
    exigirEstado(actualizacion, 200, "actualizar el lote de " + producto);
  }

  // -------------------------------------------------------------- Cuando

  @Cuando("el comprador consulta el catálogo")
  public void compradorConsulta() throws Exception {
    consultar(comprador.token(), "");
  }

  @Cuando("el comprador consulta el catálogo con {string}")
  public void compradorConsultaCon(String parametros) throws Exception {
    consultar(comprador.token(), parametros);
  }

  @Cuando("el agricultor {string} consulta el catálogo")
  public void agricultorConsulta(String agricultor) throws Exception {
    consultar(sesionDe(agricultor).token(), "");
  }

  @Cuando("el agricultor {string} intenta agregar {string} al carrito")
  public void agricultorIntentaComprar(String agricultor, String producto) throws Exception {
    resultado = mockMvc.perform(conToken(post(URL_CARRITO)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"idProducto\": %d, \"cantidad\": 1}"
                .formatted(idDe(idsProducto, producto))),
            sesionDe(agricultor).token()))
        .andReturn();
  }

  @Cuando("el comprador abre el detalle de {string}")
  public void compradorAbreDetalle(String producto) throws Exception {
    consultarDetalle(comprador.token(), String.valueOf(idDe(idsProducto, producto)));
  }

  @Cuando("el agricultor {string} abre el detalle de {string}")
  public void agricultorAbreDetalle(String agricultor, String producto) throws Exception {
    consultarDetalle(sesionDe(agricultor).token(), String.valueOf(idDe(idsProducto, producto)));
  }

  @Cuando("el comprador abre el detalle del producto con id {string}")
  public void compradorAbreDetalleDeId(String idProducto) throws Exception {
    consultarDetalle(comprador.token(), idProducto);
  }

  @Cuando("un visitante sin sesión abre el detalle de {string}")
  public void visitanteAbreDetalle(String producto) throws Exception {
    consultarDetalle(null, String.valueOf(idDe(idsProducto, producto)));
  }

  @Cuando("un visitante sin sesión consulta el catálogo")
  public void visitanteConsulta() throws Exception {
    consultar(null, "");
  }

  @Cuando("se consulta el catálogo con un token JWT inválido")
  public void consultaConTokenInvalido() throws Exception {
    consultar("token.jwt.invalido", "");
  }

  // ----------------------------------------------------------- Entonces

  @Entonces("la respuesta del catálogo es HTTP {int}")
  public void comprobarEstado(int codigo) throws Exception {
    assertEquals(codigo, resultado.getResponse().getStatus(),
        "Cuerpo de la respuesta: " + cuerpo());
  }

  @Entonces("la respuesta del catálogo informa el error {string}")
  public void comprobarError(String codigo) throws Exception {
    assertEquals(codigo, JsonPath.read(cuerpo(), "$.codigo"));
  }

  @Entonces("la respuesta del catálogo no se guarda en caché")
  public void comprobarSinCache() {
    assertEquals("no-store", resultado.getResponse().getHeader(HttpHeaders.CACHE_CONTROL));
  }

  @Entonces("el catálogo muestra {int} producto(s)")
  public void comprobarCantidadDeProductos(int cantidad) throws Exception {
    assertEquals(cantidad, nombresMostrados().size(), "Productos mostrados: " + nombresMostrados());
  }

  @Entonces("el catálogo muestra {string} con estos datos:")
  public void comprobarDatos(String producto, Map<String, String> esperados) throws Exception {
    comprobarCampos(productoMostrado(producto), esperados, producto);
  }

  /** Compara cada campo esperado; los números, por valor (2500 = 2500.00). */
  private static void comprobarCampos(
      Map<String, Object> mostrado, Map<String, String> esperados, String origen) {
    for (Map.Entry<String, String> esperado : esperados.entrySet()) {
      Object valor = mostrado.get(esperado.getKey());
      String detalle = esperado.getKey() + " de " + origen;
      if (valor instanceof Number) {
        assertEquals(0, new BigDecimal(esperado.getValue())
            .compareTo(new BigDecimal(valor.toString())), detalle + ": " + valor);
      } else if (valor instanceof Boolean) {
        assertEquals(Boolean.valueOf(esperado.getValue()), valor, detalle);
      } else {
        assertEquals(esperado.getValue(), valor, detalle);
      }
    }
  }

  @Entonces("el catálogo no muestra {string}")
  public void comprobarAusente(String producto) throws Exception {
    assertFalse(nombresMostrados().contains(producto), "El catálogo todavía muestra " + producto);
  }

  @Entonces("el catálogo muestra solo {string}")
  public void comprobarSolo(String productos) throws Exception {
    assertEquals(Set.copyOf(lista(productos)), Set.copyOf(nombresMostrados()));
  }

  @Entonces("el catálogo muestra los productos en este orden: {string}")
  public void comprobarOrden(String productos) throws Exception {
    assertEquals(lista(productos), nombresMostrados());
  }

  @Entonces("el catálogo informa {int} productos en total repartidos en {int} páginas")
  public void comprobarTotales(int total, int paginas) throws Exception {
    assertEquals(total, ((Number) JsonPath.read(cuerpo(), "$.totalElementos")).intValue());
    assertEquals(paginas, ((Number) JsonPath.read(cuerpo(), "$.totalPaginas")).intValue());
  }

  @Entonces("ningún producto del catálogo expone datos sensibles del agricultor")
  public void comprobarSinDatosSensibles() throws Exception {
    for (Map<String, Object> producto : productosMostrados()) {
      for (String campo : producto.keySet()) {
        assertFalse(CAMPOS_SENSIBLES.contains(campo), "Campo sensible expuesto: " + campo);
      }
    }
    // Ni siquiera dentro de otro campo aparecen el correo o el documento.
    String json = cuerpo();
    for (Sesion agricultor : agricultores.values()) {
      assertFalse(json.contains(agricultor.correo()), "Se expone el correo del agricultor.");
      assertFalse(json.contains(agricultor.documento()), "Se expone el documento del agricultor.");
    }
  }

  @Entonces("el detalle muestra estos datos:")
  public void comprobarDetalle(Map<String, String> esperados) throws Exception {
    Map<String, Object> mostrado = JsonPath.read(cuerpo(), "$");
    comprobarCampos(mostrado, esperados, "el detalle");
  }

  @Entonces("el detalle no expone datos sensibles del agricultor")
  public void comprobarDetalleSinDatosSensibles() throws Exception {
    Map<String, Object> mostrado = JsonPath.read(cuerpo(), "$");
    for (String campo : mostrado.keySet()) {
      assertFalse(CAMPOS_SENSIBLES.contains(campo), "Campo sensible expuesto: " + campo);
    }
  }

  @Entonces("el catálogo permite comprar")
  public void comprobarPuedeComprar() throws Exception {
    comprobarPuedeComprar(true);
  }

  @Entonces("el catálogo no permite comprar")
  public void comprobarNoPuedeComprar() throws Exception {
    comprobarPuedeComprar(false);
  }

  // ------------------------------------------------------------ Auxiliares

  /** Token del agricultor registrado en el escenario (lo usa InventarioSteps). */
  String tokenDeAgricultor(String agricultor) {
    return sesionDe(agricultor).token();
  }

  /** Token del comprador del escenario (lo usa InventarioSteps). */
  String tokenDeComprador() {
    if (comprador == null) {
      throw new IllegalStateException("No se registró el comprador del escenario.");
    }
    return comprador.token();
  }

  private Sesion registrarEIniciarSesion(String nombre, String municipio, String rol)
      throws Exception {
    consecutivo++;
    String documento = "90500000" + consecutivo;
    String correo = "usuario" + consecutivo + ".catalogo@agrovalle.test";

    String registro = """
        {
        "nombre": "%s",
        "ubicacionValle": "%s",
        "tipoDocumento": "CC",
        "documento": "%s",
        "telefono": "3001234567",
        "correo": "%s",
        "contrasena": "%s",
        "rol": "%s"
        }
        """.formatted(nombre, municipio, documento, correo, CONTRASENA, rol);

    MvcResult respuestaRegistro = mockMvc.perform(post(URL_REGISTRO)
            .contentType(MediaType.APPLICATION_JSON)
            .content(registro))
        .andReturn();
    exigirEstado(respuestaRegistro, 201, "registrar a " + nombre);
    Integer id = JsonPath.read(respuestaRegistro.getResponse().getContentAsString(), "$.id");

    MvcResult login = mockMvc.perform(post(URL_LOGIN)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"correo\": \"%s\", \"contrasena\": \"%s\"}".formatted(correo, CONTRASENA)))
        .andReturn();
    exigirEstado(login, 200, "iniciar sesión como " + nombre);
    String token = JsonPath.read(login.getResponse().getContentAsString(), "$.accessToken");

    return new Sesion(id, token, correo, documento);
  }

  /** Parámetros como {@code clave=valor&clave=valor}; se envían sin codificar. */
  private void consultar(String token, String parametros) throws Exception {
    MockHttpServletRequestBuilder peticion = get(URL_CATALOGO);
    if (!parametros.isBlank()) {
      for (String par : parametros.split("&")) {
        String[] claveValor = par.split("=", 2);
        peticion.param(claveValor[0], claveValor.length > 1 ? claveValor[1] : "");
      }
    }
    resultado = mockMvc.perform(conToken(peticion, token)).andReturn();
  }

  /** GET /api/v1/catalogo/{idProducto}; el id va como texto para probar valores inválidos. */
  private void consultarDetalle(String token, String idProducto) throws Exception {
    resultado = mockMvc.perform(conToken(get(URL_CATALOGO + "/" + idProducto), token)).andReturn();
  }

  private MockHttpServletRequestBuilder conToken(
      MockHttpServletRequestBuilder peticion, String token) {
    if (token != null) {
      peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
    return peticion;
  }

  private void comprobarPuedeComprar(boolean esperado) throws Exception {
    List<Map<String, Object>> productos = productosMostrados();
    assertFalse(productos.isEmpty(), "El catálogo no muestra productos.");
    assertTrue(productos.stream().allMatch(p -> Boolean.valueOf(esperado).equals(p.get("puedeComprar"))),
        "puedeComprar debía ser " + esperado + " en todos los productos.");
  }

  private Map<String, Object> productoMostrado(String producto) throws Exception {
    return productosMostrados().stream()
        .filter(p -> producto.equals(p.get("nombre")))
        .findFirst()
        .orElseThrow(() -> new AssertionError("El catálogo no muestra " + producto + "."));
  }

  private List<Map<String, Object>> productosMostrados() throws Exception {
    return JsonPath.read(cuerpo(), "$.contenido");
  }

  private List<String> nombresMostrados() throws Exception {
    return JsonPath.read(cuerpo(), "$.contenido[*].nombre");
  }

  private static List<String> lista(String productos) {
    return Arrays.stream(productos.split(",")).map(String::strip).toList();
  }

  private String cuerpo() throws Exception {
    return resultado.getResponse().getContentAsString();
  }

  private Sesion sesionDe(String agricultor) {
    Sesion sesion = agricultores.get(agricultor);
    if (sesion == null) {
      throw new IllegalStateException("No se registró al agricultor " + agricultor + ".");
    }
    return sesion;
  }

  private static int idDe(Map<String, Integer> ids, String producto) {
    Integer id = ids.get(producto);
    if (id == null) {
      throw new IllegalStateException("No se publicó el producto " + producto + ".");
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

  /** Usuario registrado en el escenario. */
  private record Sesion(Integer id, String token, String correo, String documento) {
  }
}
