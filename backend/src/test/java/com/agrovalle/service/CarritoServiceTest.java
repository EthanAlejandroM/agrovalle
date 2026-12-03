package com.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.agrovalle.dto.request.AgregarItemSolicitud;
import com.agrovalle.dto.response.CarritoRespuesta;
import com.agrovalle.entity.Carrito;
import com.agrovalle.entity.CategoriaProducto;
import com.agrovalle.entity.CategoriaProductoFabrica;
import com.agrovalle.entity.DetalleCarrito;
import com.agrovalle.entity.Producto;
import com.agrovalle.entity.Usuario;
import com.agrovalle.enums.TipoUsuario;
import com.agrovalle.enums.UnidadMedida;
import com.agrovalle.exception.CantidadCarritoInvalidaException;
import com.agrovalle.exception.CarritoConcurrenteException;
import com.agrovalle.exception.CompradorNoEncontradoException;
import com.agrovalle.exception.ItemCarritoNoEncontradoException;
import com.agrovalle.exception.ProductoNoEncontradoException;
import com.agrovalle.exception.ProductoSinStockException;
import com.agrovalle.exception.RolCompradorInvalidoException;
import com.agrovalle.exception.StockInsuficienteException;
import com.agrovalle.repository.CarritoRepository;
import com.agrovalle.repository.LoteProduccionRepository;
import com.agrovalle.repository.ProductoRepository;
import com.agrovalle.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

@ExtendWith(MockitoExtension.class)
@DisplayName("CarritoService - agregar, sumar, modificar, eliminar y subtotal (T-18.11)")
class CarritoServiceTest {

  private static final String CORREO = "comprador@agrovalle.com";
  private static final int ID_COMPRADOR = 1;
  private static final int ID_TOMATE = 10;
  private static final int ID_MAIZ = 11;

  @Mock
  private CarritoRepository carritoRepository;

  @Mock
  private ProductoRepository productoRepository;

  @Mock
  private LoteProduccionRepository loteProduccionRepository;

  @Mock
  private UsuarioRepository usuarioRepository;

  @InjectMocks
  private CarritoService carritoService;

  private Usuario comprador;
  private Producto tomate;
  private Producto maiz;

  @BeforeEach
  void preparar() {
    comprador = usuario(ID_COMPRADOR, TipoUsuario.COMPRADOR);
    tomate = producto(ID_TOMATE, "Tomate chonto", "2000.00", UnidadMedida.KILOGRAMO);
    maiz = producto(ID_MAIZ, "Maíz dulce", "389.00", UnidadMedida.KILOGRAMO);
  }

  // ---------- Datos de apoyo ----------

  private Usuario usuario(int id, TipoUsuario rol) {
    Usuario usuario = new Usuario();
    usuario.setId(id);
    usuario.setCorreo(CORREO);
    usuario.setRol(rol);
    return usuario;
  }

  private Producto producto(int id, String nombre, String precio, UnidadMedida unidad) {
    Producto producto = new Producto();
    producto.setIdProducto(id);
    producto.setNombre(nombre);
    producto.setTipoProducto("Tipo " + nombre);
    producto.setImagen("https://ejemplo.com/" + id + ".jpg");
    producto.setUnidadMedida(unidad);
    producto.setPrecio(new BigDecimal(precio));
    return producto;
  }

  private Producto conCategoria(Producto producto, int idCategoria) {
    CategoriaProducto categoria = CategoriaProductoFabrica.crear(
        idCategoria, "Categoría de prueba", "Descripción de prueba");
    producto.setCategoria(categoria);
    return producto;
  }

  private Carrito carritoVacio() {
    Carrito carrito = new Carrito();
    carrito.setId(7);
    carrito.setComprador(comprador);
    return carrito;
  }

  private DetalleCarrito agregarItem(Carrito carrito, Producto producto, String cantidad) {
    DetalleCarrito item = new DetalleCarrito();
    item.setCarrito(carrito);
    item.setProducto(producto);
    item.setCantidad(new BigDecimal(cantidad));
    carrito.getItems().add(item);
    return item;
  }

  private AgregarItemSolicitud solicitud(Producto producto, String cantidad) {
    return new AgregarItemSolicitud(producto.getIdProducto(), new BigDecimal(cantidad));
  }

  private void assertDecimal(String esperado, BigDecimal real) {
    assertEquals(0, new BigDecimal(esperado).compareTo(real),
        "esperado " + esperado + " pero fue " + real);
  }

  // ---------- Stubs comunes ----------

  private void simularCompradorAutenticado() {
    when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(comprador));
  }

  private void simularProducto(Producto producto) {
    when(productoRepository.findById(producto.getIdProducto()))
        .thenReturn(Optional.of(producto));
  }

  private void simularStock(Producto producto, String disponible) {
    when(loteProduccionRepository.mapaStock(any()))
        .thenReturn(Map.of(producto.getIdProducto(), new BigDecimal(disponible)));
  }

  private void simularCarrito(Carrito carrito) {
    when(carritoRepository.findByCompradorId(ID_COMPRADOR)).thenReturn(Optional.of(carrito));
  }

  private void simularSinCarrito() {
    when(carritoRepository.findByCompradorId(ID_COMPRADOR)).thenReturn(Optional.empty());
  }

  private void simularGuardado() {
    when(carritoRepository.saveAndFlush(any(Carrito.class)))
        .thenAnswer(invocacion -> invocacion.getArgument(0));
  }

  // =====================================================================
  // AGREGAR
  // =====================================================================

  @Nested
  @DisplayName("Agregar producto al carrito")
  class Agregar {

    @Test
    @DisplayName("Producto nuevo y sin carrito: crea el carrito del comprador con un ítem")
    void productoNuevoDebeCrearCarrito() {
      simularCompradorAutenticado();
      simularProducto(tomate);
      simularStock(tomate, "50.00");
      simularSinCarrito();
      simularGuardado();

      CarritoRespuesta respuesta = carritoService.agregar(CORREO, solicitud(tomate, "2.00"));

      ArgumentCaptor<Carrito> captor = ArgumentCaptor.forClass(Carrito.class);
      verify(carritoRepository).saveAndFlush(captor.capture());
      Carrito guardado = captor.getValue();
      assertEquals(comprador, guardado.getComprador());
      assertNotNull(guardado.getFechaCreacion());
      assertNotNull(guardado.getFechaActualizacion());
      assertEquals(1, guardado.getItems().size());
      assertEquals(tomate, guardado.getItems().get(0).getProducto());
      assertDecimal("2.00", guardado.getItems().get(0).getCantidad());

      assertEquals(1, respuesta.items().size());
      assertDecimal("2.00", respuesta.items().get(0).cantidad());
      assertDecimal("4000.00", respuesta.subtotal());
      // La interfaz muestra el nombre con el tipo del producto («Maíz dulce»).
      assertEquals("Tipo " + tomate.getNombre(), respuesta.items().get(0).tipoProducto());
    }

    @Test
    @DisplayName("Producto distinto en carrito existente: agrega una línea y no toca las demás")
    void productoDistintoDebeAgregarNuevaLinea() {
      Carrito carrito = carritoVacio();
      DetalleCarrito itemMaiz = agregarItem(carrito, maiz, "1.00");
      simularCompradorAutenticado();
      simularProducto(tomate);
      simularStock(tomate, "50.00");
      simularCarrito(carrito);
      simularGuardado();

      CarritoRespuesta respuesta = carritoService.agregar(CORREO, solicitud(tomate, "3.00"));

      assertEquals(2, carrito.getItems().size());
      assertDecimal("1.00", itemMaiz.getCantidad());
      assertEquals(2, respuesta.items().size());
      verify(carritoRepository).saveAndFlush(carrito);
    }

    @ParameterizedTest(name = "{0} con cantidad {1}: se acepta")
    @CsvSource({"KILOGRAMO,2.50", "LITRO,0.25"})
    @DisplayName("Unidades continuas admiten decimales")
    void unidadContinuaDebeAceptarDecimales(UnidadMedida unidad, String cantidad) {
      Producto leche = producto(12, "Leche", "3000.00", unidad);
      simularCompradorAutenticado();
      simularProducto(leche);
      simularStock(leche, "50.00");
      simularSinCarrito();
      simularGuardado();

      CarritoRespuesta respuesta = carritoService.agregar(CORREO, solicitud(leche, cantidad));

      assertDecimal(cantidad, respuesta.items().get(0).cantidad());
    }

    @Test
    @DisplayName("Unidad discreta con cantidad entera (3.00): se acepta")
    void unidadDiscretaConEnteroDebeAceptarse() {
      Producto bulto = producto(12, "Papa", "50000.00", UnidadMedida.BULTO);
      simularCompradorAutenticado();
      simularProducto(bulto);
      simularStock(bulto, "10.00");
      simularSinCarrito();
      simularGuardado();

      CarritoRespuesta respuesta = carritoService.agregar(CORREO, solicitud(bulto, "3.00"));

      assertDecimal("3.00", respuesta.items().get(0).cantidad());
    }

    @ParameterizedTest(name = "{0} con cantidad {1}: lanza CantidadCarritoInvalidaException")
    @CsvSource({"UNIDAD,1.5", "BULTO,2.25"})
    @DisplayName("Unidad discreta con decimales se rechaza")
    void unidadDiscretaConDecimalesDebeRechazarse(UnidadMedida unidad, String cantidad) {
      Producto discreto = producto(12, "Producto discreto", "1000.00", unidad);
      simularCompradorAutenticado();
      simularProducto(discreto);

      CantidadCarritoInvalidaException ex = assertThrows(
          CantidadCarritoInvalidaException.class,
          () -> carritoService.agregar(CORREO, solicitud(discreto, cantidad)));

      assertEquals("Este producto solo admite cantidades enteras", ex.getMessage());
      verifyNoInteractions(loteProduccionRepository, carritoRepository);
    }

    @Test
    @DisplayName("Producto inexistente: lanza ProductoNoEncontradoException y no guarda nada")
    void productoInexistenteDebeLanzarExcepcion() {
      simularCompradorAutenticado();
      when(productoRepository.findById(ID_TOMATE)).thenReturn(Optional.empty());

      assertThrows(ProductoNoEncontradoException.class,
          () -> carritoService.agregar(CORREO, solicitud(tomate, "1.00")));

      verifyNoInteractions(loteProduccionRepository, carritoRepository);
    }

    @Test
    @DisplayName("Producto sin stock: lanza ProductoSinStockException y no guarda nada")
    void productoSinStockDebeLanzarExcepcion() {
      simularCompradorAutenticado();
      simularProducto(tomate);
      when(loteProduccionRepository.mapaStock(any())).thenReturn(Map.of());

      assertThrows(ProductoSinStockException.class,
          () -> carritoService.agregar(CORREO, solicitud(tomate, "1.00")));

      verifyNoInteractions(carritoRepository);
    }

    @Test
    @DisplayName("Cantidad mayor al stock: lanza StockInsuficienteException con lo disponible")
    void cantidadMayorAlStockDebeRechazarse() {
      simularCompradorAutenticado();
      simularProducto(tomate);
      simularStock(tomate, "50.00");
      simularSinCarrito();

      StockInsuficienteException ex = assertThrows(StockInsuficienteException.class,
          () -> carritoService.agregar(CORREO, solicitud(tomate, "60.00")));

      assertDecimal("50.00", ex.getDisponible());
      verify(carritoRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Usuario con rol AGRICULTOR: lanza RolCompradorInvalidoException sin tocar nada")
    void agricultorNoPuedeAgregar() {
      when(usuarioRepository.findByCorreo(CORREO))
          .thenReturn(Optional.of(usuario(2, TipoUsuario.AGRICULTOR)));

      RolCompradorInvalidoException ex = assertThrows(RolCompradorInvalidoException.class,
          () -> carritoService.agregar(CORREO, solicitud(tomate, "1.00")));

      assertEquals("Solo el comprador puede realizar esta operación", ex.getMessage());
      verifyNoInteractions(productoRepository, carritoRepository, loteProduccionRepository);
    }

    @Test
    @DisplayName("Usuario del token inexistente: lanza CompradorNoEncontradoException")
    void usuarioInexistenteDebeLanzarExcepcion() {
      when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.empty());

      assertThrows(CompradorNoEncontradoException.class,
          () -> carritoService.agregar(CORREO, solicitud(tomate, "1.00")));

      verifyNoInteractions(productoRepository, carritoRepository, loteProduccionRepository);
    }

    @Test
    @DisplayName("Choque de unicidad al guardar: lanza CarritoConcurrenteException (409)")
    void violacionDeIntegridadDebeSerConflictoDeConcurrencia() {
      simularCompradorAutenticado();
      simularProducto(tomate);
      simularStock(tomate, "50.00");
      simularSinCarrito();
      when(carritoRepository.saveAndFlush(any(Carrito.class)))
          .thenThrow(new DataIntegrityViolationException("carrito duplicado"));

      assertThrows(CarritoConcurrenteException.class,
          () -> carritoService.agregar(CORREO, solicitud(tomate, "1.00")));
    }

    @Test
    @DisplayName("Choque de @Version al guardar: lanza CarritoConcurrenteException (409)")
    void bloqueoOptimistaDebeSerConflictoDeConcurrencia() {
      simularCompradorAutenticado();
      simularProducto(tomate);
      simularStock(tomate, "50.00");
      simularSinCarrito();
      when(carritoRepository.saveAndFlush(any(Carrito.class)))
          .thenThrow(new ObjectOptimisticLockingFailureException(Carrito.class, 7));

      assertThrows(CarritoConcurrenteException.class,
          () -> carritoService.agregar(CORREO, solicitud(tomate, "1.00")));
    }
  }

  // =====================================================================
  // SUMAR (agregar un producto que ya está en el carrito)
  // =====================================================================

  @Nested
  @DisplayName("Sumar cantidad de un producto que ya está en el carrito")
  class Sumar {

    @Test
    @DisplayName("Mismo producto: suma la cantidad y no duplica la línea")
    void mismoProductoDebeSumarCantidades() {
      Carrito carrito = carritoVacio();
      DetalleCarrito item = agregarItem(carrito, tomate, "2.00");
      simularCompradorAutenticado();
      simularProducto(tomate);
      simularStock(tomate, "10.00");
      simularCarrito(carrito);
      simularGuardado();

      CarritoRespuesta respuesta = carritoService.agregar(CORREO, solicitud(tomate, "3.00"));

      assertEquals(1, carrito.getItems().size());
      assertDecimal("5.00", item.getCantidad());
      assertEquals(1, respuesta.items().size());
      assertDecimal("5.00", respuesta.items().get(0).cantidad());
      assertDecimal("10000.00", respuesta.subtotal());
      verify(carritoRepository).saveAndFlush(carrito);
    }

    @Test
    @DisplayName("Suma exactamente igual al stock: es válida (límite permitido)")
    void sumaIgualAlStockDebeSerValida() {
      Carrito carrito = carritoVacio();
      DetalleCarrito item = agregarItem(carrito, tomate, "4.00");
      simularCompradorAutenticado();
      simularProducto(tomate);
      simularStock(tomate, "10.00");
      simularCarrito(carrito);
      simularGuardado();

      carritoService.agregar(CORREO, solicitud(tomate, "6.00"));

      assertDecimal("10.00", item.getCantidad());
    }

    @Test
    @DisplayName("Suma que supera el stock: lanza StockInsuficienteException y deja la cantidad igual")
    void sumaMayorAlStockDebeRechazarse() {
      Carrito carrito = carritoVacio();
      DetalleCarrito item = agregarItem(carrito, tomate, "8.00");
      simularCompradorAutenticado();
      simularProducto(tomate);
      simularStock(tomate, "10.00");
      simularCarrito(carrito);

      StockInsuficienteException ex = assertThrows(StockInsuficienteException.class,
          () -> carritoService.agregar(CORREO, solicitud(tomate, "5.00")));

      assertDecimal("10.00", ex.getDisponible());
      assertDecimal("8.00", item.getCantidad());
      verify(carritoRepository, never()).saveAndFlush(any());
    }
  }

  // =====================================================================
  // MODIFICAR
  // =====================================================================

  @Nested
  @DisplayName("Modificar la cantidad de un producto del carrito")
  class Modificar {

    @Test
    @DisplayName("Cantidad válida: reemplaza la cantidad (no la suma) y actualiza el carrito")
    void cantidadValidaDebeReemplazar() {
      Carrito carrito = carritoVacio();
      DetalleCarrito item = agregarItem(carrito, tomate, "2.00");
      simularCompradorAutenticado();
      simularCarrito(carrito);
      simularStock(tomate, "10.00");
      simularGuardado();

      CarritoRespuesta respuesta = carritoService.modificarCantidad(
          CORREO, ID_TOMATE, new BigDecimal("7.00"));

      assertDecimal("7.00", item.getCantidad());
      assertNotNull(carrito.getFechaActualizacion());
      assertDecimal("7.00", respuesta.items().get(0).cantidad());
      assertDecimal("14000.00", respuesta.subtotal());
      verify(carritoRepository).saveAndFlush(carrito);
    }

    @Test
    @DisplayName("Cantidad igual al stock: es válida (límite permitido)")
    void cantidadIgualAlStockDebeSerValida() {
      Carrito carrito = carritoVacio();
      DetalleCarrito item = agregarItem(carrito, tomate, "2.00");
      simularCompradorAutenticado();
      simularCarrito(carrito);
      simularStock(tomate, "10.00");
      simularGuardado();

      carritoService.modificarCantidad(CORREO, ID_TOMATE, new BigDecimal("10.00"));

      assertDecimal("10.00", item.getCantidad());
    }

    @Test
    @DisplayName("Comprador sin carrito: lanza ItemCarritoNoEncontradoException")
    void sinCarritoDebeLanzarExcepcion() {
      simularCompradorAutenticado();
      simularSinCarrito();

      ItemCarritoNoEncontradoException ex = assertThrows(
          ItemCarritoNoEncontradoException.class,
          () -> carritoService.modificarCantidad(CORREO, ID_TOMATE, new BigDecimal("3.00")));

      assertEquals("El producto no está en tu carrito", ex.getMessage());
      verify(carritoRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Producto que no está en el carrito: lanza ItemCarritoNoEncontradoException")
    void productoAusenteDebeLanzarExcepcion() {
      Carrito carrito = carritoVacio();
      agregarItem(carrito, maiz, "1.00");
      simularCompradorAutenticado();
      simularCarrito(carrito);

      assertThrows(ItemCarritoNoEncontradoException.class,
          () -> carritoService.modificarCantidad(CORREO, ID_TOMATE, new BigDecimal("3.00")));

      verify(carritoRepository, never()).saveAndFlush(any());
    }

    @ParameterizedTest(name = "Cantidad {0}: lanza CantidadCarritoInvalidaException")
    @ValueSource(strings = {"0", "0.00", "-1"})
    @DisplayName("Cantidad cero o negativa se rechaza (para quitar se usa DELETE)")
    void cantidadNoPositivaDebeRechazarse(String cantidad) {
      Carrito carrito = carritoVacio();
      DetalleCarrito item = agregarItem(carrito, tomate, "2.00");
      simularCompradorAutenticado();
      simularCarrito(carrito);

      CantidadCarritoInvalidaException ex = assertThrows(
          CantidadCarritoInvalidaException.class,
          () -> carritoService.modificarCantidad(CORREO, ID_TOMATE, new BigDecimal(cantidad)));

      assertEquals("Para quitar el producto use DELETE", ex.getMessage());
      assertDecimal("2.00", item.getCantidad());
      verify(carritoRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Unidad discreta con decimales: lanza CantidadCarritoInvalidaException")
    void unidadDiscretaConDecimalesDebeRechazarse() {
      Producto unidad = producto(12, "Huevos", "500.00", UnidadMedida.UNIDAD);
      Carrito carrito = carritoVacio();
      agregarItem(carrito, unidad, "2.00");
      simularCompradorAutenticado();
      simularCarrito(carrito);

      assertThrows(CantidadCarritoInvalidaException.class,
          () -> carritoService.modificarCantidad(CORREO, 12, new BigDecimal("1.5")));

      verifyNoInteractions(loteProduccionRepository);
      verify(carritoRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Cantidad mayor al stock: lanza StockInsuficienteException y deja la cantidad igual")
    void cantidadMayorAlStockDebeRechazarse() {
      Carrito carrito = carritoVacio();
      DetalleCarrito item = agregarItem(carrito, tomate, "2.00");
      simularCompradorAutenticado();
      simularCarrito(carrito);
      simularStock(tomate, "10.00");

      StockInsuficienteException ex = assertThrows(StockInsuficienteException.class,
          () -> carritoService.modificarCantidad(
              CORREO, ID_TOMATE, new BigDecimal("11.00")));

      assertDecimal("10.00", ex.getDisponible());
      assertDecimal("2.00", item.getCantidad());
      verify(carritoRepository, never()).saveAndFlush(any());
    }
  }

  // =====================================================================
  // ELIMINAR (un ítem) y VACIAR (todo el carrito)
  // =====================================================================

  @Nested
  @DisplayName("Eliminar productos del carrito")
  class Eliminar {

    @Test
    @DisplayName("Elimina solo el producto indicado y conserva los demás")
    void debeEliminarSoloElProductoIndicado() {
      Carrito carrito = carritoVacio();
      agregarItem(carrito, tomate, "2.00");
      agregarItem(carrito, maiz, "2.00");
      simularCompradorAutenticado();
      simularCarrito(carrito);
      simularGuardado();

      CarritoRespuesta respuesta = carritoService.eliminarItem(CORREO, ID_TOMATE);

      assertEquals(1, carrito.getItems().size());
      assertEquals(ID_MAIZ, carrito.getItems().get(0).getProducto().getIdProducto());
      assertEquals(1, respuesta.items().size());
      assertEquals(ID_MAIZ, respuesta.items().get(0).idProducto());
      assertDecimal("778.00", respuesta.subtotal());
      verify(carritoRepository).saveAndFlush(carrito);
    }

    @Test
    @DisplayName("Eliminar el último producto: carrito vacío con subtotal, IVA y total en 0.00")
    void eliminarUltimoDebeDejarCarritoVacio() {
      Carrito carrito = carritoVacio();
      agregarItem(carrito, tomate, "2.00");
      simularCompradorAutenticado();
      simularCarrito(carrito);
      simularGuardado();

      CarritoRespuesta respuesta = carritoService.eliminarItem(CORREO, ID_TOMATE);

      assertTrue(carrito.getItems().isEmpty());
      assertTrue(respuesta.items().isEmpty());
      assertDecimal("0.00", respuesta.subtotal());
      assertDecimal("0.00", respuesta.iva());
      assertDecimal("0.00", respuesta.total());
    }

    @Test
    @DisplayName("Producto que no está en el carrito: lanza ItemCarritoNoEncontradoException")
    void productoAusenteDebeLanzarExcepcion() {
      Carrito carrito = carritoVacio();
      agregarItem(carrito, maiz, "1.00");
      simularCompradorAutenticado();
      simularCarrito(carrito);

      assertThrows(ItemCarritoNoEncontradoException.class,
          () -> carritoService.eliminarItem(CORREO, ID_TOMATE));

      assertEquals(1, carrito.getItems().size());
      verify(carritoRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Comprador sin carrito: lanza ItemCarritoNoEncontradoException")
    void sinCarritoDebeLanzarExcepcion() {
      simularCompradorAutenticado();
      simularSinCarrito();

      assertThrows(ItemCarritoNoEncontradoException.class,
          () -> carritoService.eliminarItem(CORREO, ID_TOMATE));

      verify(carritoRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Vaciar: elimina todos los ítems y devuelve el carrito vacío")
    void vaciarDebeEliminarTodosLosItems() {
      Carrito carrito = carritoVacio();
      agregarItem(carrito, tomate, "2.00");
      agregarItem(carrito, maiz, "2.00");
      simularCompradorAutenticado();
      simularCarrito(carrito);
      simularGuardado();

      CarritoRespuesta respuesta = carritoService.vaciar(CORREO);

      assertTrue(carrito.getItems().isEmpty());
      assertTrue(respuesta.items().isEmpty());
      assertDecimal("0.00", respuesta.total());
      verify(carritoRepository).saveAndFlush(carrito);
    }

    @Test
    @DisplayName("Vaciar sin carrito: es idempotente, devuelve vacío y no guarda nada")
    void vaciarSinCarritoDebeSerIdempotente() {
      simularCompradorAutenticado();
      simularSinCarrito();

      CarritoRespuesta respuesta = carritoService.vaciar(CORREO);

      assertTrue(respuesta.items().isEmpty());
      assertDecimal("0.00", respuesta.subtotal());
      verify(carritoRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Vaciar un carrito que ya está vacío: devuelve vacío y no guarda nada")
    void vaciarCarritoVacioDebeSerIdempotente() {
      simularCompradorAutenticado();
      simularCarrito(carritoVacio());

      CarritoRespuesta respuesta = carritoService.vaciar(CORREO);

      assertTrue(respuesta.items().isEmpty());
      verify(carritoRepository, never()).saveAndFlush(any());
    }
  }

  // =====================================================================
  // SUBTOTAL, IVA Y TOTAL (consulta del carrito)
  // =====================================================================

  @Nested
  @DisplayName("Subtotal, IVA y total del carrito")
  class Subtotal {

    @Test
    @DisplayName("Comprador sin carrito: lista vacía y subtotal, IVA y total en 0.00")
    void sinCarritoDebeDevolverRespuestaVacia() {
      simularCompradorAutenticado();
      simularSinCarrito();

      CarritoRespuesta respuesta = carritoService.obtener(CORREO);

      assertTrue(respuesta.items().isEmpty());
      assertDecimal("0.00", respuesta.subtotal());
      assertDecimal("0.00", respuesta.iva());
      assertDecimal("0.00", respuesta.total());
      assertEquals(2, respuesta.subtotal().scale());
    }

    @Test
    @DisplayName("Subtotal de cada línea = precio x cantidad; el del carrito es la suma")
    void debeCalcularSubtotalPorLineaYDelCarrito() {
      Carrito carrito = carritoVacio();
      agregarItem(carrito, tomate, "2.50");   // 2000.00 x 2.50 = 5000.00
      agregarItem(carrito, maiz, "2.00");     // 389.00 x 2.00 = 778.00
      simularCompradorAutenticado();
      simularCarrito(carrito);

      CarritoRespuesta respuesta = carritoService.obtener(CORREO);

      assertDecimal("5000.00", respuesta.items().get(0).subtotal());
      assertDecimal("778.00", respuesta.items().get(1).subtotal());
      assertDecimal("5778.00", respuesta.subtotal());
      assertDecimal("0.00", respuesta.iva());
      assertDecimal("5778.00", respuesta.total());
    }

    @Test
    @DisplayName("El subtotal de la línea se redondea a 2 decimales con HALF_UP")
    void debeRedondearSubtotalDeLinea() {
      Producto producto = producto(12, "Aguacate", "3.33", UnidadMedida.KILOGRAMO);
      Carrito carrito = carritoVacio();
      agregarItem(carrito, producto, "1.25");   // 3.33 x 1.25 = 4.1625 -> 4.16
      simularCompradorAutenticado();
      simularCarrito(carrito);

      CarritoRespuesta respuesta = carritoService.obtener(CORREO);

      assertDecimal("4.16", respuesta.items().get(0).subtotal());
      assertDecimal("4.16", respuesta.subtotal());
      assertEquals(2, respuesta.items().get(0).subtotal().scale());
    }

    @Test
    @DisplayName("Usa el precio vigente del producto, no uno guardado en el carrito")
    void debeUsarPrecioVigenteDelProducto() {
      Carrito carrito = carritoVacio();
      agregarItem(carrito, tomate, "2.00");
      simularCompradorAutenticado();
      simularCarrito(carrito);
      tomate.setPrecio(new BigDecimal("2500.00"));   // el agricultor sube el precio

      CarritoRespuesta respuesta = carritoService.obtener(CORREO);

      assertDecimal("2500.00", respuesta.items().get(0).precioUnitario());
      assertDecimal("5000.00", respuesta.subtotal());
    }

    @Test
    @DisplayName("IVA 5 % solo en la categoría 7: total = subtotal + IVA")
    void debeCalcularIvaSoloParaCategoria7() {
      Producto conIva = conCategoria(
          producto(12, "Producto categoría 7", "2000.00", UnidadMedida.KILOGRAMO), 7);
      Producto sinIva = conCategoria(
          producto(13, "Producto categoría 1", "500.00", UnidadMedida.KILOGRAMO), 1);
      Carrito carrito = carritoVacio();
      agregarItem(carrito, conIva, "2.00");   // 4000.00, IVA 200.00
      agregarItem(carrito, sinIva, "3.00");   // 1500.00, IVA 0.00
      simularCompradorAutenticado();
      simularCarrito(carrito);

      CarritoRespuesta respuesta = carritoService.obtener(CORREO);

      assertDecimal("200.00", respuesta.items().get(0).iva());
      assertDecimal("0.00", respuesta.items().get(1).iva());
      assertDecimal("5500.00", respuesta.subtotal());
      assertDecimal("200.00", respuesta.iva());
      assertDecimal("5700.00", respuesta.total());
    }

    @Test
    @DisplayName("El IVA del carrito es la suma de los IVA ya redondeados de cada línea")
    void ivaDelCarritoSumaLosIvaIndividuales() {
      Producto a = conCategoria(
          producto(12, "Producto A", "10.10", UnidadMedida.KILOGRAMO), 7);
      Producto b = conCategoria(
          producto(13, "Producto B", "10.10", UnidadMedida.KILOGRAMO), 7);
      Carrito carrito = carritoVacio();
      agregarItem(carrito, a, "1.00");   // 10.10 x 5 % = 0.505 -> 0.51
      agregarItem(carrito, b, "1.00");   // 10.10 x 5 % = 0.505 -> 0.51
      simularCompradorAutenticado();
      simularCarrito(carrito);

      CarritoRespuesta respuesta = carritoService.obtener(CORREO);

      // 0.51 + 0.51 = 1.02 (y no 1.01, que saldría de redondear 20.20 x 5 %)
      assertDecimal("20.20", respuesta.subtotal());
      assertDecimal("1.02", respuesta.iva());
      assertDecimal("21.22", respuesta.total());
    }

    @Test
    @DisplayName("Informa el stock disponible y si alcanza para cada línea")
    void debeIndicarSiElStockEsSuficiente() {
      Carrito carrito = carritoVacio();
      agregarItem(carrito, tomate, "3.00");   // pide 3, hay 2  -> no alcanza
      agregarItem(carrito, maiz, "5.00");     // pide 5, hay 5  -> alcanza justo
      simularCompradorAutenticado();
      simularCarrito(carrito);
      when(loteProduccionRepository.mapaStock(any())).thenReturn(Map.of(
          ID_TOMATE, new BigDecimal("2.00"),
          ID_MAIZ, new BigDecimal("5.00")));

      CarritoRespuesta respuesta = carritoService.obtener(CORREO);

      assertDecimal("2.00", respuesta.items().get(0).cantidadDisponible());
      assertFalse(respuesta.items().get(0).stockSuficiente());
      assertDecimal("5.00", respuesta.items().get(1).cantidadDisponible());
      assertTrue(respuesta.items().get(1).stockSuficiente());
    }

    @Test
    @DisplayName("Producto sin información de stock: disponible 0 y stock insuficiente")
    void sinInformacionDeStockDebeMarcarInsuficiente() {
      Carrito carrito = carritoVacio();
      agregarItem(carrito, tomate, "1.00");
      simularCompradorAutenticado();
      simularCarrito(carrito);
      when(loteProduccionRepository.mapaStock(any())).thenReturn(Map.of());

      CarritoRespuesta respuesta = carritoService.obtener(CORREO);

      assertDecimal("0.00", respuesta.items().get(0).cantidadDisponible());
      assertFalse(respuesta.items().get(0).stockSuficiente());
    }

    @Test
    @DisplayName("Usuario con rol AGRICULTOR: lanza RolCompradorInvalidoException")
    void agricultorNoPuedeConsultarElCarrito() {
      when(usuarioRepository.findByCorreo(CORREO))
          .thenReturn(Optional.of(usuario(2, TipoUsuario.AGRICULTOR)));

      assertThrows(RolCompradorInvalidoException.class,
          () -> carritoService.obtener(CORREO));

      verifyNoInteractions(carritoRepository, loteProduccionRepository);
    }
  }
}
