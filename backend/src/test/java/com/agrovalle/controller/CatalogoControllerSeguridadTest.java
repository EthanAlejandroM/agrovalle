package com.agrovalle.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.agrovalle.bdd.BddSecurityConfig;
import com.agrovalle.dto.response.PaginaRespuesta;
import com.agrovalle.entity.Usuario;
import com.agrovalle.enums.TipoUsuario;
import com.agrovalle.repository.UsuarioRepository;
import com.agrovalle.service.CatalogoService;
import com.agrovalle.service.JwtService;
import io.jsonwebtoken.MalformedJwtException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * GET /api/v1/catalogo con la cadena de seguridad activa (la misma que
 * SecurityConfig, vía BddSecurityConfig) y el filtro JWT real; solo se simulan
 * JwtService y el repositorio de usuarios (V-20.1 y V-20.2).
 */
@WebMvcTest(CatalogoController.class)
@ActiveProfiles("test")
@Import(BddSecurityConfig.class)
@DisplayName("CatalogoController - autenticación y roles (HU-20)")
class CatalogoControllerSeguridadTest {

  private static final String URL = "/api/v1/catalogo";
  private static final String TOKEN = "token.valido";
  private static final String CORREO = "usuario@agrovalle.com";

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private CatalogoService catalogoService;

  @MockitoBean
  private JwtService jwtService;

  @MockitoBean
  private UsuarioRepository usuarioRepository;

  private void tokenValidoDe(TipoUsuario rol) {
    Usuario usuario = new Usuario();
    usuario.setCorreo(CORREO);
    usuario.setRol(rol);

    when(jwtService.extractUsername(TOKEN)).thenReturn(CORREO);
    when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
    when(jwtService.isTokenValid(TOKEN, usuario)).thenReturn(true);
    when(catalogoService.listar(any(), any(Boolean.class)))
        .thenReturn(new PaginaRespuesta<>(List.of(), 0, 20, 0, 0));
  }

  @Test
  @DisplayName("Sin token: 401 y no llega al servicio")
  void sinToken() throws Exception {
    mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());

    verifyNoInteractions(catalogoService);
  }

  @Test
  @DisplayName("Token inválido: 401 y no llega al servicio")
  void tokenInvalido() throws Exception {
    when(jwtService.extractUsername("token.invalido"))
        .thenThrow(new MalformedJwtException("token mal formado"));

    mockMvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, "Bearer token.invalido"))
        .andExpect(status().isUnauthorized());

    verifyNoInteractions(catalogoService);
  }

  @Test
  @DisplayName("Token de un usuario que ya no existe: 401")
  void usuarioInexistente() throws Exception {
    when(jwtService.extractUsername(TOKEN)).thenReturn(CORREO);
    when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.empty());

    mockMvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN))
        .andExpect(status().isUnauthorized());

    verifyNoInteractions(catalogoService);
  }

  @Test
  @DisplayName("Comprador autenticado: 200 y el servicio recibe puedeComprar = true")
  void compradorAutenticado() throws Exception {
    tokenValidoDe(TipoUsuario.COMPRADOR);

    mockMvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN))
        .andExpect(status().isOk());

    verify(catalogoService).listar(any(), eq(true));
  }

  @Test
  @DisplayName("Agricultor autenticado: 200 y el servicio recibe puedeComprar = false")
  void agricultorAutenticado() throws Exception {
    tokenValidoDe(TipoUsuario.AGRICULTOR);

    mockMvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN))
        .andExpect(status().isOk());

    verify(catalogoService).listar(any(), eq(false));
  }

  // ---------- Detalle: GET /api/v1/catalogo/{idProducto} ----------

  @Test
  @DisplayName("Detalle sin token: 401 y no llega al servicio")
  void detalleSinToken() throws Exception {
    mockMvc.perform(get(URL + "/7")).andExpect(status().isUnauthorized());

    verifyNoInteractions(catalogoService);
  }

  @Test
  @DisplayName("Detalle con token inválido: 401 y no llega al servicio")
  void detalleTokenInvalido() throws Exception {
    when(jwtService.extractUsername("token.invalido"))
        .thenThrow(new MalformedJwtException("token mal formado"));

    mockMvc.perform(get(URL + "/7").header(HttpHeaders.AUTHORIZATION, "Bearer token.invalido"))
        .andExpect(status().isUnauthorized());

    verifyNoInteractions(catalogoService);
  }

  @Test
  @DisplayName("Detalle como comprador: 200 y el servicio recibe puedeComprar = true")
  void detalleComprador() throws Exception {
    tokenValidoDe(TipoUsuario.COMPRADOR);

    mockMvc.perform(get(URL + "/7").header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN))
        .andExpect(status().isOk());

    verify(catalogoService).obtener(7, true);
  }

  @Test
  @DisplayName("Detalle como agricultor: 200 y el servicio recibe puedeComprar = false")
  void detalleAgricultor() throws Exception {
    tokenValidoDe(TipoUsuario.AGRICULTOR);

    mockMvc.perform(get(URL + "/7").header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN))
        .andExpect(status().isOk());

    verify(catalogoService).obtener(7, false);
  }
}
