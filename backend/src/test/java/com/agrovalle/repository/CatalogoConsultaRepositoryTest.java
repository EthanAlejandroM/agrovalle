package com.agrovalle.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.agrovalle.entity.CategoriaProducto;
import com.agrovalle.entity.CategoriaProductoFabrica;
import com.agrovalle.entity.LoteProduccion;
import com.agrovalle.entity.Producto;
import com.agrovalle.entity.Usuario;
import com.agrovalle.enums.OrdenCatalogo;
import com.agrovalle.enums.TipoDocumento;
import com.agrovalle.enums.TipoUsuario;
import com.agrovalle.enums.UnidadMedida;
import jakarta.persistence.EntityManagerFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

/**
 * Consulta del catálogo contra una base de datos real (H2 embebida): solo
 * productos con stock, suma de lotes, filtros, orden, paginación y número de
 * sentencias por página (HU-20, T-20.2 y T-20.10).
 */
@DataJpaTest
@DisplayName("ProductoRepository.buscarCatalogo - consulta del catálogo (HU-20)")
class CatalogoConsultaRepositoryTest {

  private static final PageRequest PRIMERA_PAGINA = PageRequest.of(0, 20);

  @Autowired
  private ProductoRepository productoRepository;

  @Autowired
  private TestEntityManager em;

  @Autowired
  private EntityManagerFactory entityManagerFactory;

  private CategoriaProducto hortalizas;
  private CategoriaProducto frutas;
  private Usuario agricultorDagua;
  private Usuario agricultorCali;
  private int consecutivo;

  @BeforeEach
  void prepararDatosBase() {
    hortalizas = em.persist(CategoriaProductoFabrica.crear(1, "Hortalizas", "Pruebas"));
    frutas = em.persist(CategoriaProductoFabrica.crear(2, "Frutas", "Pruebas"));
    agricultorDagua = em.persist(agricultor("Finca El Paraíso", "Dagua"));
    agricultorCali = em.persist(agricultor("Huerta La Esperanza", "Cali"));
  }

  // ---------- Datos de apoyo ----------

  private Usuario agricultor(String nombre, String municipio) {
    consecutivo++;
    Usuario usuario = new Usuario();
    usuario.setNombre(nombre);
    usuario.setUbicacionValle(municipio);
    usuario.setTipoDocumento(TipoDocumento.CC);
    usuario.setDocumento("90400" + consecutivo);
    usuario.setRol(TipoUsuario.AGRICULTOR);
    usuario.setFechaRegistro(LocalDate.now());
    usuario.setTelefono("3001234567");
    usuario.setCorreo("agricultor" + consecutivo + "@agrovalle.test");
    usuario.setContrasenaHash("hash-secreto");
    return usuario;
  }

  private Producto producto(
      String nombre, String precio, CategoriaProducto categoria, Usuario agricultor) {
    Producto producto = new Producto();
    producto.setNombre(nombre);
    producto.setTipoProducto("Hortaliza");
    producto.setUnidadMedida(UnidadMedida.KILOGRAMO);
    producto.setPrecio(new BigDecimal(precio));
    producto.setImagen("https://ejemplo.com/" + consecutivo + ".jpg");
    producto.setCategoria(categoria);
    producto.setAgricultor(agricultor);
    return em.persist(producto);
  }

  private void lote(Producto producto, String disponible) {
    consecutivo++;
    LoteProduccion lote = new LoteProduccion();
    lote.setCodigoLote("LOTE-" + consecutivo);
    lote.setProducto(producto);
    lote.setFechaCosecha(LocalDate.now().minusDays(1));
    lote.setCantidadProducida(new BigDecimal("1000"));
    lote.setCantidadDisponible(new BigDecimal(disponible));
    lote.setUbicacionLote("Finca, vereda 1");
    em.persist(lote);
  }

  /** Producto con un solo lote de {@code disponible} unidades. */
  private Producto conStock(
      String nombre, String precio, CategoriaProducto categoria, Usuario agricultor,
      String disponible) {
    Producto producto = producto(nombre, precio, categoria, agricultor);
    lote(producto, disponible);
    return producto;
  }

  private Page<ProductoCatalogoFila> buscar(CriteriosCatalogo criterios) {
    em.flush();
    em.clear();
    return productoRepository.buscarCatalogo(criterios, PRIMERA_PAGINA);
  }

  private Page<ProductoCatalogoFila> buscarTodo() {
    return buscar(CriteriosCatalogo.sinFiltros());
  }

  private static List<String> nombres(Page<ProductoCatalogoFila> pagina) {
    return pagina.getContent().stream().map(ProductoCatalogoFila::nombre).toList();
  }

  private static CriteriosCatalogo conTexto(String texto) {
    return new CriteriosCatalogo(null, null, texto, OrdenCatalogo.NOMBRE_ASC);
  }

  private static CriteriosCatalogo ordenadoPor(OrdenCatalogo orden) {
    return new CriteriosCatalogo(null, null, null, orden);
  }

  // ---------- Stock (V-20.3, V-20.4) ----------

  @Nested
  @DisplayName("Stock disponible")
  class Stock {

    @Test
    @DisplayName("La cantidad disponible es la suma de los lotes con existencias")
    void sumaLosLotes() {
      Producto tomate = producto("Tomate chonto", "2500", hortalizas, agricultorDagua);
      lote(tomate, "10.50");
      lote(tomate, "5");
      lote(tomate, "0");

      List<ProductoCatalogoFila> filas = buscarTodo().getContent();

      assertEquals(1, filas.size());
      assertEquals(0, new BigDecimal("15.50").compareTo(filas.get(0).cantidadDisponible()));
    }

    @Test
    @DisplayName("No aparecen productos sin lotes ni con todos sus lotes agotados")
    void excluyeProductosSinStock() {
      conStock("Tomate chonto", "2500", hortalizas, agricultorDagua, "10");
      producto("Cebolla larga", "1800", hortalizas, agricultorDagua);
      conStock("Papa criolla", "3000", hortalizas, agricultorDagua, "0");

      Page<ProductoCatalogoFila> pagina = buscarTodo();

      assertEquals(List.of("Tomate chonto"), nombres(pagina));
      assertEquals(1, pagina.getTotalElements());
    }

    @Test
    @DisplayName("Un producto con un lote agotado y otro con existencias sí aparece")
    void incluyeProductoConAlgunLoteDisponible() {
      Producto mango = producto("Mango", "4000", frutas, agricultorCali);
      lote(mango, "0");
      lote(mango, "7");

      List<ProductoCatalogoFila> filas = buscarTodo().getContent();

      assertEquals(1, filas.size());
      assertEquals(0, new BigDecimal("7").compareTo(filas.get(0).cantidadDisponible()));
    }

    @Test
    @DisplayName("Sin productos con stock devuelve una página vacía")
    void catalogoVacio() {
      producto("Cebolla larga", "1800", hortalizas, agricultorDagua);

      Page<ProductoCatalogoFila> pagina = buscarTodo();

      assertTrue(pagina.isEmpty());
      assertEquals(0, pagina.getTotalElements());
    }
  }

  // ---------- Datos de la fila (V-20.5) ----------

  @Test
  @DisplayName("La fila trae producto, categoría, municipio y nombre del agricultor")
  void mapeaLosDatosDeLaFila() {
    Producto tomate = conStock("Tomate chonto", "2500", hortalizas, agricultorDagua, "500");

    ProductoCatalogoFila fila = buscarTodo().getContent().get(0);

    assertEquals(tomate.getIdProducto(), fila.idProducto());
    assertEquals("Tomate chonto", fila.nombre());
    assertEquals("Hortaliza", fila.tipoProducto());
    assertEquals(UnidadMedida.KILOGRAMO, fila.unidadMedida());
    assertEquals(0, new BigDecimal("2500").compareTo(fila.precio()));
    assertEquals(tomate.getImagen(), fila.imagen());
    assertEquals(1, fila.idCategoria());
    assertEquals("Hortalizas", fila.categoria());
    assertEquals("Finca El Paraíso", fila.nombreAgricultor());
    assertEquals("Dagua", fila.municipio());
    assertEquals(0, new BigDecimal("500").compareTo(fila.cantidadDisponible()));
  }

  // ---------- Filtros ----------

  @Nested
  @DisplayName("Filtros")
  class Filtros {

    @BeforeEach
    void publicar() {
      conStock("Tomate chonto", "2500", hortalizas, agricultorDagua, "10");
      conStock("Tomate de árbol", "3200", frutas, agricultorCali, "10");
      conStock("Mango", "4000", frutas, agricultorDagua, "10");
    }

    @Test
    @DisplayName("Por categoría")
    void porCategoria() {
      Page<ProductoCatalogoFila> pagina = buscar(
          new CriteriosCatalogo(frutas.getIdCategoria(), null, null, OrdenCatalogo.NOMBRE_ASC));

      assertEquals(List.of("Mango", "Tomate de árbol"), nombres(pagina));
      assertEquals(2, pagina.getTotalElements());
    }

    @Test
    @DisplayName("Por municipio, sin distinguir mayúsculas")
    void porMunicipio() {
      Page<ProductoCatalogoFila> pagina = buscar(
          new CriteriosCatalogo(null, "DAGUA", null, OrdenCatalogo.NOMBRE_ASC));

      assertEquals(List.of("Mango", "Tomate chonto"), nombres(pagina));
    }

    @Test
    @DisplayName("Por texto contenido en el nombre, sin distinguir mayúsculas")
    void porTexto() {
      assertEquals(List.of("Tomate chonto", "Tomate de árbol"), nombres(buscar(conTexto("TOMA"))));
      assertEquals(List.of("Tomate de árbol"), nombres(buscar(conTexto("de ár"))));
    }

    @Test
    @DisplayName("Los filtros se combinan")
    void filtrosCombinados() {
      Page<ProductoCatalogoFila> pagina = buscar(new CriteriosCatalogo(
          frutas.getIdCategoria(), "cali", "tomate", OrdenCatalogo.NOMBRE_ASC));

      assertEquals(List.of("Tomate de árbol"), nombres(pagina));
      assertEquals(1, pagina.getTotalElements());
    }

    @Test
    @DisplayName("Si nada coincide devuelve una página vacía")
    void sinCoincidencias() {
      assertTrue(buscar(conTexto("aguacate")).isEmpty());
    }
  }

  @Nested
  @DisplayName("Comodines del LIKE (V-20.11)")
  class Comodines {

    @BeforeEach
    void publicar() {
      conStock("Tomate chonto", "2500", hortalizas, agricultorDagua, "10");
      conStock("Café 100% natural", "18000", hortalizas, agricultorDagua, "10");
      conStock("Panela_bloque", "5000", hortalizas, agricultorDagua, "10");
      conStock("Miel !pura", "9000", hortalizas, agricultorDagua, "10");
    }

    @Test
    @DisplayName("Un % se busca como texto y no como comodín")
    void porcentajeLiteral() {
      assertEquals(List.of("Café 100% natural"), nombres(buscar(conTexto("%"))));
      assertEquals(List.of("Café 100% natural"), nombres(buscar(conTexto("100%"))));
    }

    @Test
    @DisplayName("Un _ se busca como texto y no como comodín de un carácter")
    void guionBajoLiteral() {
      assertEquals(List.of("Panela_bloque"), nombres(buscar(conTexto("_"))));
      assertTrue(buscar(conTexto("t_mate")).isEmpty());
    }

    @Test
    @DisplayName("El carácter de escape también se busca como texto")
    void escapeLiteral() {
      assertEquals(List.of("Miel !pura"), nombres(buscar(conTexto("!p"))));
    }

    @Test
    @DisplayName("escaparLike antepone el escape a %, _ y !")
    void escaparLike() {
      assertEquals("100!%!_a!!b", CatalogoConsultaRepositoryImpl.escaparLike("100%_a!b"));
    }
  }

  // ---------- Orden (V-20.9) ----------

  @Nested
  @DisplayName("Orden")
  class Orden {

    @BeforeEach
    void publicar() {
      conStock("Mango", "4000", frutas, agricultorCali, "10");
      conStock("Aguacate", "6000", frutas, agricultorCali, "10");
      conStock("Tomate chonto", "2500", hortalizas, agricultorDagua, "10");
    }

    @Test
    @DisplayName("Por nombre ascendente (por defecto) y descendente")
    void porNombre() {
      assertEquals(List.of("Aguacate", "Mango", "Tomate chonto"),
          nombres(buscar(ordenadoPor(OrdenCatalogo.NOMBRE_ASC))));
      assertEquals(List.of("Tomate chonto", "Mango", "Aguacate"),
          nombres(buscar(ordenadoPor(OrdenCatalogo.NOMBRE_DESC))));
    }

    @Test
    @DisplayName("Por precio ascendente y descendente")
    void porPrecio() {
      assertEquals(List.of("Tomate chonto", "Mango", "Aguacate"),
          nombres(buscar(ordenadoPor(OrdenCatalogo.PRECIO_ASC))));
      assertEquals(List.of("Aguacate", "Mango", "Tomate chonto"),
          nombres(buscar(ordenadoPor(OrdenCatalogo.PRECIO_DESC))));
    }

    @Test
    @DisplayName("Con el mismo precio desempata por id para que la paginación sea estable")
    void desempatePorId() {
      Producto primero = conStock("Lulo", "4000", frutas, agricultorCali, "10");
      Producto segundo = conStock("Guayaba", "4000", frutas, agricultorCali, "10");

      List<Integer> ids = buscar(ordenadoPor(OrdenCatalogo.PRECIO_DESC)).getContent().stream()
          .filter(fila -> fila.precio().compareTo(new BigDecimal("4000")) == 0)
          .map(ProductoCatalogoFila::idProducto)
          .toList();

      assertEquals(3, ids.size());
      assertTrue(ids.indexOf(primero.getIdProducto()) < ids.indexOf(segundo.getIdProducto()));
    }
  }

  // ---------- Paginación (V-20.8) ----------

  @Test
  @DisplayName("Pagina los resultados y cuenta productos, no lotes")
  void pagina() {
    for (int i = 0; i < 5; i++) {
      Producto producto = producto("Producto " + i, "1000", hortalizas, agricultorDagua);
      lote(producto, "3");
      lote(producto, "4");
    }
    em.flush();
    em.clear();

    Page<ProductoCatalogoFila> segunda = productoRepository.buscarCatalogo(
        CriteriosCatalogo.sinFiltros(), PageRequest.of(1, 2));

    assertEquals(List.of("Producto 2", "Producto 3"), nombres(segunda));
    assertEquals(5, segunda.getTotalElements());
    assertEquals(3, segunda.getTotalPages());
    assertEquals(0, new BigDecimal("7").compareTo(segunda.getContent().get(0).cantidadDisponible()));
  }

  // ---------- Volumen y número de consultas (T-20.10) ----------

  @Nested
  @DisplayName("Volumen de datos")
  class Volumen {

    private static final int PRODUCTOS = 300;

    private Statistics estadisticas;

    @BeforeEach
    void publicarMuchos() {
      for (int i = 0; i < PRODUCTOS; i++) {
        Usuario agricultor = i % 2 == 0 ? agricultorDagua : agricultorCali;
        CategoriaProducto categoria = i % 3 == 0 ? frutas : hortalizas;
        Producto producto = producto("Producto %03d".formatted(i), "1000", categoria, agricultor);
        lote(producto, "5");
        lote(producto, "0");
        lote(producto, "2");
      }
      em.flush();
      em.clear();

      estadisticas = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
      estadisticas.setStatisticsEnabled(true);
      estadisticas.clear();
    }

    private long sentenciasAl(CriteriosCatalogo criterios, PageRequest pagina) {
      estadisticas.clear();
      Page<ProductoCatalogoFila> resultado = productoRepository.buscarCatalogo(criterios, pagina);
      // Recorrer el contenido no debe disparar consultas perezosas.
      resultado.getContent().forEach(fila -> fila.nombreAgricultor().length());
      return estadisticas.getPrepareStatementCount();
    }

    @Test
    @DisplayName("Una consulta para la página y otra para el total, sin importar el tamaño")
    void sentenciasConstantes() {
      assertEquals(2, sentenciasAl(CriteriosCatalogo.sinFiltros(), PageRequest.of(0, 1)));
      assertEquals(2, sentenciasAl(CriteriosCatalogo.sinFiltros(), PageRequest.of(0, 20)));
      assertEquals(2, sentenciasAl(CriteriosCatalogo.sinFiltros(), PageRequest.of(3, 50)));
    }

    @Test
    @DisplayName("Si la primera página no se llena, no se ejecuta el conteo")
    void omiteElConteo() {
      CriteriosCatalogo pocos = new CriteriosCatalogo(
          null, null, "producto 00", OrdenCatalogo.NOMBRE_ASC);

      assertEquals(1, sentenciasAl(pocos, PageRequest.of(0, 50)));
    }

    @Test
    @DisplayName("Con volumen, el total y el stock agregado siguen siendo correctos")
    void totalesConVolumen() {
      Page<ProductoCatalogoFila> pagina = productoRepository.buscarCatalogo(
          new CriteriosCatalogo(frutas.getIdCategoria(), "dagua", null, OrdenCatalogo.NOMBRE_ASC),
          PageRequest.of(0, 50));

      // Frutas: i % 3 == 0; Dagua: i par -> i % 6 == 0 -> 50 productos de 300.
      assertEquals(50, pagina.getTotalElements());
      assertTrue(pagina.getContent().stream()
          .allMatch(fila -> fila.cantidadDisponible().compareTo(new BigDecimal("7")) == 0));
    }
  }

  // ---------- Detalle de un producto ----------

  @Nested
  @DisplayName("Detalle de un producto (buscarProductoCatalogo)")
  class Detalle {

    private Optional<ProductoCatalogoFila> detalle(Producto producto) {
      return detalle(producto.getIdProducto());
    }

    private Optional<ProductoCatalogoFila> detalle(Integer idProducto) {
      em.flush();
      em.clear();
      return productoRepository.buscarProductoCatalogo(idProducto);
    }

    @Test
    @DisplayName("Trae los mismos datos del listado con la suma de los lotes con existencias")
    void traeLosDatosYElStock() {
      Producto tomate = producto("Tomate chonto", "2500", hortalizas, agricultorDagua);
      lote(tomate, "10.50");
      lote(tomate, "5");
      lote(tomate, "0");
      conStock("Mango", "4000", frutas, agricultorCali, "7");

      ProductoCatalogoFila fila = detalle(tomate).orElseThrow();

      assertEquals(tomate.getIdProducto(), fila.idProducto());
      assertEquals("Tomate chonto", fila.nombre());
      assertEquals("Hortaliza", fila.tipoProducto());
      assertEquals(UnidadMedida.KILOGRAMO, fila.unidadMedida());
      assertEquals(0, new BigDecimal("2500").compareTo(fila.precio()));
      assertEquals("Hortalizas", fila.categoria());
      assertEquals("Finca El Paraíso", fila.nombreAgricultor());
      assertEquals("Dagua", fila.municipio());
      assertEquals(0, new BigDecimal("15.50").compareTo(fila.cantidadDisponible()));
    }

    @Test
    @DisplayName("Un producto sin lotes o con todos sus lotes agotados no se encuentra")
    void sinStockNoSeEncuentra() {
      Producto cebolla = producto("Cebolla larga", "1800", hortalizas, agricultorDagua);
      Producto papa = conStock("Papa criolla", "3000", hortalizas, agricultorDagua, "0");

      assertTrue(detalle(cebolla).isEmpty());
      assertTrue(detalle(papa).isEmpty());
    }

    @Test
    @DisplayName("Un id que no existe no se encuentra")
    void idInexistente() {
      conStock("Tomate chonto", "2500", hortalizas, agricultorDagua, "10");

      assertTrue(detalle(999_999).isEmpty());
    }
  }
}
