package com.agrovalle.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.agrovalle.bdd.BddSecurityConfig;
import com.agrovalle.repository.UsuarioRepository;
import com.agrovalle.service.ImagenProductoService;
import com.agrovalle.service.JwtService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** POST /api/v1/productos/imagenes con la cadena de seguridad real. */
@WebMvcTest(ImagenProductoController.class)
@ActiveProfiles("test")
@Import(BddSecurityConfig.class)
@DisplayName("ImagenProductoController - autenticación")
class ImagenProductoControllerSeguridadTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ImagenProductoService imagenProductoService;

  @MockitoBean
  private JwtService jwtService;

  @MockitoBean
  private UsuarioRepository usuarioRepository;

  @Test
  @DisplayName("Sin token: 401 y no llega al servicio")
  void sinToken() throws Exception {
    mockMvc.perform(multipart("/api/v1/productos/imagenes")
            .file(new MockMultipartFile("imagen", "a.jpg", "image/jpeg", new byte[] {1})))
        .andExpect(status().isUnauthorized());

    verifyNoInteractions(imagenProductoService);
  }
}
