package com.agrovalle.dto.response;

import java.util.List;
import org.springframework.data.domain.Page;

public record PaginaRespuesta<T>(
    List<T> contenido,
    int pagina,
    int tamano,
    long totalElementos,
    int totalPaginas) {

  public static <T> PaginaRespuesta<T> de(Page<?> pagina, List<T> contenido) {
    return new PaginaRespuesta<>(
        contenido,
        pagina.getNumber(),
        pagina.getSize(),
        pagina.getTotalElements(),
        pagina.getTotalPages());
  }
}
