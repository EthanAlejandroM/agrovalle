package com.agrovalle.service;

import com.agrovalle.entity.Usuario;
import com.agrovalle.enums.FormatoImagen;
import com.agrovalle.enums.TipoUsuario;
import com.agrovalle.exception.AgricultorNoEncontradoException;
import com.agrovalle.exception.AlmacenamientoNoDisponibleException;
import com.agrovalle.exception.ImagenInvalidaException;
import com.agrovalle.exception.RolAgricultorInvalidoException;
import com.agrovalle.repository.UsuarioRepository;
import java.io.IOException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

/**
 * Sube la imagen de un producto a Supabase Storage y devuelve su URL pública
 * (T-02.15, decisión O-15 del Sprint 5). La URL se guarda después en la
 * columna {@code producto.imagen} al publicar o editar el producto, así que no
 * cambia la base de datos.
 */
@Service
public class ImagenProductoService {

  /** 5 MB; coincide con {@code spring.servlet.multipart.max-file-size}. */
  public static final long TAMANO_MAXIMO_BYTES = 5L * 1024 * 1024;

  private final UsuarioRepository usuarioRepository;
  private final SupabaseStorageClient almacenamiento;

  public ImagenProductoService(
      UsuarioRepository usuarioRepository,
      SupabaseStorageClient almacenamiento) {
    this.usuarioRepository = usuarioRepository;
    this.almacenamiento = almacenamiento;
  }

  /**
   * Valida y sube la imagen.
   *
   * @param archivo           archivo recibido en el campo {@code imagen}
   * @param correoAutenticado correo (subject del token) de quien la sube
   * @return URL pública de la imagen
   */
  public String subir(MultipartFile archivo, String correoAutenticado) {
    Usuario agricultor = usuarioRepository.findByCorreo(correoAutenticado)
        .orElseThrow(() -> new AgricultorNoEncontradoException(
            "El usuario autenticado no existe."));

    if (agricultor.getRol() != TipoUsuario.AGRICULTOR) {
      throw new RolAgricultorInvalidoException(
          "Solo un agricultor puede subir imágenes de productos.");
    }

    if (archivo == null || archivo.isEmpty()) {
      throw new ImagenInvalidaException("Debe adjuntar una imagen.");
    }
    // Spring ya corta los archivos más grandes; esto cubre un cambio en esa
    // configuración.
    if (archivo.getSize() > TAMANO_MAXIMO_BYTES) {
      throw new MaxUploadSizeExceededException(TAMANO_MAXIMO_BYTES);
    }

    byte[] contenido = leer(archivo);
    FormatoImagen formato = FormatoImagen.detectar(contenido)
        .orElseThrow(() -> new ImagenInvalidaException(
            "La imagen debe ser JPG, PNG o WEBP."));

    if (!almacenamiento.estaConfigurado()) {
      throw new AlmacenamientoNoDisponibleException(
          "El almacenamiento de imágenes no está disponible. Intente de nuevo más tarde.");
    }

    // Carpeta por agricultor y nombre único: dos imágenes nunca se pisan.
    String ruta = agricultor.getId() + "/" + UUID.randomUUID() + "." + formato.getExtension();
    return almacenamiento.subir(ruta, contenido, formato.getTipoContenido());
  }

  private static byte[] leer(MultipartFile archivo) {
    try {
      return archivo.getBytes();
    } catch (IOException ex) {
      throw new ImagenInvalidaException("No fue posible leer la imagen.");
    }
  }
}
