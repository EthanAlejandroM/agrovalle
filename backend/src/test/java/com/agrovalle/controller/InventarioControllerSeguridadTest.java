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
import com.agrovalle.service.InventarioService;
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
 * GET /api/v1/productos/mios con la cadena de seguridad activa (la misma que
 * SecurityConfig, vía BddSecurityConfig) y el filtro JWT real.
 */
@WebMvcTest(InventarioController.class)
@ActiveProfiles("test")
@Import(BddSecurityConfig.class)
@DisplayName("InventarioController - autenticación")
class InventarioControllerSeguridadTest {

  private static final String URL = "/api/v1/productos/mios";
  private static final String TOKEN = "token.valido";
  private static final String CORREO = "finca@agrovalle.test";

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private InventarioService inventarioService;

  @MockitoBean
  private JwtService jwtService;

  @MockitoBean
  private UsuarioRepository usuarioRepository;

  @Test
  @DisplayName("Sin token: 401 y no llega al servicio")
  void sinToken() throws Exception {
    mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());

    verifyNoInteractions(inventarioService);
  }

  @Test
  @DisplayName("Token inválido: 401 y no llega al servicio")
  void tokenInvalido() throws Exception {
    when(jwtService.extractUsername("token.invalido"))
        .thenThrow(new MalformedJwtException("token mal formado"));

    mockMvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, "Bearer token.invalido"))
        .andExpect(status().isUnauthorized());

    verifyNoInteractions(inventarioService);
  }

  @Test
  @DisplayName("Agricultor autenticado: 200 y el servicio recibe el correo del token")
  void agricultorAutenticado() throws Exception {
    Usuario usuario = new Usuario();
    usuario.setCorreo(CORREO);
    usuario.setRol(TipoUsuario.AGRICULTOR);
    when(jwtService.extractUsername(TOKEN)).thenReturn(CORREO);
    when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
    when(jwtService.isTokenValid(TOKEN, usuario)).thenReturn(true);
    when(inventarioService.listar(eq(CORREO), any()))
        .thenReturn(new PaginaRespuesta<>(List.of(), 0, 20, 0, 0));

    mockMvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN))
        .andExpect(status().isOk());

    verify(inventarioService).listar(eq(CORREO), any());
  }
}
