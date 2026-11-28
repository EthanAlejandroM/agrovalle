package com.agrovalle.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.agrovalle.dto.request.ActualizarLoteSolicitud;
import com.agrovalle.dto.request.AgregarItemSolicitud;
import com.agrovalle.dto.request.RealizarPedidoSolicitud;
import com.agrovalle.dto.response.PedidoRespuesta;
import com.agrovalle.entity.CategoriaProductoFabrica;
import com.agrovalle.entity.DetalleLote;
import com.agrovalle.entity.LoteProduccion;
import com.agrovalle.entity.Producto;
import com.agrovalle.entity.Usuario;
import com.agrovalle.enums.EstadoLote;
import com.agrovalle.enums.EstadoPedido;
import com.agrovalle.enums.TipoDocumento;
import com.agrovalle.enums.TipoUsuario;
import com.agrovalle.enums.UnidadMedida;
import com.agrovalle.exception.CarritoConcurrenteException;
import com.agrovalle.exception.CarritoVacioException;
import com.agrovalle.exception.EstadoPedidoInvalidoException;
import com.agrovalle.exception.ProductoNoDisponibleException;
import com.agrovalle.exception.StockInsuficienteException;
import com.agrovalle.repository.CarritoRepository;
import com.agrovalle.repository.CategoriaProductoRepository;
import com.agrovalle.repository.DetalleCompraRepository;
import com.agrovalle.repository.DetalleLoteRepository;
import com.agrovalle.repository.EnvioRepository;
import com.agrovalle.repository.EstadoTrazabilidadRepository;
import com.agrovalle.repository.LoteProduccionRepository;
import com.agrovalle.repository.OrdenCompraRepository;
import com.agrovalle.repository.PedidoAgricultorRepository;
import com.agrovalle.repository.ProductoRepository;
import com.agrovalle.repository.UsuarioRepository;
import com.agrovalle.service.CarritoService;
import com.agrovalle.service.PedidoEstadoService;
import com.agrovalle.service.PedidoService;
import com.agrovalle.service.ProductoService;
import com.agrovalle.service.TrazabilidadLoteService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ActiveProfilesResolver;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;


@SpringBootTest
@ActiveProfiles(resolver = PedidoConcurrenciaTest.PerfilesDeBaseDeDatos.class)
@Timeout(90)
@DisplayName("HU-19 - concurrencia al realizar pedido y al cambiar su estado")
class PedidoConcurrenciaTest {

  static class PerfilesDeBaseDeDatos implements ActiveProfilesResolver {

    @Override
    public String[] resolve(Class<?> testClass) {
      return urlDePostgres() == null
          ? new String[] {"test"}
          : new String[] {"test", "test-postgres"};
    }

    private static String urlDePostgres() {
      String url = System.getenv("TEST_DB_URL");
      if (url == null || url.isBlank()) {
        url = System.getProperty("TEST_DB_URL");
      }
      return url == null || url.isBlank() ? null : url;
    }
  }

  private static final String DIRECCION = "Calle 5 # 10-20, Cali";
  private static final int ID_CATEGORIA = 1;
  private static final int SEGUNDOS_MAXIMOS = 30;

  @Autowired
  private PedidoService pedidoService;
  @Autowired
  private CarritoService carritoService;
  @Autowired
  private PedidoEstadoService pedidoEstadoService;
  @Autowired
  private ProductoService productoService;
  @Autowired
  private TrazabilidadLoteService trazabilidadLoteService;
  @Autowired
  private PlatformTransactionManager transactionManager;

  @Autowired
  private UsuarioRepository usuarioRepository;
  @Autowired
  private CategoriaProductoRepository categoriaProductoRepository;
  @Autowired
  private ProductoRepository productoRepository;
  @Autowired
  private LoteProduccionRepository loteProduccionRepository;
  @Autowired
  private EstadoTrazabilidadRepository estadoTrazabilidadRepository;
  @Autowired
  private CarritoRepository carritoRepository;
  @Autowired
  private OrdenCompraRepository ordenCompraRepository;
  @Autowired
  private PedidoAgricultorRepository pedidoAgricultorRepository;
  @Autowired
  private DetalleCompraRepository detalleCompraRepository;
  @Autowired
  private DetalleLoteRepository detalleLoteRepository;
  @Autowired
  private EnvioRepository envioRepository;

  @PersistenceContext
  private EntityManager entityManager;

  private int secuencia;
  private Usuario agricultor;

  /** Producto publicado con su único lote. */
  private record Publicado(Producto producto, LoteProduccion lote) {

  }

  @BeforeEach
  void prepararBaseDeDatos() {
    // Orden inverso a las llaves foráneas (igual que Hooks en los tests BDD).
    detalleLoteRepository.deleteAll();
    envioRepository.deleteAll();
    pedidoAgricultorRepository.deleteAll();
    detalleCompraRepository.deleteAll();
    ordenCompraRepository.deleteAll();
    carritoRepository.deleteAll();
    estadoTrazabilidadRepository.deleteAll();
    loteProduccionRepository.deleteAll();
    productoRepository.deleteAll();
    categoriaProductoRepository.deleteAll();
    usuarioRepository.deleteAll();

    categoriaProductoRepository.save(
        CategoriaProductoFabrica.crear(ID_CATEGORIA, "Hortalizas", "Pruebas de concurrencia"));
    agricultor = crearUsuario(TipoUsuario.AGRICULTOR);
  }

  // 1. N hilos sobre el último stock: 1 éxito, el resto rechazado (V-19.16)

  @Test
  @DisplayName("N compradores sobre la última unidad: uno confirma y el resto recibe rechazo")
  void variosCompradoresSobreElUltimoStock() throws Exception {
    final int compradores = 8;
    Publicado tomate = publicar("Tomate chonto", 2500, 1);

    List<Usuario> usuarios = new ArrayList<>();
    for (int i = 0; i < compradores; i++) {
      Usuario comprador = crearUsuario(TipoUsuario.COMPRADOR);
      agregarAlCarrito(comprador, tomate, 1);
      usuarios.add(comprador);
    }

    List<Callable<?>> tareas = new ArrayList<>();
    for (Usuario comprador : usuarios) {
      tareas.add(() -> pedidoService.realizar(
          comprador.getCorreo(), new RealizarPedidoSolicitud(DIRECCION)));
    }
    List<Throwable> resultados = correrEnParalelo(tareas);

    assertEquals(1, contarExitos(resultados), descripcion(resultados));
    exigirSoloFallosEsperados(resultados,
        StockInsuficienteException.class, ProductoNoDisponibleException.class);

    // Invariantes: nunca se vende lo que no hay y la reserva coincide con lo vendido.
    assertEquals(0, new BigDecimal("0").compareTo(disponible(tomate)),
        "El stock debe quedar en 0, no negativo ni intacto.");
    assertEquals(1L, ordenCompraRepository.count());
    assertEquals(0, BigDecimal.ONE.compareTo(totalReservado()));

    // Solo el comprador que ganó tiene el carrito vacío; los demás lo conservan.
    long carritosVacios = usuarios.stream()
        .filter(u -> itemsEnCarrito(u) == 0)
        .count();
    assertEquals(1L, carritosVacios, "Solo el comprador ganador debe quedar con el carrito vacío.");
  }

  // 2. Doble clic sobre el mismo carrito (V-19.15)

  @Test
  @DisplayName("Doble clic: varias confirmaciones simultáneas del mismo carrito generan un solo pedido")
  void dobleClicSobreElMismoCarrito() throws Exception {
    Publicado tomate = publicar("Tomate chonto", 2500, 100);
    Usuario comprador = crearUsuario(TipoUsuario.COMPRADOR);
    agregarAlCarrito(comprador, tomate, 10);

    List<Callable<?>> tareas = new ArrayList<>();
    for (int i = 0; i < 4; i++) {
      tareas.add(() -> pedidoService.realizar(
          comprador.getCorreo(), new RealizarPedidoSolicitud(DIRECCION)));
    }
    List<Throwable> resultados = correrEnParalelo(tareas);

    assertEquals(1, contarExitos(resultados), descripcion(resultados));
    exigirSoloFallosEsperados(resultados, CarritoVacioException.class);

    assertEquals(1L, ordenCompraRepository.count(), "Debe existir una sola orden.");
    assertEquals(0, new BigDecimal("90").compareTo(disponible(tomate)),
        "El stock se descuenta una sola vez.");
    assertEquals(0, itemsEnCarrito(comprador));
  }

  // 3. Pago frente a vencimiento (V-19.20)

  @Test
  @DisplayName("Pago y vencimiento a la vez: solo uno cambia el estado y el otro no toca el stock")
  void pagoFrenteAVencimiento() throws Exception {
    final int rondas = 10;
    Publicado tomate = publicar("Tomate chonto", 2500, 100);
    int pagadas = 0;

    for (int ronda = 0; ronda < rondas; ronda++) {
      Usuario comprador = crearUsuario(TipoUsuario.COMPRADOR);
      agregarAlCarrito(comprador, tomate, 1);
      PedidoRespuesta pedido = pedidoService.realizar(
          comprador.getCorreo(), new RealizarPedidoSolicitud(DIRECCION));
      Integer idOrden = pedido.idOrden();
      BigDecimal total = pedido.total();

      List<Callable<?>> tareas = List.of(
          () -> {
            pedidoEstadoService.confirmarPago(idOrden, total);
            return null;
          },
          () -> {
            pedidoEstadoService.liberarReserva(idOrden);
            return null;
          });
      List<Throwable> resultados = correrEnParalelo(tareas);

      assertEquals(1, contarExitos(resultados),
          "Ronda " + ronda + ": " + descripcion(resultados));
      exigirSoloFallosEsperados(resultados, EstadoPedidoInvalidoException.class);

      // El estado final es el de quien ganó, y es único para toda la orden.
      boolean ganoElPago = resultados.get(0) == null;
      List<EstadoPedido> estados = estadosDeLaOrden(idOrden);
      assertEquals(List.of(ganoElPago ? EstadoPedido.PAGADO : EstadoPedido.CANCELADO), estados,
          "Ronda " + ronda + ": la orden debe quedar en un único estado final.");
      if (ganoElPago) {
        pagadas++;
      }
    }

    // Stock: solo lo pagado queda descontado; lo cancelado volvió al lote.
    BigDecimal esperado = new BigDecimal(100 - pagadas);
    assertEquals(0, esperado.compareTo(disponible(tomate)),
        "Stock esperado " + esperado + " con " + pagadas + " pagos aprobados.");
  }

  // 4. Edición del lote por el agricultor durante la compra (V-19.17)

  @Test
  @DisplayName("El agricultor edita el lote mientras se confirma: gana la compra y la edición recibe conflicto")
  void edicionDelAgricultorQuedaAtrasDeLaCompra() {
    Publicado tomate = publicar("Tomate chonto", 2500, 100);
    Usuario comprador = crearUsuario(TipoUsuario.COMPRADOR);
    agregarAlCarrito(comprador, tomate, 30);

    TransactionTemplate edicion = new TransactionTemplate(transactionManager);
    TransactionTemplate compra = new TransactionTemplate(transactionManager);
    compra.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

    // La transacción del agricultor lee el lote (versión original), la compra se
    // confirma por completo, y recién entonces el agricultor intenta guardar.
    assertThrows(OptimisticLockingFailureException.class, () -> edicion.execute(estado -> {
      LoteProduccion lote = loteProduccionRepository.findById(tomate.lote().getIdLote())
          .orElseThrow();

      compra.execute(otra -> pedidoService.realizar(
          comprador.getCorreo(), new RealizarPedidoSolicitud(DIRECCION)));

      lote.setCantidadDisponible(new BigDecimal("80"));
      loteProduccionRepository.saveAndFlush(lote);
      return null;
    }));

    assertEquals(0, new BigDecimal("70").compareTo(disponible(tomate)),
        "Gana la primera transacción: el stock refleja la compra, no la edición vencida.");
    assertEquals(1L, ordenCompraRepository.count());
  }

  @Test
  @DisplayName("Si el agricultor reduce el stock antes de confirmar, el pedido se rechaza y el carrito queda intacto")
  void edicionPreviaDejaSinStockAlConfirmar() {
    Publicado tomate = publicar("Tomate chonto", 2500, 100);
    Usuario comprador = crearUsuario(TipoUsuario.COMPRADOR);
    agregarAlCarrito(comprador, tomate, 30);

    ActualizarLoteSolicitud edicion = new ActualizarLoteSolicitud();
    edicion.setCantidadDisponible(new BigDecimal("20"));
    productoService.actualizarLote(
        tomate.producto().getIdProducto(), tomate.lote().getIdLote(), edicion,
        agricultor.getCorreo());

    assertThrows(StockInsuficienteException.class, () -> pedidoService.realizar(
        comprador.getCorreo(), new RealizarPedidoSolicitud(DIRECCION)));

    assertEquals(0, new BigDecimal("20").compareTo(disponible(tomate)));
    assertEquals(0L, ordenCompraRepository.count());
    assertEquals(1, itemsEnCarrito(comprador), "El carrito debe quedar intacto.");
  }

  @Test
  @DisplayName("Compra y edición simultáneas del lote: nunca se pierde una actualización")
  void compraYEdicionSimultaneas() throws Exception {
    Publicado tomate = publicar("Tomate chonto", 2500, 100);
    Usuario comprador = crearUsuario(TipoUsuario.COMPRADOR);
    agregarAlCarrito(comprador, tomate, 30);

    ActualizarLoteSolicitud edicion = new ActualizarLoteSolicitud();
    edicion.setCantidadDisponible(new BigDecimal("80"));

    List<Callable<?>> tareas = List.of(
        () -> pedidoService.realizar(
            comprador.getCorreo(), new RealizarPedidoSolicitud(DIRECCION)),
        () -> productoService.actualizarLote(
            tomate.producto().getIdProducto(), tomate.lote().getIdLote(), edicion,
            agricultor.getCorreo()));
    List<Throwable> resultados = correrEnParalelo(tareas);

    // La compra siempre se completa; la edición se aplica o recibe conflicto.
    assertEquals(null, resultados.get(0), "La compra debía completarse: " + descripcion(resultados));
    exigirSoloFallosEsperados(resultados);

    assertEquals(1L, ordenCompraRepository.count());
    assertEquals(0, new BigDecimal("30").compareTo(totalReservado()));

    // 70: la edición perdió la carrera (conflicto). 80: la edición se aplicó después
    // de la compra. 50: la edición se aplicó primero y la compra descontó sobre 80.
    BigDecimal disponible = disponible(tomate);
    boolean valido = Arrays.asList("70", "80", "50").stream()
        .anyMatch(v -> new BigDecimal(v).compareTo(disponible) == 0);
    assertTrue(valido, "Stock final inesperado: " + disponible + " -> " + descripcion(resultados));
    if (resultados.get(1) != null) {
      assertEquals(0, new BigDecimal("70").compareTo(disponible),
          "Si la edición recibió conflicto, el stock debe ser el de la compra.");
    }
  }

  // 5. Bloqueo de lotes siempre en el mismo orden: sin deadlock (T-19.5)

  @Test
  @DisplayName("Carritos con los mismos productos en distinto orden se confirman sin deadlock")
  void sinDeadlockConProductosEnDistintoOrden() throws Exception {
    final int compradores = 6;
    Publicado tomate = publicar("Tomate chonto", 2500, 100);
    Publicado cebolla = publicar("Cebolla larga", 1800, 100);

    // Calentamiento: la primera compra paga el costo de iniciar Hibernate y las
    // consultas, para que la carrera mida el bloqueo y no el arranque.
    Usuario primero = crearUsuario(TipoUsuario.COMPRADOR);
    agregarAlCarrito(primero, tomate, 5);
    agregarAlCarrito(primero, cebolla, 5);
    pedidoService.realizar(primero.getCorreo(), new RealizarPedidoSolicitud(DIRECCION));

    List<Callable<?>> tareas = new ArrayList<>();
    for (int i = 0; i < compradores; i++) {
      Usuario comprador = crearUsuario(TipoUsuario.COMPRADOR);
      // Mitad: tomate y luego cebolla; otra mitad: cebolla y luego tomate.
      if (i % 2 == 0) {
        agregarAlCarrito(comprador, tomate, 5);
        agregarAlCarrito(comprador, cebolla, 5);
      } else {
        agregarAlCarrito(comprador, cebolla, 5);
        agregarAlCarrito(comprador, tomate, 5);
      }
      tareas.add(() -> pedidoService.realizar(
          comprador.getCorreo(), new RealizarPedidoSolicitud(DIRECCION)));
    }
    List<Throwable> resultados = correrEnParalelo(tareas);

    assertEquals(compradores, contarExitos(resultados), descripcion(resultados));

    BigDecimal descontado = new BigDecimal(5 * (compradores + 1));
    assertEquals(0, new BigDecimal(100).subtract(descontado).compareTo(disponible(tomate)));
    assertEquals(0, new BigDecimal(100).subtract(descontado).compareTo(disponible(cebolla)));
    assertEquals((long) compradores + 1, ordenCompraRepository.count());
  }

  // Auxiliares: datos

  private Usuario crearUsuario(TipoUsuario rol) {
    secuencia++;
    Usuario usuario = new Usuario();
    usuario.setNombre("Usuario concurrencia " + secuencia);
    usuario.setUbicacionValle("Dagua");
    usuario.setTipoDocumento(TipoDocumento.CC);
    usuario.setDocumento("905%06d".formatted(secuencia));
    usuario.setRol(rol);
    usuario.setFechaRegistro(LocalDate.now());
    usuario.setTelefono("3001234567");
    usuario.setCorreo("concurrencia%d@agrovalle.test".formatted(secuencia));
    usuario.setContrasenaHash("hash-de-prueba");
    return usuarioRepository.save(usuario);
  }

  private Publicado publicar(String nombre, int precio, int unidades) {
    secuencia++;
    Producto producto = new Producto();
    producto.setCategoria(categoriaProductoRepository.findById(ID_CATEGORIA).orElseThrow());
    producto.setAgricultor(agricultor);
    producto.setNombre(nombre);
    producto.setTipoProducto("Hortaliza");
    producto.setUnidadMedida(UnidadMedida.KILOGRAMO);
    producto.setPrecio(new BigDecimal(precio));
    producto.setImagen("https://ejemplo.com/producto.jpg");
    productoRepository.save(producto);

    LoteProduccion lote = new LoteProduccion();
    lote.setCodigoLote("LOTE-CONC-%04d".formatted(secuencia));
    lote.setProducto(producto);
    lote.setFechaCosecha(LocalDate.now().minusDays(1));
    lote.setCantidadProducida(new BigDecimal(unidades));
    lote.setCantidadDisponible(new BigDecimal(unidades));
    lote.setUbicacionLote("Finca de pruebas, Dagua");
    loteProduccionRepository.save(lote);

    trazabilidadLoteService.registrar(lote, EstadoLote.DISPONIBLE, "Lote inicial de la prueba.");
    return new Publicado(producto, lote);
  }

  private void agregarAlCarrito(Usuario comprador, Publicado publicado, int cantidad) {
    carritoService.agregar(comprador.getCorreo(), new AgregarItemSolicitud(
        publicado.producto().getIdProducto(), new BigDecimal(cantidad)));
  }

  // Auxiliares: consultas

  private BigDecimal disponible(Publicado publicado) {
    return loteProduccionRepository.findById(publicado.lote().getIdLote())
        .orElseThrow().getCantidadDisponible();
  }

  private BigDecimal totalReservado() {
    return detalleLoteRepository.findAll().stream()
        .map(DetalleLote::getCantidadAsignada)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  private int itemsEnCarrito(Usuario comprador) {
    return carritoRepository.findByCompradorId(comprador.getId())
        .map(c -> c.getItems().size())
        .orElse(0);
  }

  private List<EstadoPedido> estadosDeLaOrden(Integer idOrden) {
    return entityManager.createQuery(
        "select distinct p.estadoPedido from PedidoAgricultor p where p.orden.id = :id",
        EstadoPedido.class)
        .setParameter("id", idOrden)
        .getResultList();
  }

  // Auxiliares: ejecución en paralelo y análisis de resultados

  private static List<Throwable> correrEnParalelo(List<Callable<?>> tareas) throws Exception {
    ExecutorService hilos = Executors.newFixedThreadPool(tareas.size());
    CountDownLatch listos = new CountDownLatch(tareas.size());
    CountDownLatch salida = new CountDownLatch(1);
    try {
      List<Future<Throwable>> futuros = new ArrayList<>();
      for (Callable<?> tarea : tareas) {
        futuros.add(hilos.submit(() -> {
          listos.countDown();
          salida.await();
          try {
            tarea.call();
            return null;
          } catch (Throwable t) {
            return t;
          }
        }));
      }
      assertTrue(listos.await(SEGUNDOS_MAXIMOS, TimeUnit.SECONDS), "Los hilos no arrancaron.");
      salida.countDown();

      List<Throwable> resultados = new ArrayList<>();
      for (Future<Throwable> futuro : futuros) {
        resultados.add(futuro.get(SEGUNDOS_MAXIMOS, TimeUnit.SECONDS));
      }
      return resultados;
    } finally {
      hilos.shutdownNow();
    }
  }

  private static int contarExitos(List<Throwable> resultados) {
    return (int) resultados.stream().filter(r -> r == null).count();
  }


  private static void exigirSoloFallosEsperados(
      List<Throwable> resultados, Class<?>... rechazosDeNegocio) {
    for (Throwable t : resultados) {
      if (t == null) {
        continue;
      }
      boolean esperado = esConflictoDeConcurrencia(t)
          || Arrays.stream(rechazosDeNegocio).anyMatch(c -> c.isInstance(t));
      if (!esperado) {
        fail("Falló con una excepción inesperada: " + t, t);
      }
    }
  }

  private static boolean esConflictoDeConcurrencia(Throwable t) {
    for (Throwable actual = t; actual != null; actual = actual.getCause()) {
      if (actual instanceof ConcurrencyFailureException
          || actual instanceof CarritoConcurrenteException) {
        return true;
      }
      // H2 no siempre clasifica sus errores de bloqueo como los de PostgreSQL.
      String mensaje = String.valueOf(actual.getMessage()).toLowerCase();
      if (mensaje.contains("concurrent update")
          || mensaje.contains("timeout trying to lock")
          || mensaje.contains("deadlock")) {
        return true;
      }
    }
    return false;
  }

  private static String descripcion(List<Throwable> resultados) {
    StringBuilder sb = new StringBuilder("Resultados por hilo: ");
    for (int i = 0; i < resultados.size(); i++) {
      Throwable t = resultados.get(i);
      sb.append("\n  #").append(i).append(": ")
          .append(t == null ? "OK" : t.getClass().getSimpleName() + " - " + t.getMessage());
    }
    return sb.toString();
  }
}
