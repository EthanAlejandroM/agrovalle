package com.agrovalle.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Pasos del inventario del agricultor ({@code GET /api/v1/productos/mios},
 * complemento de HU-13). Reutiliza los pasos de CatalogoSteps para registrar
 * agricultores, publicar productos y cambiar el stock de los lotes, y toma de
 * allí los tokens de las sesiones del escenario.
 */
public class InventarioSteps {

  private static final String URL_INVENTARIO = "/api/v1/productos/mios";

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private CatalogoSteps catalogo;

  private MvcResult resultado;

  // -------------------------------------------------------------- Cuando

  @Cuando("el agricultor {string} consulta su inventario")
  public void agricultorConsulta(String agricultor) throws Exception {
    consultar(catalogo.tokenDeAgricultor(agricultor), "");
  }

  @Cuando("el agricultor {string} consulta su inventario con {string}")
  public void agricultorConsultaCon(String agricultor, String parametros) throws Exception {
    consultar(catalogo.tokenDeAgricultor(agricultor), parametros);
  }

  @Cuando("el comprador intenta consultar un inventario")
  public void compradorConsulta() throws Exception {
    consultar(catalogo.tokenDeComprador(), "");
  }

  @Cuando("un visitante sin sesión consulta el inventario")
  public void visitanteConsulta() throws Exception {
    consultar(null, "");
  }

  // ----------------------------------------------------------- Entonces

  @Entonces("la respuesta del inventario es HTTP {int}")
  public void comprobarEstado(int codigo) throws Exception {
    assertEquals(codigo, resultado.getResponse().getStatus(),
        "Cuerpo de la respuesta: " + cuerpo());
  }

  @Entonces("la respuesta del inventario informa el error {string}")
  public void comprobarError(String codigo) throws Exception {
    assertEquals(codigo, JsonPath.read(cuerpo(), "$.codigo"));
  }

  @Entonces("la respuesta del inventario no se guarda en caché")
  public void comprobarSinCache() {
    assertEquals("no-store", resultado.getResponse().getHeader(HttpHeaders.CACHE_CONTROL));
  }

  @Entonces("el inventario muestra solo {string}")
  public void comprobarSolo(String productos) throws Exception {
    assertEquals(Set.copyOf(lista(productos)), Set.copyOf(nombresMostrados()));
  }

  @Entonces("el inventario muestra los productos en este orden: {string}")
  public void comprobarOrden(String productos) throws Exception {
    assertEquals(lista(productos), nombresMostrados());
  }

  @Entonces("el inventario muestra {string} con estos datos:")
  public void comprobarDatos(String producto, Map<String, String> esperados) throws Exception {
    List<Map<String, Object>> productos = JsonPath.read(cuerpo(), "$.contenido");
    Map<String, Object> mostrado = productos.stream()
        .filter(p -> producto.equals(p.get("nombre")))
        .findFirst()
        .orElseThrow(() -> new AssertionError("El inventario no muestra " + producto + "."));

    for (Map.Entry<String, String> esperado : esperados.entrySet()) {
      Object valor = mostrado.get(esperado.getKey());
      String detalle = esperado.getKey() + " de " + producto;
      if (valor instanceof Number) {
        assertEquals(0, new BigDecimal(esperado.getValue())
            .compareTo(new BigDecimal(valor.toString())), detalle + ": " + valor);
      } else {
        assertEquals(esperado.getValue(), valor, detalle);
      }
    }
  }

  // ------------------------------------------------------------ Auxiliares

  /** Parámetros como {@code clave=valor&clave=valor}; se envían sin codificar. */
  private void consultar(String token, String parametros) throws Exception {
    MockHttpServletRequestBuilder peticion = get(URL_INVENTARIO);
    if (!parametros.isBlank()) {
      for (String par : parametros.split("&")) {
        String[] claveValor = par.split("=", 2);
        peticion.param(claveValor[0], claveValor.length > 1 ? claveValor[1] : "");
      }
    }
    if (token != null) {
      peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
    resultado = mockMvc.perform(peticion).andReturn();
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
}
