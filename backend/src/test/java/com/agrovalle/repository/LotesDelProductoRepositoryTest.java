package com.agrovalle.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.agrovalle.entity.CategoriaProducto;
import com.agrovalle.entity.CategoriaProductoFabrica;
import com.agrovalle.entity.EstadoTrazabilidad;
import com.agrovalle.entity.LoteProduccion;
import com.agrovalle.entity.Producto;
import com.agrovalle.entity.Usuario;
import com.agrovalle.enums.EstadoLote;
import com.agrovalle.enums.TipoDocumento;
import com.agrovalle.enums.TipoUsuario;
import com.agrovalle.enums.UnidadMedida;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

/**
 * Consultas de T-13.24 contra H2: los lotes de un producto y el historial de
 * trazabilidad de varios lotes en una sola consulta.
 */
@DataJpaTest
@DisplayName("Lotes de un producto y su trazabilidad (T-13.24)")
class LotesDelProductoRepositoryTest {

  private static final OffsetDateTime BASE = OffsetDateTime.parse("2026-12-01T10:00:00-05:00");

  @Autowired
  private LoteProduccionRepository loteProduccionRepository;

  @Autowired
  private EstadoTrazabilidadRepository estadoTrazabilidadRepository;

  @Autowired
  private TestEntityManager em;

  private Producto maiz;
  private Producto tomate;
  private int consecutivo;

  @BeforeEach
  void prepararDatos() {
    CategoriaProducto verduras = em.persist(CategoriaProductoFabrica.crear(2, "Verduras", "Pruebas"));
    Usuario finca = em.persist(agricultor());
    maiz = em.persist(producto("Maíz", verduras, finca));
    tomate = em.persist(producto("Tomate", verduras, finca));
  }

  private Usuario agricultor() {
    Usuario usuario = new Usuario();
    usuario.setNombre("Finca La Esperanza");
    usuario.setUbicacionValle("Palmira");
    usuario.setTipoDocumento(TipoDocumento.CC);
    usuario.setDocumento("90700001");
    usuario.setRol(TipoUsuario.AGRICULTOR);
    usuario.setFechaRegistro(LocalDate.now());
    usuario.setTelefono("3001234567");
    usuario.setCorreo("lotes@agrovalle.test");
    usuario.setContrasenaHash("hash-secreto");
    return usuario;
  }

  private static Producto producto(String nombre, CategoriaProducto categoria, Usuario agricultor) {
    Producto producto = new Producto();
    producto.setNombre(nombre);
    producto.setTipoProducto("Dulce");
    producto.setUnidadMedida(UnidadMedida.KILOGRAMO);
    producto.setPrecio(new BigDecimal("5000"));
    producto.setImagen("https://ejemplo.com/" + nombre + ".jpg");
    producto.setCategoria(categoria);
    producto.setAgricultor(agricultor);
    return producto;
  }

  private LoteProduccion lote(Producto producto, String disponible) {
    consecutivo++;
    LoteProduccion lote = new LoteProduccion();
    lote.setCodigoLote("LOT-" + consecutivo);
    lote.setProducto(producto);
    lote.setFechaCosecha(LocalDate.now().minusDays(consecutivo));
    lote.setCantidadProducida(new BigDecimal("500"));
    lote.setCantidadDisponible(new BigDecimal(disponible));
    lote.setUbicacionLote("Vereda La Elvira, Palmira");
    return em.persist(lote);
  }

  private void registro(LoteProduccion lote, EstadoLote estado, int minuto) {
    EstadoTrazabilidad registro = new EstadoTrazabilidad();
    registro.setLote(lote);
    registro.setEstadoLote(estado);
    registro.setFechaHora(BASE.plusMinutes(minuto));
    registro.setDescripcion("Prueba");
    em.persist(registro);
  }

  @Test
  @DisplayName("lotesDelProducto: solo los lotes de ese producto, del más antiguo al más reciente")
  void lotesDelProducto() {
    LoteProduccion primero = lote(maiz, "5");
    lote(tomate, "10");
    LoteProduccion segundo = lote(maiz, "0");
    em.flush();
    em.clear();

    List<Integer> ids = loteProduccionRepository.lotesDelProducto(maiz.getIdProducto()).stream()
        .map(LoteProduccion::getIdLote)
        .toList();

    assertEquals(List.of(primero.getIdLote(), segundo.getIdLote()), ids);
  }

  @Test
  @DisplayName("historialDeLotes: del registro más reciente al más antiguo, solo de los lotes pedidos")
  void historialDeLotes() {
    LoteProduccion uno = lote(maiz, "0");
    LoteProduccion dos = lote(maiz, "5");
    LoteProduccion otro = lote(tomate, "10");
    registro(uno, EstadoLote.DISPONIBLE, 0);
    registro(uno, EstadoLote.AGOTADO, 30);
    registro(dos, EstadoLote.DISPONIBLE, 10);
    registro(otro, EstadoLote.DISPONIBLE, 40);
    em.flush();
    em.clear();

    List<EstadoTrazabilidad> historial =
        estadoTrazabilidadRepository.historialDeLotes(List.of(uno.getIdLote(), dos.getIdLote()));

    assertEquals(3, historial.size());
    assertEquals(EstadoLote.AGOTADO, historial.get(0).getEstadoLote());
    assertEquals(uno.getIdLote(), historial.get(0).getLote().getIdLote());
    assertEquals(dos.getIdLote(), historial.get(1).getLote().getIdLote());
    assertEquals(EstadoLote.DISPONIBLE, historial.get(2).getEstadoLote());
  }
}
