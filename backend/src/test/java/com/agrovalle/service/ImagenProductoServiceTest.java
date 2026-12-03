package com.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.agrovalle.entity.Usuario;
import com.agrovalle.enums.TipoUsuario;
import com.agrovalle.exception.AgricultorNoEncontradoException;
import com.agrovalle.exception.AlmacenamientoNoDisponibleException;
import com.agrovalle.exception.ImagenInvalidaException;
import com.agrovalle.exception.RolAgricultorInvalidoException;
import com.agrovalle.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ImagenProductoService - subir la imagen de un producto")
class ImagenProductoServiceTest {

  private static final String CORREO = "finca@agrovalle.test";
  private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0};
  private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};

  @Mock
  private UsuarioRepository usuarioRepository;

  @Mock
  private SupabaseStorageClient almacenamiento;

  @InjectMocks
  private ImagenProductoService servicio;

  @BeforeEach
  void preparar() {
    when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario(
        TipoUsuario.AGRICULTOR)));
    when(almacenamiento.estaConfigurado()).thenReturn(true);
    when(almacenamiento.subir(anyString(), any(), anyString()))
        .thenAnswer(invocacion -> "https://cdn.test/" + invocacion.getArgument(0));
  }

  private static Usuario usuario(TipoUsuario rol) {
    Usuario usuario = new Usuario();
    usuario.setId(7);
    usuario.setCorreo(CORREO);
    usuario.setRol(rol);
    return usuario;
  }

  private static MockMultipartFile archivo(String nombre, String tipo, byte[] contenido) {
    return new MockMultipartFile("imagen", nombre, tipo, contenido);
  }

  @Test
  @DisplayName("JPG válido: lo sube en la carpeta del agricultor con nombre único y devuelve la URL")
  void subeJpg() {
    String url = servicio.subir(archivo("maiz.jpg", "image/jpeg", JPG), CORREO);

    ArgumentCaptor<String> ruta = ArgumentCaptor.forClass(String.class);
    verify(almacenamiento).subir(ruta.capture(), eq(JPG), eq("image/jpeg"));
    assertTrue(ruta.getValue().matches("7/[0-9a-f-]{36}\\.jpg"), ruta.getValue());
    assertEquals("https://cdn.test/" + ruta.getValue(), url);
  }

  @Test
  @DisplayName("El formato sale del contenido, no del nombre ni del Content-Type enviado")
  void formatoPorContenido() {
    servicio.subir(archivo("foto.jpg", "image/jpeg", PNG), CORREO);

    verify(almacenamiento).subir(any(), eq(PNG), eq("image/png"));
  }

  @Test
  @DisplayName("Dos subidas de la misma imagen no se pisan")
  void nombresUnicos() {
    String primera = servicio.subir(archivo("a.jpg", "image/jpeg", JPG), CORREO);
    String segunda = servicio.subir(archivo("a.jpg", "image/jpeg", JPG), CORREO);

    assertTrue(!primera.equals(segunda));
  }

  @Test
  @DisplayName("Archivo que no es imagen aunque diga image/jpeg: 400 y no se sube")
  void archivoQueNoEsImagen() {
    MockMultipartFile falso = archivo("virus.jpg", "image/jpeg",
        "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8));

    ImagenInvalidaException ex = assertThrows(ImagenInvalidaException.class,
        () -> servicio.subir(falso, CORREO));

    assertEquals("La imagen debe ser JPG, PNG o WEBP.", ex.getMessage());
    verify(almacenamiento, never()).subir(any(), any(), any());
  }

  @Test
  @DisplayName("Archivo vacío o ausente: 400")
  void archivoVacio() {
    assertThrows(ImagenInvalidaException.class,
        () -> servicio.subir(archivo("a.jpg", "image/jpeg", new byte[0]), CORREO));
    assertThrows(ImagenInvalidaException.class, () -> servicio.subir(null, CORREO));
  }

  @Test
  @DisplayName("Más de 5 MB: tamaño excedido (413) y no se sube")
  void demasiadoGrande() {
    byte[] grande = new byte[(int) ImagenProductoService.TAMANO_MAXIMO_BYTES + 1];
    System.arraycopy(JPG, 0, grande, 0, JPG.length);

    assertThrows(MaxUploadSizeExceededException.class,
        () -> servicio.subir(archivo("grande.jpg", "image/jpeg", grande), CORREO));
    verify(almacenamiento, never()).subir(any(), any(), any());
  }

  @Test
  @DisplayName("Exactamente 5 MB sí se acepta")
  void limiteExacto() {
    byte[] limite = new byte[(int) ImagenProductoService.TAMANO_MAXIMO_BYTES];
    System.arraycopy(JPG, 0, limite, 0, JPG.length);

    servicio.subir(archivo("limite.jpg", "image/jpeg", limite), CORREO);

    verify(almacenamiento).subir(any(), eq(limite), eq("image/jpeg"));
  }

  @Test
  @DisplayName("Un comprador no puede subir imágenes: 403 y no se sube")
  void comprador() {
    when(usuarioRepository.findByCorreo(CORREO))
        .thenReturn(Optional.of(usuario(TipoUsuario.COMPRADOR)));

    assertThrows(RolAgricultorInvalidoException.class,
        () -> servicio.subir(archivo("a.jpg", "image/jpeg", JPG), CORREO));
    verify(almacenamiento, never()).subir(any(), any(), any());
  }

  @Test
  @DisplayName("Usuario del token inexistente: 404")
  void usuarioInexistente() {
    when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.empty());

    assertThrows(AgricultorNoEncontradoException.class,
        () -> servicio.subir(archivo("a.jpg", "image/jpeg", JPG), CORREO));
  }

  @Test
  @DisplayName("Storage sin configurar: 503 sin intentar la subida")
  void sinConfiguracion() {
    when(almacenamiento.estaConfigurado()).thenReturn(false);

    assertThrows(AlmacenamientoNoDisponibleException.class,
        () -> servicio.subir(archivo("a.jpg", "image/jpeg", JPG), CORREO));
    verify(almacenamiento, never()).subir(any(), any(), any());
  }
}
