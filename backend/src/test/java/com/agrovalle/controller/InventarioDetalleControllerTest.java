package com.agrovalle.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.agrovalle.dto.response.ProductoInventarioDetalleRespuesta;
import com.agrovalle.exception.AgricultorNoAutorizadoException;
import com.agrovalle.exception.ProductoNoEncontradoException;
import com.agrovalle.service.InventarioService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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
@DisplayName("InventarioController - GET /api/v1/productos/mios/{idProducto}")
class InventarioDetalleControllerTest {

  private static final String CORREO = "finca@agrovalle.test";

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private InventarioService inventarioService;

  private ResultActions consultar(String idProducto) throws Exception {
    UsernamePasswordAuthenticationToken sesion = new UsernamePasswordAuthenticationToken(
        CORREO, null, List.of(new SimpleGrantedAuthority("ROLE_AGRICULTOR")));
    return mockMvc.perform(get("/api/v1/productos/mios/" + idProducto).principal(sesion));
  }

  @Test
  @DisplayName("200 con el producto y sus lotes, y no-store")
  void devuelveElProductoConSusLotes() throws Exception {
    when(inventarioService.detalle(eq(7), eq(CORREO))).thenReturn(
        new ProductoInventarioDetalleRespuesta(7, "Maíz", "Dulce", 2, "Verduras y Hortalizas",
            new BigDecimal("5000.00"), "KILOGRAMO", new BigDecimal("5.00"),
            "https://cdn.test/7/maiz.jpg",
            List.of(new ProductoInventarioDetalleRespuesta.Lote(1, "LOT-1",
                LocalDate.of(2026, 11, 15), new BigDecimal("500.00"), new BigDecimal("5.00"),
                "Vereda La Elvira, Palmira", "DISPONIBLE"))));

    consultar("7")
        .andExpect(status().isOk())
        .andExpect(header().string("Cache-Control", "no-store"))
        .andExpect(jsonPath("$.nombre").value("Maíz"))
        .andExpect(jsonPath("$.tipoProducto").value("Dulce"))
        .andExpect(jsonPath("$.lotes[0].codigoLote").value("LOT-1"))
        .andExpect(jsonPath("$.lotes[0].fechaCosecha").value("2026-11-15"))
        .andExpect(jsonPath("$.lotes[0].estado").value("DISPONIBLE"))
        .andExpect(jsonPath("$.lotes[0].ubicacionLote").value("Vereda La Elvira, Palmira"));
  }

  @Test
  @DisplayName("Producto inexistente: 404 PRODUCTO_NO_ENCONTRADO")
  void productoInexistente() throws Exception {
    when(inventarioService.detalle(eq(99), eq(CORREO)))
        .thenThrow(new ProductoNoEncontradoException("El producto seleccionado no existe."));

    consultar("99")
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.codigo").value("PRODUCTO_NO_ENCONTRADO"));
  }

  @Test
  @DisplayName("Producto de otro agricultor: 403 AGRICULTOR_NO_AUTORIZADO")
  void productoAjeno() throws Exception {
    when(inventarioService.detalle(eq(8), eq(CORREO)))
        .thenThrow(new AgricultorNoAutorizadoException(
            "No puede consultar productos de otro agricultor."));

    consultar("8")
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.codigo").value("AGRICULTOR_NO_AUTORIZADO"));
  }

  @Test
  @DisplayName("Id no numérico: 400 PARAMETRO_INVALIDO y no llega al servicio")
  void idNoNumerico() throws Exception {
    consultar("abc")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("PARAMETRO_INVALIDO"));

    verifyNoInteractions(inventarioService);
  }
}
