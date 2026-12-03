package com.agrovalle.controller;

import com.agrovalle.service.ImagenProductoService;
import java.security.Principal;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Subida de la imagen de un producto: multipart con el campo «imagen»; responde 201 con la URL. */
@RestController
@RequestMapping("/api/v1/productos/imagenes")
public class ImagenProductoController {

  private final ImagenProductoService imagenProductoService;

  public ImagenProductoController(ImagenProductoService imagenProductoService) {
    this.imagenProductoService = imagenProductoService;
  }

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<Map<String, String>> subir(
      @RequestParam("imagen") MultipartFile imagen,
      Principal principal) {

    String url = imagenProductoService.subir(imagen, principal.getName());

    return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
        "mensaje", "Imagen subida correctamente.",
        "url", url));
  }
}
