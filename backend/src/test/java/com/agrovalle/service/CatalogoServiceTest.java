package com.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.agrovalle.dto.request.CatalogoConsultaSolicitud;
import com.agrovalle.dto.response.PaginaRespuesta;
import com.agrovalle.dto.response.ProductoCatalogoRespuesta;
import com.agrovalle.enums.OrdenCatalogo;
import com.agrovalle.enums.UnidadMedida;
import com.agrovalle.exception.CategoriaNoEncontradaException;
import com.agrovalle.exception.ProductoNoEncontradoException;
import com.agrovalle.repository.CategoriaProductoRepository;
import com.agrovalle.repository.CriteriosCatalogo;
import com.agrovalle.repository.ProductoCatalogoFila;
import com.agrovalle.repository.ProductoRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/**
 * Reglas del servicio del catálogo. Lo que depende de la consulta (solo
 * productos con stock, suma de lotes, filtros y orden aplicados en la base de
 * datos) se prueba contra H2 en CatalogoConsultaRepositoryTest.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CatalogoService - catálogo de productos (HU-20)")
class CatalogoServiceTest {

  @Mock
  private ProductoRepository productoRepository;

  @Mock
  private CategoriaProductoRepository categoriaProductoRepository;

  @InjectMocks
  private CatalogoService catalogoService;

  // ---------- Datos de apoyo ----------

  private static ProductoCatalogoFila tomate() {
    return new ProductoCatalogoFila(
        7, "Tomate chonto", "Hortaliza", UnidadMedida.KILOGRAMO, new BigDecimal("2500.00"),
        "https://ejemplo.com/tomate.jpg", 1, "Hortalizas", "Finca El Paraíso", "Dagua",
        new BigDecimal("350.00"));
  }

  private static CatalogoConsultaSolicitud consulta(
      Integer pagina, Integer tamano, Integer idCategoria, String municipio, String texto,
      String orden) {
    return new CatalogoConsultaSolicitud(pagina, tamano, idCategoria, municipio, texto, orden);
  }

  private void repositorioDevuelve(List<ProductoCatalogoFila> filas, Pageable pageable, long total) {
    when(productoRepository.buscarCatalogo(any(CriteriosCatalogo.class), any(Pageable.class)))
        .thenReturn(new PageImpl<>(filas, pageable, total));
  }

  private CriteriosCatalogo criteriosEnviados() {
    ArgumentCaptor<CriteriosCatalogo> captor = ArgumentCaptor.forClass(CriteriosCatalogo.class);
    verify(productoRepository).buscarCatalogo(captor.capture(), any(Pageable.class));
    return captor.getValue();
  }

  private Pageable paginaEnviada() {
    ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
    verify(productoRepository).buscarCatalogo(any(CriteriosCatalogo.class), captor.capture());
    return captor.getValue();
  }

  // ---------- Pruebas ----------

  @Test
  @DisplayName("Mapea cada fila con los campos de la HU y la cantidad disponible sumada")
  void mapeaLosProductos() {
    repositorioDevuelve(List.of(tomate()), PageRequest.of(0, 20), 1);

    PaginaRespuesta<ProductoCatalogoRespuesta> respuesta =
        catalogoService.listar(CatalogoConsultaSolicitud.porDefecto(), true);

    assertEquals(1, respuesta.contenido().size());
    ProductoCatalogoRespuesta producto = respuesta.contenido().get(0);
    assertEquals(7, producto.idProducto());
    assertEquals("Tomate chonto", producto.nombre());
    assertEquals("Hortaliza", producto.tipoProducto());
    assertEquals(1, producto.idCategoria());
    assertEquals("Hortalizas", producto.categoria());
    assertEquals(0, new BigDecimal("2500").compareTo(producto.precio()));
    assertEquals("KILOGRAMO", producto.unidadMedida());
    assertEquals("Dagua", producto.municipio());
    assertEquals(0, new BigDecimal("350").compareTo(producto.cantidadDisponible()));
    assertEquals("Finca El Paraíso", producto.nombreAgricultor());
    assertEquals("https://ejemplo.com/tomate.jpg", producto.imagen());
  }

  @Test
  @DisplayName("El comprador puede comprar los productos del catálogo")
  void compradorPuedeComprar() {
    repositorioDevuelve(List.of(tomate()), PageRequest.of(0, 20), 1);

    assertTrue(catalogoService.listar(CatalogoConsultaSolicitud.porDefecto(), true)
        .contenido().get(0).puedeComprar());
  }

  @Test
  @DisplayName("El agricultor ve los mismos productos pero no puede comprar")
  void agricultorNoPuedeComprar() {
    repositorioDevuelve(List.of(tomate()), PageRequest.of(0, 20), 1);

    PaginaRespuesta<ProductoCatalogoRespuesta> respuesta =
        catalogoService.listar(CatalogoConsultaSolicitud.porDefecto(), false);

    assertEquals("Tomate chonto", respuesta.contenido().get(0).nombre());
    assertFalse(respuesta.contenido().get(0).puedeComprar());
  }

  @Test
  @DisplayName("Sin parámetros: primera página de 20, ordenada por nombre y sin filtros")
  void valoresPorDefecto() {
    repositorioDevuelve(List.of(), PageRequest.of(0, 20), 0);

    catalogoService.listar(CatalogoConsultaSolicitud.porDefecto(), true);

    assertEquals(PageRequest.of(0, 20), paginaEnviada());
    assertEquals(CriteriosCatalogo.sinFiltros(), criteriosEnviados());
    verifyNoInteractions(categoriaProductoRepository);
  }

  @Test
  @DisplayName("Envía la página, el tamaño y el orden pedidos")
  void enviaPaginaYOrden() {
    repositorioDevuelve(List.of(), PageRequest.of(2, 5), 0);

    catalogoService.listar(consulta(2, 5, null, null, null, "precio_desc"), true);

    assertEquals(PageRequest.of(2, 5), paginaEnviada());
    assertEquals(OrdenCatalogo.PRECIO_DESC, criteriosEnviados().orden());
  }

  @Test
  @DisplayName("Quita los espacios de los filtros y descarta los que están en blanco")
  void normalizaLosFiltros() {
    repositorioDevuelve(List.of(), PageRequest.of(0, 20), 0);

    catalogoService.listar(consulta(null, null, null, "  Dagua ", "   ", null), true);

    CriteriosCatalogo criterios = criteriosEnviados();
    assertEquals("Dagua", criterios.municipio());
    assertEquals(null, criterios.texto());
  }

  @Test
  @DisplayName("Filtra por una categoría existente")
  void filtraPorCategoriaExistente() {
    when(categoriaProductoRepository.existsById(2)).thenReturn(true);
    repositorioDevuelve(List.of(), PageRequest.of(0, 20), 0);

    catalogoService.listar(consulta(null, null, 2, null, "tomate", null), true);

    CriteriosCatalogo criterios = criteriosEnviados();
    assertEquals(2, criterios.idCategoria());
    assertEquals("tomate", criterios.texto());
  }

  @Test
  @DisplayName("Una categoría que no existe: CategoriaNoEncontradaException sin consultar productos")
  void rechazaCategoriaInexistente() {
    when(categoriaProductoRepository.existsById(99)).thenReturn(false);

    assertThrows(CategoriaNoEncontradaException.class,
        () -> catalogoService.listar(consulta(null, null, 99, null, null, null), true));

    verify(productoRepository, never()).buscarCatalogo(any(), any());
  }

  @Test
  @DisplayName("Sin coincidencias: lista vacía y total 0, no error")
  void catalogoVacio() {
    repositorioDevuelve(List.of(), PageRequest.of(0, 20), 0);

    PaginaRespuesta<ProductoCatalogoRespuesta> respuesta =
        catalogoService.listar(consulta(null, null, null, null, "aguacate", null), true);

    assertTrue(respuesta.contenido().isEmpty());
    assertEquals(0, respuesta.totalElementos());
    assertEquals(0, respuesta.totalPaginas());
  }

  @Test
  @DisplayName("Devuelve los datos de paginación de la página consultada")
  void datosDePaginacion() {
    PageRequest segunda = PageRequest.of(1, 5);
    when(productoRepository.buscarCatalogo(any(CriteriosCatalogo.class), eq(segunda)))
        .thenReturn(new PageImpl<>(List.of(tomate()), segunda, 12));

    PaginaRespuesta<ProductoCatalogoRespuesta> respuesta =
        catalogoService.listar(consulta(1, 5, null, null, null, null), true);

    assertEquals(1, respuesta.pagina());
    assertEquals(5, respuesta.tamano());
    assertEquals(12, respuesta.totalElementos());
    assertEquals(3, respuesta.totalPaginas());
  }

  // ---------- Detalle de un producto ----------

  @Test
  @DisplayName("Detalle: devuelve los datos del producto y puedeComprar según el rol")
  void detalleDelProducto() {
    when(productoRepository.buscarProductoCatalogo(7)).thenReturn(Optional.of(tomate()));

    ProductoCatalogoRespuesta comoComprador = catalogoService.obtener(7, true);
    ProductoCatalogoRespuesta comoAgricultor = catalogoService.obtener(7, false);

    assertEquals(7, comoComprador.idProducto());
    assertEquals("Tomate chonto", comoComprador.nombre());
    assertEquals("Hortaliza", comoComprador.tipoProducto());
    assertEquals("Hortalizas", comoComprador.categoria());
    assertEquals("KILOGRAMO", comoComprador.unidadMedida());
    assertEquals("Dagua", comoComprador.municipio());
    assertEquals("Finca El Paraíso", comoComprador.nombreAgricultor());
    assertEquals(0, new BigDecimal("350.00").compareTo(comoComprador.cantidadDisponible()));
    assertTrue(comoComprador.puedeComprar());
    assertFalse(comoAgricultor.puedeComprar());
  }

  @Test
  @DisplayName("Detalle: si no existe o no tiene stock, ProductoNoEncontradoException")
  void detalleInexistente() {
    when(productoRepository.buscarProductoCatalogo(99)).thenReturn(Optional.empty());

    assertThrows(ProductoNoEncontradoException.class, () -> catalogoService.obtener(99, true));
  }

  @Test
  @DisplayName("Detalle: un id que no es positivo no llega a la base de datos")
  void detalleIdNoPositivo() {
    assertThrows(ProductoNoEncontradoException.class, () -> catalogoService.obtener(0, true));
    assertThrows(ProductoNoEncontradoException.class, () -> catalogoService.obtener(-3, true));

    verifyNoInteractions(productoRepository);
  }
}
