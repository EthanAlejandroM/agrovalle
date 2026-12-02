package com.agrovalle.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.agrovalle.dto.request.CatalogoConsultaSolicitud;
import com.agrovalle.dto.response.PaginaRespuesta;
import com.agrovalle.dto.response.ProductoCatalogoRespuesta;
import com.agrovalle.exception.CategoriaNoEncontradaException;
import com.agrovalle.exception.ProductoNoEncontradoException;
import com.agrovalle.service.CatalogoService;
import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@WebMvcTest(CatalogoController.class)
@ActiveProfiles("test")
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("CatalogoController - GET /api/v1/catalogo y /api/v1/catalogo/{idProducto} (HU-20)")
class CatalogoControllerTest {

  private static final String URL = "/api/v1/catalogo";
  private static final String CORREO = "usuario@agrovalle.com";

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private CatalogoService catalogoService;

  // ---------- Datos de apoyo ----------

  private static UsernamePasswordAuthenticationToken sesion(String rol) {
    return new UsernamePasswordAuthenticationToken(
        CORREO, null, List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
  }

  private ResultActions consultar(String rol, MockHttpServletRequestBuilder peticion)
      throws Exception {
    return mockMvc.perform(peticion.principal(sesion(rol)));
  }

  private ResultActions consultarComoComprador(String parametros) throws Exception {
    return consultar("COMPRADOR", get(URL + parametros));
  }

  private static PaginaRespuesta<ProductoCatalogoRespuesta> paginaConTomate(boolean puedeComprar) {
    ProductoCatalogoRespuesta tomate = new ProductoCatalogoRespuesta(
        7, "Tomate chonto", "Hortaliza", 1, "Hortalizas", new BigDecimal("2500.00"),
        "KILOGRAMO", "Dagua", new BigDecimal("350.00"), "Finca El Paraíso",
        "https://ejemplo.com/tomate.jpg", puedeComprar);
    return new PaginaRespuesta<>(List.of(tomate), 0, 20, 1, 1);
  }

  private CatalogoConsultaSolicitud consultaEnviada() {
    ArgumentCaptor<CatalogoConsultaSolicitud> captor =
        ArgumentCaptor.forClass(CatalogoConsultaSolicitud.class);
    verify(catalogoService).listar(captor.capture(), anyBoolean());
    return captor.getValue();
  }

  // ---------- 200 para ambos roles (V-20.2) ----------

  @Test
  @DisplayName("Comprador: 200 con los productos, no-store y puedeComprar = true")
  void compradorVeElCatalogo() throws Exception {
    when(catalogoService.listar(any(), eq(true))).thenReturn(paginaConTomate(true));

    consultarComoComprador("")
        .andExpect(status().isOk())
        .andExpect(header().string("Cache-Control", "no-store"))
        .andExpect(jsonPath("$.totalElementos").value(1))
        .andExpect(jsonPath("$.contenido[0].nombre").value("Tomate chonto"))
        .andExpect(jsonPath("$.contenido[0].categoria").value("Hortalizas"))
        .andExpect(jsonPath("$.contenido[0].precio").value(2500.00))
        .andExpect(jsonPath("$.contenido[0].municipio").value("Dagua"))
        .andExpect(jsonPath("$.contenido[0].cantidadDisponible").value(350.00))
        .andExpect(jsonPath("$.contenido[0].unidadMedida").value("KILOGRAMO"))
        .andExpect(jsonPath("$.contenido[0].nombreAgricultor").value("Finca El Paraíso"))
        .andExpect(jsonPath("$.contenido[0].puedeComprar").value(true));

    verify(catalogoService).listar(any(), eq(true));
  }

  @Test
  @DisplayName("Agricultor: 200 con el mismo catálogo y puedeComprar = false")
  void agricultorVeElCatalogo() throws Exception {
    when(catalogoService.listar(any(), eq(false))).thenReturn(paginaConTomate(false));

    consultar("AGRICULTOR", get(URL))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.contenido[0].nombre").value("Tomate chonto"))
        .andExpect(jsonPath("$.contenido[0].puedeComprar").value(false));

    verify(catalogoService).listar(any(), eq(false));
  }

  // ---------- Datos sensibles (V-20.6) ----------

  @Test
  @DisplayName("La respuesta no expone correo, documento, teléfono ni contraseña del agricultor")
  void sinDatosSensiblesEnLaRespuesta() throws Exception {
    when(catalogoService.listar(any(), anyBoolean())).thenReturn(paginaConTomate(true));

    consultarComoComprador("")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.contenido[0].correo").doesNotExist())
        .andExpect(jsonPath("$.contenido[0].documento").doesNotExist())
        .andExpect(jsonPath("$.contenido[0].telefono").doesNotExist())
        .andExpect(jsonPath("$.contenido[0].contrasenaHash").doesNotExist())
        .andExpect(jsonPath("$.contenido[0].agricultor").doesNotExist());
  }

  @Test
  @DisplayName("ProductoCatalogoRespuesta no tiene campos con datos sensibles")
  void contratoSinCamposSensibles() {
    List<String> prohibidos = List.of("correo", "documento", "telefono", "contrasena", "hash");

    for (RecordComponent campo : ProductoCatalogoRespuesta.class.getRecordComponents()) {
      String nombre = campo.getName().toLowerCase(Locale.ROOT);
      assertFalse(prohibidos.stream().anyMatch(nombre::contains),
          "Campo sensible en el catálogo: " + campo.getName());
    }
    assertEquals(12, Arrays.stream(ProductoCatalogoRespuesta.class.getRecordComponents()).count());
  }

  // ---------- Parámetros ----------

  @Test
  @DisplayName("Sin parámetros: página 0, tamaño 20 y orden nombre_asc")
  void valoresPorDefecto() throws Exception {
    when(catalogoService.listar(any(), anyBoolean())).thenReturn(paginaConTomate(true));

    consultarComoComprador("").andExpect(status().isOk());

    assertEquals(CatalogoConsultaSolicitud.porDefecto(), consultaEnviada());
    assertEquals(0, consultaEnviada().pagina());
    assertEquals(20, consultaEnviada().tamano());
    assertEquals("nombre_asc", consultaEnviada().orden());
  }

  @Test
  @DisplayName("Envía al servicio los filtros, la página y el orden recibidos")
  void enviaLosParametros() throws Exception {
    when(catalogoService.listar(any(), anyBoolean())).thenReturn(paginaConTomate(true));

    consultarComoComprador(
        "?pagina=2&tamano=50&idCategoria=3&municipio=Cali&texto=tomate&orden=precio_desc")
        .andExpect(status().isOk());

    assertEquals(new CatalogoConsultaSolicitud(2, 50, 3, "Cali", "tomate", "precio_desc"),
        consultaEnviada());
  }

  @Test
  @DisplayName("El cliente no puede imponer otro orden con ?sort=")
  void ignoraSort() throws Exception {
    when(catalogoService.listar(any(), anyBoolean())).thenReturn(paginaConTomate(true));

    consultarComoComprador("?sort=agricultor.contrasenaHash,asc").andExpect(status().isOk());

    assertEquals("nombre_asc", consultaEnviada().orden());
  }

  @ParameterizedTest(name = "{0} -> 400 VALIDACION_FALLIDA")
  @ValueSource(strings = {
      "?pagina=-1",
      "?tamano=0",
      "?tamano=51",
      "?idCategoria=0",
      "?orden=contrasena",
      "?orden=PRECIO_DESC",
      "?pagina=abc",
      "?tamano=1.5",
      "?idCategoria=uno"
  })
  @DisplayName("Parámetros inválidos: 400 VALIDACION_FALLIDA y no llega al servicio")
  void rechazaParametrosInvalidos(String parametros) throws Exception {
    consultarComoComprador(parametros)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("VALIDACION_FALLIDA"))
        .andExpect(jsonPath("$.errores[0].campo").exists());

    verifyNoInteractions(catalogoService);
  }

  @Test
  @DisplayName("Un parámetro con formato inválido devuelve un mensaje legible")
  void mensajeDeFormatoInvalido() throws Exception {
    consultarComoComprador("?pagina=abc")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errores[0].campo").value("pagina"))
        .andExpect(jsonPath("$.errores[0].mensaje").value("El valor tiene un formato inválido."));
  }

  @Test
  @DisplayName("Texto de búsqueda de más de 100 caracteres: 400 VALIDACION_FALLIDA")
  void rechazaTextoLargo() throws Exception {
    consultar("COMPRADOR", get(URL).param("texto", "a".repeat(101)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("VALIDACION_FALLIDA"))
        .andExpect(jsonPath("$.errores[0].campo").value("texto"));

    verifyNoInteractions(catalogoService);
  }

  @Test
  @DisplayName("Texto de exactamente 100 caracteres: se acepta")
  void aceptaTextoEnElLimite() throws Exception {
    when(catalogoService.listar(any(), anyBoolean())).thenReturn(paginaConTomate(true));

    consultar("COMPRADOR", get(URL).param("texto", "a".repeat(100)))
        .andExpect(status().isOk());
  }

  @Test
  @DisplayName("Municipio de más de 100 caracteres: 400 VALIDACION_FALLIDA")
  void rechazaMunicipioLargo() throws Exception {
    consultar("COMPRADOR", get(URL).param("municipio", "m".repeat(101)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errores[0].campo").value("municipio"));

    verifyNoInteractions(catalogoService);
  }

  // ---------- Errores del servicio ----------

  @Test
  @DisplayName("Categoría inexistente: 404 CATEGORIA_NO_ENCONTRADA")
  void categoriaInexistente() throws Exception {
    when(catalogoService.listar(any(), anyBoolean()))
        .thenThrow(new CategoriaNoEncontradaException("No existe la categoría con id 99."));

    consultarComoComprador("?idCategoria=99")
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.codigo").value("CATEGORIA_NO_ENCONTRADA"));
  }

  @Test
  @DisplayName("Catálogo vacío: 200 con lista vacía")
  void catalogoVacio() throws Exception {
    when(catalogoService.listar(any(), anyBoolean()))
        .thenReturn(new PaginaRespuesta<>(List.of(), 0, 20, 0, 0));

    consultarComoComprador("?texto=aguacate")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.contenido").isEmpty())
        .andExpect(jsonPath("$.totalElementos").value(0));
  }

  // ---------- Solo lectura ----------

  @Test
  @DisplayName("No hay endpoints de escritura: POST responde 405")
  void sinEscritura() throws Exception {
    consultar("AGRICULTOR", post(URL)).andExpect(status().isMethodNotAllowed());
    consultar("AGRICULTOR", post(URL + "/7")).andExpect(status().isMethodNotAllowed());

    verifyNoInteractions(catalogoService);
  }

  // ---------- Detalle: GET /api/v1/catalogo/{idProducto} ----------

  private static ProductoCatalogoRespuesta tomate(boolean puedeComprar) {
    return paginaConTomate(puedeComprar).contenido().get(0);
  }

  @Test
  @DisplayName("Detalle como comprador: 200, no-store y puedeComprar = true")
  void detalleComoComprador() throws Exception {
    when(catalogoService.obtener(7, true)).thenReturn(tomate(true));

    consultar("COMPRADOR", get(URL + "/7"))
        .andExpect(status().isOk())
        .andExpect(header().string("Cache-Control", "no-store"))
        .andExpect(jsonPath("$.idProducto").value(7))
        .andExpect(jsonPath("$.nombre").value("Tomate chonto"))
        .andExpect(jsonPath("$.tipoProducto").value("Hortaliza"))
        .andExpect(jsonPath("$.categoria").value("Hortalizas"))
        .andExpect(jsonPath("$.unidadMedida").value("KILOGRAMO"))
        .andExpect(jsonPath("$.municipio").value("Dagua"))
        .andExpect(jsonPath("$.cantidadDisponible").value(350.00))
        .andExpect(jsonPath("$.nombreAgricultor").value("Finca El Paraíso"))
        .andExpect(jsonPath("$.puedeComprar").value(true));
  }

  @Test
  @DisplayName("Detalle como agricultor: 200 y puedeComprar = false")
  void detalleComoAgricultor() throws Exception {
    when(catalogoService.obtener(7, false)).thenReturn(tomate(false));

    consultar("AGRICULTOR", get(URL + "/7"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.puedeComprar").value(false));

    verify(catalogoService).obtener(7, false);
  }

  @Test
  @DisplayName("Detalle sin datos sensibles del agricultor")
  void detalleSinDatosSensibles() throws Exception {
    when(catalogoService.obtener(7, true)).thenReturn(tomate(true));

    consultar("COMPRADOR", get(URL + "/7"))
        .andExpect(jsonPath("$.correo").doesNotExist())
        .andExpect(jsonPath("$.documento").doesNotExist())
        .andExpect(jsonPath("$.telefono").doesNotExist())
        .andExpect(jsonPath("$.agricultor").doesNotExist());
  }

  @Test
  @DisplayName("Detalle de un producto inexistente o sin stock: 404 PRODUCTO_NO_ENCONTRADO")
  void detalleInexistente() throws Exception {
    when(catalogoService.obtener(99, true))
        .thenThrow(new ProductoNoEncontradoException("No hay un producto disponible."));

    consultar("COMPRADOR", get(URL + "/99"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.codigo").value("PRODUCTO_NO_ENCONTRADO"));
  }

  @Test
  @DisplayName("Detalle con un id que no es número: 400 PARAMETRO_INVALIDO")
  void detalleIdNoNumerico() throws Exception {
    consultar("COMPRADOR", get(URL + "/abc"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("PARAMETRO_INVALIDO"));

    verifyNoInteractions(catalogoService);
  }
}
