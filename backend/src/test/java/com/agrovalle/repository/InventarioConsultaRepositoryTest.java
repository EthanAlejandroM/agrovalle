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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

/**
 * Consulta del inventario del agricultor contra H2: solo sus productos, con y
 * sin stock, suma de lotes, filtros, orden y paginación.
 */
@DataJpaTest
@DisplayName("ProductoRepository.buscarInventario - inventario del agricultor")
class InventarioConsultaRepositoryTest {

  private static final PageRequest PRIMERA_PAGINA = PageRequest.of(0, 20);

  @Autowired
  private ProductoRepository productoRepository;

  @Autowired
  private TestEntityManager em;

  private CategoriaProducto hortalizas;
  private CategoriaProducto frutas;
  private Usuario finca;
  private Usuario huerta;
  private int consecutivo;

  @BeforeEach
  void prepararDatosBase() {
    hortalizas = em.persist(CategoriaProductoFabrica.crear(1, "Hortalizas", "Pruebas"));
    frutas = em.persist(CategoriaProductoFabrica.crear(2, "Frutas", "Pruebas"));
    finca = em.persist(agricultor("Finca El Paraíso", "Dagua"));
    huerta = em.persist(agricultor("Huerta La Esperanza", "Cali"));
  }

  // ---------- Datos de apoyo ----------

  private Usuario agricultor(String nombre, String municipio) {
    consecutivo++;
    Usuario usuario = new Usuario();
    usuario.setNombre(nombre);
    usuario.setUbicacionValle(municipio);
    usuario.setTipoDocumento(TipoDocumento.CC);
    usuario.setDocumento("90600" + consecutivo);
    usuario.setRol(TipoUsuario.AGRICULTOR);
    usuario.setFechaRegistro(LocalDate.now());
    usuario.setTelefono("3001234567");
    usuario.setCorreo("inventario" + consecutivo + "@agrovalle.test");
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
    producto.setImagen("https://ejemplo.com/" + nombre + ".jpg");
    producto.setCategoria(categoria);
    producto.setAgricultor(agricultor);
    return em.persist(producto);
  }

  private void lote(Producto producto, String disponible) {
    consecutivo++;
    LoteProduccion lote = new LoteProduccion();
    lote.setCodigoLote("INV-" + consecutivo);
    lote.setProducto(producto);
    lote.setFechaCosecha(LocalDate.now().minusDays(1));
    lote.setCantidadProducida(new BigDecimal("1000"));
    lote.setCantidadDisponible(new BigDecimal(disponible));
    lote.setUbicacionLote("Finca, vereda 1");
    em.persist(lote);
  }

  private Page<ProductoInventarioFila> buscar(Usuario agricultor, CriteriosCatalogo criterios) {
    em.flush();
    em.clear();
    return productoRepository.buscarInventario(agricultor.getId(), criterios, PRIMERA_PAGINA);
  }

  private Page<ProductoInventarioFila> inventarioDe(Usuario agricultor) {
    return buscar(agricultor, CriteriosCatalogo.sinFiltros());
  }

  private static List<String> nombres(Page<ProductoInventarioFila> pagina) {
    return pagina.getContent().stream().map(ProductoInventarioFila::nombre).toList();
  }

  private static ProductoInventarioFila fila(Page<ProductoInventarioFila> pagina, String nombre) {
    return pagina.getContent().stream()
        .filter(f -> f.nombre().equals(nombre))
        .findFirst()
        .orElseThrow(() -> new AssertionError("No aparece " + nombre));
  }

  // ---------- Pruebas ----------

  @Test
  @DisplayName("Solo aparecen los productos del agricultor consultado")
  void soloLosProductosPropios() {
    lote(producto("Tomate chonto", "2500", hortalizas, finca), "10");
    lote(producto("Mango tommy", "4000", frutas, huerta), "8");

    assertEquals(List.of("Tomate chonto"), nombres(inventarioDe(finca)));
    assertEquals(List.of("Mango tommy"), nombres(inventarioDe(huerta)));
  }

  @Test
  @DisplayName("Los productos sin lotes o con todos sus lotes agotados aparecen con stock 0")
  void incluyeAgotadosConStockCero() {
    producto("Cebolla larga", "1800", hortalizas, finca);
    Producto papa = producto("Papa criolla", "3000", hortalizas, finca);
    lote(papa, "0");

    Page<ProductoInventarioFila> pagina = inventarioDe(finca);

    assertEquals(2, pagina.getTotalElements());
    assertEquals(0, BigDecimal.ZERO.compareTo(fila(pagina, "Cebolla larga").cantidadDisponible()));
    assertEquals(0, BigDecimal.ZERO.compareTo(fila(pagina, "Papa criolla").cantidadDisponible()));
  }

  @Test
  @DisplayName("El stock es la suma de los lotes con existencias")
  void sumaLosLotesConExistencias() {
    Producto tomate = producto("Tomate chonto", "2500", hortalizas, finca);
    lote(tomate, "10.50");
    lote(tomate, "5");
    lote(tomate, "0");

    ProductoInventarioFila fila = inventarioDe(finca).getContent().get(0);

    assertEquals(0, new BigDecimal("15.50").compareTo(fila.cantidadDisponible()));
    assertEquals("Hortalizas", fila.categoria());
    assertEquals(UnidadMedida.KILOGRAMO, fila.unidadMedida());
    assertEquals(0, new BigDecimal("2500").compareTo(fila.precio()));
  }

  @Test
  @DisplayName("Filtra por categoría y por texto sin distinguir mayúsculas")
  void filtros() {
    lote(producto("Tomate chonto", "2500", hortalizas, finca), "10");
    producto("Tomate de árbol", "3200", frutas, finca);
    lote(producto("Mango tommy", "4000", frutas, finca), "8");

    assertEquals(List.of("Mango tommy", "Tomate de árbol"), nombres(buscar(finca,
        new CriteriosCatalogo(frutas.getIdCategoria(), null, null, OrdenCatalogo.NOMBRE_ASC))));
    assertEquals(List.of("Tomate chonto", "Tomate de árbol"), nombres(buscar(finca,
        new CriteriosCatalogo(null, null, "TOMATE", OrdenCatalogo.NOMBRE_ASC))));
    assertEquals(List.of("Tomate de árbol"), nombres(buscar(finca,
        new CriteriosCatalogo(frutas.getIdCategoria(), null, "tomate", OrdenCatalogo.NOMBRE_ASC))));
  }

  @Test
  @DisplayName("Los comodines % y _ se buscan como texto")
  void comodinesLiterales() {
    producto("Ají 100% natural", "5000", hortalizas, finca);
    producto("Ají picante", "4000", hortalizas, finca);

    assertEquals(List.of("Ají 100% natural"), nombres(buscar(finca,
        new CriteriosCatalogo(null, null, "%", OrdenCatalogo.NOMBRE_ASC))));
  }

  @Test
  @DisplayName("Ordena por precio de mayor a menor")
  void ordenPorPrecio() {
    producto("Tomate chonto", "2500", hortalizas, finca);
    producto("Mango tommy", "4000", frutas, finca);
    producto("Cebolla larga", "1800", hortalizas, finca);

    assertEquals(List.of("Mango tommy", "Tomate chonto", "Cebolla larga"), nombres(buscar(finca,
        new CriteriosCatalogo(null, null, null, OrdenCatalogo.PRECIO_DESC))));
  }

  @Test
  @DisplayName("Pagina y cuenta el total de productos del agricultor")
  void pagina() {
    for (int i = 1; i <= 5; i++) {
      lote(producto("Producto " + i, "1000", hortalizas, finca), String.valueOf(i));
    }
    producto("Producto de otro", "1000", hortalizas, huerta);
    em.flush();
    em.clear();

    Page<ProductoInventarioFila> segunda = productoRepository.buscarInventario(
        finca.getId(), CriteriosCatalogo.sinFiltros(), PageRequest.of(1, 2));

    assertEquals(List.of("Producto 3", "Producto 4"), nombres(segunda));
    assertEquals(5, segunda.getTotalElements());
    assertEquals(3, segunda.getTotalPages());
  }

  @Test
  @DisplayName("Un agricultor sin productos recibe una página vacía")
  void sinProductos() {
    lote(producto("Mango tommy", "4000", frutas, huerta), "8");

    Page<ProductoInventarioFila> pagina = inventarioDe(finca);

    assertTrue(pagina.isEmpty());
    assertEquals(0, pagina.getTotalElements());
  }
}
