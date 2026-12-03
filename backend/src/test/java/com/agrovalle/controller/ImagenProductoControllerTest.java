package com.agrovalle.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.agrovalle.exception.AlmacenamientoNoDisponibleException;
import com.agrovalle.exception.ImagenInvalidaException;
import com.agrovalle.exception.RolAgricultorInvalidoException;
import com.agrovalle.service.ImagenProductoService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@WebMvcTest(ImagenProductoController.class)
@ActiveProfiles("test")
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("ImagenProductoController - POST /api/v1/productos/imagenes")
class ImagenProductoControllerTest {

  private static final String URL = "/api/v1/productos/imagenes";
  private static final String CORREO = "finca@agrovalle.test";
  private static final MockMultipartFile IMAGEN = new MockMultipartFile(
      "imagen", "maiz.jpg", "image/jpeg", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ImagenProductoService imagenProductoService;

  private ResultActions subir(MockMultipartFile... archivos) throws Exception {
    UsernamePasswordAuthenticationToken sesion = new UsernamePasswordAuthenticationToken(
        CORREO, null, List.of(new SimpleGrantedAuthority("ROLE_AGRICULTOR")));
    var solicitud = multipart(URL);
    for (MockMultipartFile archivo : archivos) {
      solicitud.file(archivo);
    }
    return mockMvc.perform(solicitud.principal(sesion));
  }

  @Test
  @DisplayName("201 con la URL pública y el correo del token llega al servicio")
  void subeLaImagen() throws Exception {
    when(imagenProductoService.subir(any(), eq(CORREO)))
        .thenReturn("https://proyecto.supabase.co/storage/v1/object/public/productos/7/a.jpg");

    subir(IMAGEN)
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.url").value(
            "https://proyecto.supabase.co/storage/v1/object/public/productos/7/a.jpg"))
        .andExpect(jsonPath("$.mensaje").value("Imagen subida correctamente."));
  }

  @Test
  @DisplayName("Sin el campo imagen: 400 IMAGEN_INVALIDA y no llega al servicio")
  void sinArchivo() throws Exception {
    subir(new MockMultipartFile("otro", "a.jpg", "image/jpeg", new byte[] {1}))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("IMAGEN_INVALIDA"));

    verifyNoInteractions(imagenProductoService);
  }

  @Test
  @DisplayName("Formato no permitido: 400 IMAGEN_INVALIDA con el mensaje del servicio")
  void formatoInvalido() throws Exception {
    when(imagenProductoService.subir(any(), eq(CORREO)))
        .thenThrow(new ImagenInvalidaException("La imagen debe ser JPG, PNG o WEBP."));

    subir(IMAGEN)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("IMAGEN_INVALIDA"))
        .andExpect(jsonPath("$.detalle").value("La imagen debe ser JPG, PNG o WEBP."));
  }

  @Test
  @DisplayName("Más de 5 MB: 413 IMAGEN_DEMASIADO_GRANDE")
  void demasiadoGrande() throws Exception {
    when(imagenProductoService.subir(any(), eq(CORREO)))
        .thenThrow(new MaxUploadSizeExceededException(5L * 1024 * 1024));

    subir(IMAGEN)
        .andExpect(status().isPayloadTooLarge())
        .andExpect(jsonPath("$.codigo").value("IMAGEN_DEMASIADO_GRANDE"));
  }

  @Test
  @DisplayName("Comprador: 403 ROL_AGRICULTOR_INVALIDO")
  void comprador() throws Exception {
    when(imagenProductoService.subir(any(), eq(CORREO)))
        .thenThrow(new RolAgricultorInvalidoException(
            "Solo un agricultor puede subir imágenes de productos."));

    subir(IMAGEN)
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.codigo").value("ROL_AGRICULTOR_INVALIDO"));
  }

  @Test
  @DisplayName("Storage caído o sin configurar: 503 ALMACENAMIENTO_NO_DISPONIBLE")
  void almacenamientoNoDisponible() throws Exception {
    when(imagenProductoService.subir(any(), eq(CORREO)))
        .thenThrow(new AlmacenamientoNoDisponibleException("No disponible."));

    subir(IMAGEN)
        .andExpect(status().isServiceUnavailable())
        .andExpect(jsonPath("$.codigo").value("ALMACENAMIENTO_NO_DISPONIBLE"));
  }
}
