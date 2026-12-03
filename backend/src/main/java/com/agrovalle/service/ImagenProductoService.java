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

/** Valida la imagen de un producto y la sube a Supabase Storage. */
@Service
public class ImagenProductoService {

  /** Igual que spring.servlet.multipart.max-file-size. */
  public static final long TAMANO_MAXIMO_BYTES = 5L * 1024 * 1024;

  private final UsuarioRepository usuarioRepository;
  private final SupabaseStorageClient almacenamiento;

  public ImagenProductoService(
      UsuarioRepository usuarioRepository,
      SupabaseStorageClient almacenamiento) {
    this.usuarioRepository = usuarioRepository;
    this.almacenamiento = almacenamiento;
  }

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
