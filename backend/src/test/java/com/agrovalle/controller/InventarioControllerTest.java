package com.agrovalle.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.agrovalle.dto.request.InventarioConsultaSolicitud;
import com.agrovalle.dto.response.PaginaRespuesta;
import com.agrovalle.dto.response.ProductoInventarioRespuesta;
import com.agrovalle.exception.CategoriaNoEncontradaException;
import com.agrovalle.exception.RolAgricultorInvalidoException;
import com.agrovalle.service.InventarioService;
import java.math.BigDecimal;
import java.util.List;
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

@WebMvcTest(InventarioController.class)
@ActiveProfiles("test")
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("InventarioController - GET /api/v1/productos/mios")
class InventarioControllerTest {

  private static final String URL = "/api/v1/productos/mios";
  private static final String CORREO = "finca@agrovalle.test";

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private InventarioService inventarioService;

  private ResultActions consultar(String parametros) throws Exception {
    UsernamePasswordAuthenticationToken sesion = new UsernamePasswordAuthenticationToken(
        CORREO, null, List.of(new SimpleGrantedAuthority("ROLE_AGRICULTOR")));
    return mockMvc.perform(get(URL + parametros).principal(sesion));
  }

  private static PaginaRespuesta<ProductoInventarioRespuesta> paginaConTomateYCebolla() {
    return new PaginaRespuesta<>(List.of(
        new ProductoInventarioRespuesta(7, "Tomate chonto", "Hortaliza", 1, "Hortalizas",
            new BigDecimal("2500.00"), "KILOGRAMO", new BigDecimal("350.00"),
            "https://ejemplo.com/tomate.jpg"),
        new ProductoInventarioRespuesta(8, "Cebolla larga", "Hortaliza", 1, "Hortalizas",
            new BigDecimal("1800.00"), "KILOGRAMO", BigDecimal.ZERO,
            "https://ejemplo.com/cebolla.jpg")),
        0, 20, 2, 1);
  }

  private InventarioConsultaSolicitud consultaEnviada() {
    ArgumentCaptor<InventarioConsultaSolicitud> captor =
        ArgumentCaptor.forClass(InventarioConsultaSolicitud.class);
    verify(inventarioService).listar(eq(CORREO), captor.capture());
    return captor.getValue();
  }

  @Test
  @DisplayName("200 con los productos del agricultor, incluidos los agotados, y no-store")
  void listaElInventario() throws Exception {
    when(inventarioService.listar(eq(CORREO), any())).thenReturn(paginaConTomateYCebolla());

    consultar("")
        .andExpect(status().isOk())
        .andExpect(header().string("Cache-Control", "no-store"))
        .andExpect(jsonPath("$.totalElementos").value(2))
        .andExpect(jsonPath("$.contenido[0].nombre").value("Tomate chonto"))
        .andExpect(jsonPath("$.contenido[0].cantidadDisponible").value(350.00))
        .andExpect(jsonPath("$.contenido[0].unidadMedida").value("KILOGRAMO"))
        .andExpect(jsonPath("$.contenido[1].nombre").value("Cebolla larga"))
        .andExpect(jsonPath("$.contenido[1].cantidadDisponible").value(0))
        .andExpect(jsonPath("$.contenido[0].nombreAgricultor").doesNotExist())
        .andExpect(jsonPath("$.contenido[0].puedeComprar").doesNotExist());
  }

  @Test
  @DisplayName("Sin parámetros: página 0, tamaño 20 y orden nombre_asc")
  void valoresPorDefecto() throws Exception {
    when(inventarioService.listar(eq(CORREO), any())).thenReturn(paginaConTomateYCebolla());

    consultar("").andExpect(status().isOk());

    assertEquals(InventarioConsultaSolicitud.porDefecto(), consultaEnviada());
  }

  @Test
  @DisplayName("Envía al servicio el correo del token y los parámetros recibidos")
  void enviaLosParametros() throws Exception {
    when(inventarioService.listar(eq(CORREO), any())).thenReturn(paginaConTomateYCebolla());

    consultar("?pagina=1&tamano=12&idCategoria=3&texto=tomate&orden=precio_desc")
        .andExpect(status().isOk());

    assertEquals(new InventarioConsultaSolicitud(1, 12, 3, "tomate", "precio_desc"),
        consultaEnviada());
  }

  @ParameterizedTest(name = "{0} -> 400 VALIDACION_FALLIDA")
  @ValueSource(strings = {
      "?pagina=-1", "?tamano=0", "?tamano=51", "?idCategoria=0", "?orden=precio",
      "?pagina=abc"
  })
  @DisplayName("Parámetros inválidos: 400 VALIDACION_FALLIDA y no llega al servicio")
  void rechazaParametrosInvalidos(String parametros) throws Exception {
    consultar(parametros)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("VALIDACION_FALLIDA"));

    verifyNoInteractions(inventarioService);
  }

  @Test
  @DisplayName("Texto de más de 100 caracteres: 400 VALIDACION_FALLIDA")
  void rechazaTextoLargo() throws Exception {
    consultar("?texto=" + "a".repeat(101))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errores[0].campo").value("texto"));

    verifyNoInteractions(inventarioService);
  }

  @Test
  @DisplayName("Categoría inexistente: 404 CATEGORIA_NO_ENCONTRADA")
  void categoriaInexistente() throws Exception {
    when(inventarioService.listar(eq(CORREO), any()))
        .thenThrow(new CategoriaNoEncontradaException("No existe la categoría con id 99."));

    consultar("?idCategoria=99")
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.codigo").value("CATEGORIA_NO_ENCONTRADA"));
  }

  @Test
  @DisplayName("Un comprador: 403 ROL_AGRICULTOR_INVALIDO")
  void compradorRechazado() throws Exception {
    when(inventarioService.listar(eq(CORREO), any()))
        .thenThrow(new RolAgricultorInvalidoException("Solo un agricultor."));

    consultar("")
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.codigo").value("ROL_AGRICULTOR_INVALIDO"));
  }

  @Test
  @DisplayName("Inventario vacío: 200 con lista vacía")
  void inventarioVacio() throws Exception {
    when(inventarioService.listar(eq(CORREO), any()))
        .thenReturn(new PaginaRespuesta<>(List.of(), 0, 20, 0, 0));

    consultar("")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.contenido").isEmpty());
  }
}
