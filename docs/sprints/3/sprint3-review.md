# Sprint 3 Review – AgroValle Connect

**Proyecto:** AgroValle Connect  
**Sprint:** Sprint 3  
**Periodo:** 17 de noviembre – 29 de noviembre de 2026  
**Equipo:** Ethan Alejandro Mezu Quizaboni, Julián David Peña Chocue, Bairon Palacios Urrutia, Nicolle Mera Gomez  

---

## 1. Objetivo del Sprint 3

Habilitar el flujo de compra en el backend (catálogo de productos, carrito de compras persistente y confirmación de pedidos) protegiendo el stock ante concurrencia mediante bloqueo pesimista (`PESSIMISTIC_WRITE`) y control optimista (`@Version`), sin alterar el modelo de datos base más allá de las tablas de carrito (`carrito` y `detalle_carrito`).

---

## 2. Resumen de historias de usuario comprometidas y entregadas

| ID | Historia de Usuario | Prioridad | Estimación | Estado | Evidencia técnica verificada |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **HU-18** | Carrito de compras (agregar, consultar, modificar cantidad, eliminar ítems y recalcular subtotal) | Must | 5 | Completado | Entidades `Carrito` y `DetalleCarrito`, `CarritoService`, `CarritoController` (`/api/v1/carrito`), validaciones de stock/rol y suite `carritoBDD.feature`. |
| **HU-19** | Realizar pedido (reserva de stock FIFO por lote, generación de `orden_compra` y `pedido_agricultor`, envío y liberación/confirmación) | Must | 5 | Completado | `PedidoService`, `PedidoController` (`/api/v1/pedidos`), asignación FIFO de lotes, trazabilidad `AGOTADO`, pruebas de concurrencia y suite `pedidoBDD.feature`. |
| **HU-20** | Visualizar catálogo de productos disponibles | Must | 5 | Completado | `CatalogoService`, `CatalogoController` (`GET /api/v1/catalogo`), consulta agregada sin N+1, cabecera `Cache-Control: no-store`, activación del escenario de HU-13 y suite `catalogoBDD.feature`. |

---

## 3. Incremento funcional demostrado

### 3.1. Catálogo de productos (`HU-20`)
- Consulta paginada y filtrable (`GET /api/v1/catalogo`) accesible para roles `COMPRADOR` y `AGRICULTOR`.
- Cálculo dinámico de `cantidadDisponible` sumando únicamente lotes en estado `DISPONIBLE` con existencia mayor a cero, ocultando productos agotados y reflejando cambios tras actualizaciones de inventario (`HU-13`).
- Protección de privacidad en `ProductoCatalogoRespuesta`: se expone únicamente nombre, categoría, precio, unidad de medida, municipio (`ubicacion_valle`), cantidad disponible, nombre del agricultor e imagen, omitiendo datos sensibles.

### 3.2. Carrito de compras persistente (`HU-18`)
- Endpoints `POST /api/v1/carrito/items`, `GET /api/v1/carrito`, `PATCH /api/v1/carrito/items/{idProducto}` y `DELETE /api/v1/carrito/items/{idProducto}` restringidos al rol `COMPRADOR` identificado por JWT.
- Recálculo de subtotales en el servidor usando `BigDecimal` (escala 2, `HALF_UP`) con el precio vigente del producto.
- Prevención de ítems duplicados mediante restricción `UNIQUE (id_carrito, id_producto)` y control de concurrencia (`409 CONFLICTO_CONCURRENCIA`).

### 3.3. Gestión y confirmación de pedidos (`HU-19`)
- Creación atómica (`@Transactional`) de `orden_compra`, agrupación de `pedido_agricultor` por cada agricultor involucrado en estado `PENDIENTE` y registro de `envio` con dirección de entrega (sin incluir `costo_envio` en el total de productos).
- Asignación automática FIFO de lotes (`fecha_cosecha` ascendente, desempate por `Id_lote`) con bloqueo pesimista ordenado por `Id_lote` para evitar *deadlocks*, registro de `detalle_lote` y trazabilidad `AGOTADO` cuando un lote llega a cero.
- Serialización de doble clic bloqueando la fila del carrito (`PESSIMISTIC_WRITE`), retornando `201 Created` en la primera petición y `400 CARRITO_VACIO` en la segunda.
- Métodos `confirmarPago` y `liberarReserva` preparados para la integración con `HU-07` y el job de vencimiento de plazo de pago.

---

## 4. Verificación de calidad y pruebas (TDD, BDD y CI)

- **Pruebas BDD (Cucumber / Gherkin en español):**
  - Se implementaron y ejecutaron los escenarios de `catalogoBDD.feature`, `carritoBDD.feature` y `pedidoBDD.feature` (incluyendo pedidos multi-agricultor, agotamiento total de lote con trazabilidad, validación de carrito vacío y doble clic).
  - Se activó y verificó en `controlInventarioBDD.feature` (`@HU-13`) la visibilidad inmediata de actualización y agotamiento de stock en el catálogo del comprador.
- **Pruebas unitarias, integración y concurrencia:**
  - Cobertura de servicios y controladores con JUnit 5, Mockito y MockMvc (`401`, `403`, `400`, `404`, `409`).
  - Pruebas de concurrencia sobre carreras por último stock, edición paralela de lote por agricultor y doble clic.
- **Calidad estática y cobertura:**
  - Ejecución exitosa de Maven (`BUILD SUCCESS`), cumplimiento de reglas Checkstyle y umbral global de cobertura JaCoCo.

---

## 5. Elementos fuera de alcance / pendientes para el siguiente incremento

- **Pasarela y procesamiento de pago (`HU-07`):** queda pendiente el flujo completo de pago del comprador que invoca `confirmarPago` y `liberarReserva`.
- **Consumo desde frontend:** las vistas de interfaz de catálogo, carrito y checkout se integrarán sobre los endpoints REST ya estabilizados.