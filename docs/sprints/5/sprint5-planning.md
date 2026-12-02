# Planning Sprint 5

**Fecha de creación:** 1 de diciembre de 2026
**Origen:** el contenido de HU-07 se planeó el 29 de noviembre para el Sprint 4 y pasó a este sprint el 1 de diciembre.

> [!NOTE]
> **Por qué HU-07 está en el Sprint 5 (1 de diciembre de 2026).** El equipo acordó dedicar el Sprint 4 solo a la funcionalidad pendiente de los sprints 2 y 3 (HU-04, HU-15 y los complementos de HU-20 y HU-13), que sale como **release 1.3.0**. Las historias planeadas como nuevas para el Sprint 4 pasan a este sprint para no superar la velocidad del equipo. Ver `docs/sprints/4/sprint4-planning.md` y la bitácora de daily scrum.
>
> HU-16 (Cancelar pedido cliente) **no** entra en este sprint: vuelve al backlog (O-7).

## 1. Objetivo y alcance del Sprint 5

El objetivo del Sprint 5 es **registrar el pago de los pedidos con pago contraentrega (HU-07)**. Se construye sobre el flujo de compra del Sprint 3 (HU-18, HU-19 y HU-20), donde el pedido nace en `PENDIENTE` con el stock reservado.

HU-07 estaba en el Sprint 3 según la definición de sprints, pero el planning de ese sprint la dejó fuera («El pago queda fuera (HU-07)»). Se planeó para el Sprint 4 y el 1 de diciembre pasó a este sprint.

| HU | Nombre | MoSCoW | Puntos |
| :--- | :--- | :--- | :--- |
| HU-07 | Pagos (contraentrega) | Must | 8 |
| | **Total** | | **8** |

La velocidad del Sprint 3 fue de 15 puntos. Dentro de HU-07 hay cuatro tareas que son **pendientes de HU-19** (T-07.1, T-07.2, T-07.9 y T-07.14): están marcadas en la tabla de tareas.

### Supuestos confirmados por el equipo

* **Pago contraentrega:** el comprador paga al recibir los productos. No se integra una pasarela de pagos.
* **Quién registra el pago:** el **agricultor dueño del pedido**, que coordina la entrega y recibe el dinero.
* **Envío gratis por ahora:** `envio.costo_envio` sigue en 0 (como lo deja HU-19). El monto a cobrar es solo el de los productos.
* **Pago por agricultor:** una orden con productos de varios agricultores genera un `pedido_agricultor` por cada uno, y cada uno entrega y cobra por separado. El pago es **por pedido**, no por orden.
* **Plazo de entrega y cobro: 7 días.** Si en ese plazo el pedido no se paga, se cancela solo y el stock vuelve al inventario.
* **Entrega no pagada:** el pedido se cancela y el **stock vuelve al catálogo**. Además, se le cuenta al comprador como entrega fallida (sección 2, «Entregas fallidas»).
* **HU-07** es solo backend (API). Las pantallas del pago las hace en paralelo un integrante del equipo.
* Los estados de transporte («En preparación», «En camino») llegan con HU-06; entonces el pago se registrará al pasar a «Entregado».
* **Cambios en la base de datos:** T-07.1 y T-07.2 migran tablas en Supabase. Se aplican antes de desplegar el backend de este sprint, porque el CD no migra la base de datos.
  * **Actualización (1 de diciembre):** desde el Sprint 4 el esquema lo gestiona Flyway (T-INF.1 a T-INF.3 y O-13 del planning del Sprint 4). T-07.1 y T-07.2 se escriben como migraciones nuevas en `backend/src/main/resources/db/migration/` (`V3__...`, `V4__...`) en lugar de `schema.sql`, y el backend las aplica solo al desplegarse en staging y en producción.

---

## 2. Historias de Usuario a realizar

### HU-07: Pagos (Must · 8)

| Historia de Usuario | Detalles |
| :--- | :--- |
| **Descripción** | Como comprador, quiero realizar el pago de forma segura de mis productos a través de la misma aplicación. |
| **Priorización** | Must |
| **Estimación** | 8 |
| **Escenario BDD** | **Given:** El usuario tiene un pedido confirmado con el valor total de la compra.<br>**When:** Selecciona un método de pago y realiza la transacción al agricultor.<br>**Then:** El sistema valida el pago, registra la transacción y actualiza el estado del pedido como pagado. |

#### Decisión: pago contraentrega

El escenario BDD se cumple sin cambiar su texto: el comprador **selecciona el método de pago** (`CONTRAENTREGA`) al realizar el pedido y **paga al agricultor** en la entrega. El sistema **valida** que el monto recibido coincida, **registra la transacción** en `pago` y marca el pedido como **`PAGADO`**.

* **Por qué:** no hay que integrar una pasarela (sandbox, credenciales, webhooks), no se manejan datos de tarjetas y el comprador revisa los productos antes de pagar, algo habitual en la compra de productos agrícolas.
* **Monto a cobrar por pedido** = `subtotal_pedido` + IVA de sus productos (suma de `detalle_compra.iva` de ese agricultor). `subtotal_pedido` no incluye el IVA.
* **A futuro:** `metodo_pago` deja abierta la puerta a una pasarela (`PASARELA`) sin rehacer el flujo.

| Momento | Estado del pedido | Registro en `pago` | Stock |
| :--- | :--- | :--- | :--- |
| **Realizar pedido** (HU-19) | `PENDIENTE` | `CONTRAENTREGA`, `PENDIENTE`, monto a cobrar | Reservado |
| **Entrega pagada** | `PAGADO` | `APROBADO`, con fecha y hora del pago | Descontado definitivamente |
| **Entrega no pagada** (el comprador no recibe o no paga) | `CANCELADO` | `RECHAZADO`; suma una entrega fallida al comprador | Devuelto a los lotes |
| **Plazo de 7 días vencido** (job) | `CANCELADO` | `ANULADO` | Devuelto a los lotes |

Endpoints propuestos (agricultor dueño del pedido):
* `POST /api/v1/pedidos/recibidos/{idPedido}/pago`, con `{ "montoRecibido": 58000 }`: registra el pago contraentrega.
* `POST /api/v1/pedidos/recibidos/{idPedido}/pago/rechazo`: registra una entrega no pagada.

#### Entregas fallidas: bloqueo de contraentrega

El equipo propuso cobrar una multa al comprador que no paga una entrega, para cubrir los gastos del agricultor. **Con contraentrega no hay cómo cobrarla:** el sistema no guarda ningún medio de pago del comprador, y quien no pagó la entrega difícilmente pagará una multa después. Además, una multa a un consumidor debe estar en términos y condiciones aceptados de antemano. Por eso, en este sprint:

* Cada entrega no pagada **suma una entrega fallida** al comprador. Se cuentan los pagos `RECHAZADO` de sus pedidos, sin columnas nuevas.
* Al llegar a **2 entregas fallidas** (propiedad `agrovalle.pagos.max-entregas-fallidas`), el comprador **ya no puede realizar pedidos con contraentrega** (`403 CONTRAENTREGA_BLOQUEADA`). Mientras no exista otro método de pago, eso le impide comprar hasta que un administrador lo revise.
* **La multa queda en el backlog:** podrá cobrarse cuando exista una pasarela de pago y los términos y condiciones la incluyan. Ver la observación O-6.

#### Ajustes necesarios al código de HU-19

Estos problemas son **funcionalidad pendiente de HU-19 (Sprint 3)**. Se resuelven en este sprint junto con HU-07 porque el pago contraentrega depende de ellos, pero sus tareas quedan marcadas como «Pendiente de HU-19» para que se vean como trabajo de esa historia: **T-07.1, T-07.2, T-07.9 y T-07.14**. T-07.1 y T-07.2 son migraciones de la base de datos en Supabase.

| Problema | Por qué falla con contraentrega |
| :--- | :--- |
| `VencimientoPedidosJob` cancela los pedidos `PENDIENTE` a los **30 minutos** (`plazo-pago-minutos`) | Una entrega tarda días: todo pedido se cancelaría y devolvería su stock antes de que llegue el camión. |
| `pago` tiene `UNIQUE ("Id_orden")` | Permite un solo pago por orden, y con varios agricultores hay un pago por pedido. |
| `pago.fecha_pago`, `orden_compra.fecha_orden` y `detalle_lote.fecha_asignacion` son `time with time zone` | Guardan la hora sin la fecha: no se sabe qué día se compró, se pagó o se asignó el lote (lo necesitan HU-09, consultar orden, y HU-14, historial de compras). |
| `confirmarPago` y `liberarReserva` trabajan por orden | Cada agricultor cobra, o falla su entrega, por separado. |

#### Tareas (HU-07)

| ID Tarea | Descripción técnica | Componente/Tecnología | Atributo ISO 25010 |
| :--- | :--- | :--- | :--- |
| **T-07.1** | **Pendiente de HU-19 (Sprint 3).** Migración de `pago` en `schema.sql` y en Supabase: `"Id_pedido_agricultor"` (FK, `UNIQUE`), quitar `UNIQUE ("Id_orden")`, `fecha_pago` a `timestamp with time zone` que admite nulos (vacía hasta que se paga), `CHECK (monto > 0)`. Script con verificación previa de que la tabla no tenga filas en conflicto | PostgreSQL, `schema.sql` | Fiabilidad |
| **T-07.2** | **Pendiente de HU-19 (Sprint 3).** Migración de fechas en `schema.sql` y en Supabase: `orden_compra.fecha_orden` y `detalle_lote.fecha_asignacion` pasan de `time with time zone` a `timestamp with time zone`. Las filas existentes solo tienen la hora, así que la fecha se completa con `pedido_agricultor.fecha_creacion` de la misma orden (columna nueva, `UPDATE ... FROM`, borrar la vieja y renombrar). Entidades `OrdenCompra` y `DetalleLote` de `OffsetTime` a `OffsetDateTime`; `PedidoService` y `AsignacionLotesService` guardan `OffsetDateTime.now()` | PostgreSQL, `schema.sql`, JPA | Fiabilidad |
| **T-07.3** | Enums `MetodoPago` (`CONTRAENTREGA`) y `EstadoPago` (`PENDIENTE`, `APROBADO`, `RECHAZADO`, `ANULADO`); entidad `Pago` y su repositorio | Spring Data JPA | Mantenibilidad |
| **T-07.4** | Ajuste a HU-19: `RealizarPedidoSolicitud` recibe `metodoPago` (obligatorio; por ahora solo `CONTRAENTREGA`). `PedidoService.realizar` crea un `pago` `PENDIENTE` por pedido con el monto a cobrar, en la misma transacción del pedido | Jakarta Validation, `@Transactional` | Adecuación funcional |
| **T-07.5** | `PedidoRespuesta` (HU-19) muestra el método de pago y, por agricultor, el monto a pagar contraentrega | Java records | Usabilidad |
| **T-07.6** | Refactorizar `PedidoEstadoService` para trabajar **por pedido**: `confirmarPago(idPedido, montoRecibido)` y `liberarReserva(idPedido, estadoPago)`, cada uno con `UPDATE ... WHERE estado = 'PENDIENTE'`, devolviendo solo los lotes de ese pedido y dejando el pago en el estado indicado (`RECHAZADO` o `ANULADO`). Lo reutilizan T-07.8, T-07.9 y, más adelante, HU-16 | Spring `@Transactional`, JPA | Fiabilidad |
| **T-07.7** | Registrar el pago: valida dueño, estado y monto; en una sola transacción pasa el pedido a `PAGADO` y el pago a `APROBADO` con `fecha_pago` | Spring `@Service`, `@Transactional` | Fiabilidad |
| **T-07.8** | Registrar una entrega no pagada: pedido a `CANCELADO`, pago a `RECHAZADO` y stock devuelto (reutiliza T-07.6), en una sola transacción | Spring `@Transactional` | Fiabilidad |
| **T-07.9** | **Pendiente de HU-19 (Sprint 3).** Cambiar `VencimientoPedidosJob`: el plazo pasa de 30 minutos a `agrovalle.pedidos.plazo-entrega-horas` (por defecto 168 = 7 días); cancela por pedido y deja el pago en `ANULADO` | Spring `@Scheduled`, `application.yml` | Fiabilidad |
| **T-07.10** | Bloqueo por entregas fallidas: al realizar un pedido, contar los pagos `RECHAZADO` del comprador (una consulta) y rechazar el pedido si llegan a `agrovalle.pagos.max-entregas-fallidas` (por defecto 2), con `ContraentregaBloqueadaException` | Spring Data JPA, `application.yml` | Fiabilidad |
| **T-07.11** | «Mis pedidos» del agricultor (`GET /pedidos/recibidos`) muestra método de pago, monto a cobrar, estado del pago y fecha de pago | Java records | Usabilidad |
| **T-07.12** | Agregar los dos `POST` a `PedidoController`, con control de rol `AGRICULTOR` y propiedad del pedido, y `Cache-Control: no-store` | Spring Web, Spring Security | Seguridad |
| **T-07.13** | Excepciones: reutilizar `MontoPagoInvalidoException` (el mensaje indica el monto esperado) y `EstadoPedidoInvalidoException`; agregar `ContraentregaBloqueadaException` (`403 CONTRAENTREGA_BLOQUEADA`); mapear en `GlobalExceptionHandler` el `UNIQUE` de `pago` como `409` | `@RestControllerAdvice` | Usabilidad |
| **T-07.14** | **Pendiente de HU-19 (Sprint 3).** Actualizar las pruebas existentes de HU-19 (`PedidoServiceTest`, `PedidoEstadoServiceTest`, `VencimientoPedidosJobTest`, `PedidoConcurrenciaTest`, `pedidoBDD.feature`) al trabajo por pedido, al `metodoPago` y a las fechas completas | JUnit 5, Cucumber | Mantenibilidad |
| **T-07.15** | Pruebas unitarias y de controlador de HU-07: monto exacto, monto distinto, pedido ajeno, comprador intenta registrar, pedido ya pagado o cancelado, entrega no pagada devuelve stock, orden con dos agricultores (uno paga y el otro no), bloqueo al llegar a 2 entregas fallidas | JUnit 5, Mockito, MockMvc | Mantenibilidad |
| **T-07.16** | Prueba de concurrencia: pago frente a vencimiento y doble registro de pago sobre el mismo pedido; solo uno cambia el estado y el stock no se toca dos veces | `ExecutorService`, `CountDownLatch` | Fiabilidad |
| **T-07.17** | Escenarios BDD `pagoBDD.feature`: pedido con pago contraentrega, entrega pagada (`PAGADO`), monto incorrecto, entrega no pagada (stock vuelve al catálogo), comprador bloqueado tras 2 entregas fallidas, agricultor ajeno, comprador intenta registrar el pago | Cucumber | Adecuación funcional |

#### Validaciones (HU-07)

| ID | Validación | Regla | Respuesta |
| :--- | :--- | :--- | :--- |
| **V-07.1** | Método de pago | Obligatorio al realizar el pedido; por ahora solo `CONTRAENTREGA` | `400 VALIDACION_FALLIDA` |
| **V-07.2** | Autenticación | Sin token o con token inválido | `401` |
| **V-07.3** | Rol y propiedad | Solo el agricultor dueño del pedido registra el pago o el rechazo; otro agricultor o un comprador no pueden | `403 AGRICULTOR_NO_AUTORIZADO` |
| **V-07.4** | Pedido existe | `idPedido` existe | `404 PEDIDO_NO_ENCONTRADO` |
| **V-07.5** | Estado | Solo desde `PENDIENTE`; un pedido pagado o cancelado no se vuelve a tocar | `409 ESTADO_PEDIDO_INVALIDO` |
| **V-07.6** | Monto | Obligatorio, mayor que 0, máximo 2 decimales e igual al monto a cobrar del pedido | `400 VALIDACION_FALLIDA` / `400 MONTO_PAGO_INVALIDO` |
| **V-07.7** | Un solo pago por pedido | Dos registros simultáneos: uno `200`, el otro `409` | `200` / `409 ESTADO_PEDIDO_INVALIDO` |
| **V-07.8** | Todo o nada | Si falla el registro del pago, el pedido no cambia de estado | Rollback |
| **V-07.9** | Stock | Al pagar no se toca el stock (ya se descontó al crear el pedido); al rechazar se devuelve exactamente lo de `detalle_lote` | Integridad en BD |
| **V-07.10** | Independencia por agricultor | En una orden con varios agricultores, pagar o rechazar un pedido no cambia los demás | `200` |
| **V-07.11** | Vencimiento | El job solo cancela pedidos `PENDIENTE` con 7 días cumplidos, cada uno en su propia transacción | Estado `CANCELADO`, pago `ANULADO` |
| **V-07.12** | Fechas completas | `fecha_orden`, `fecha_asignacion` y `fecha_pago` guardan fecha y hora; las filas existentes conservan su hora con la fecha del pedido | Integridad en BD |
| **V-07.13** | Entregas fallidas | Con 2 o más pagos `RECHAZADO`, el comprador no puede realizar pedidos con contraentrega; el carrito no se modifica | `403 CONTRAENTREGA_BLOQUEADA` |

---

## 3. Concurrencia

Se mantiene la estrategia del Sprint 3: cada cambio de estado es un `UPDATE ... WHERE estado = 'PENDIENTE'` y gana el primero.

| Escenario | Riesgo | Mecanismo | Resultado esperado |
| :--- | :--- | :--- | :--- |
| **Pago y vencimiento del plazo al mismo tiempo** | Registrar el pago de un pedido que ya devolvió su stock | `UPDATE ... WHERE estado = 'PENDIENTE'` por pedido | Gana el primero; el otro recibe `409 ESTADO_PEDIDO_INVALIDO` y no toca el stock |
| **Doble clic en «Registrar pago»** | Dos pagos para el mismo pedido | Mismo `UPDATE` + `UNIQUE` de `pago."Id_pedido_agricultor"` | Un solo pago; la segunda solicitud recibe `409` |
| **Pago y rechazo al mismo tiempo** | Pedido pagado con el stock devuelto | Mismo `UPDATE` | Gana el primero |

---

## 4. Observaciones sobre la definición de sprints

Estas observaciones se escribieron en el planning del Sprint 4 y pasaron a este documento con HU-07. Conservan su número para no romper las referencias de la bitácora.

| # | Observación | Propuesta |
| :--- | :--- | :--- |
| **O-1** | HU-07 entra al Sprint 5 (pasó del Sprint 4 el 1 de diciembre). Las otras HU que la definición asignaba al Sprint 4 (HU-05 y HU-09) pasan al Sprint 6, y cada sprint siguiente se ajusta. | Actualizar el documento de definición de sprints. |
| **O-2** | HU-09 aparece en el Sprint 4 y otra vez en el Sprint 5 de la definición. | Dejarla en un solo sprint. |
| **O-3** | HU-17 (Cancelar pedido agricultor, Should, 5) no está en ningún sprint. Con contraentrega ya no hay reembolso, así que se simplifica. | Ubicarla en algún sprint. |
| **O-4** | El sprint tiene 8 puntos; la velocidad del Sprint 3 fue de 15. | Margen para las tareas pendientes de HU-19 (T-07.1, T-07.2, T-07.9 y T-07.14), en especial las migraciones en Supabase y el ajuste de las pruebas de HU-19. |
| **O-5** | Transportadoras (idea del equipo para HU-06): el agricultor asigna el pedido a una transportadora, visible para el comprador con logo, nombre, celular y correo; la transportadora envía la prueba de entrega y el agricultor marca el pedido como entregado. | Considerarla en el sprint de HU-06 y HU-10. |
| **O-6** | Multa por entrega no pagada (idea del equipo): cobrarle al comprador los gastos del agricultor. Con contraentrega no se puede cobrar, y debe estar en los términos y condiciones. | Nueva HU en el backlog para cuando exista una pasarela de pago y términos y condiciones aceptados al registrarse; hasta entonces aplica el bloqueo de contraentrega (T-07.10). |
| **O-7** | HU-16 (Cancelar pedido cliente, Must, 5) salió del Sprint 4 el 30 de noviembre y no entra en el Sprint 5 (acuerdo del 1 de diciembre). Su diseño (cancelar la orden completa solo si todos sus pedidos están `PENDIENTE`, reutilizando `liberarReserva` de T-07.6) sigue siendo válido. | Dejarla en el backlog y planearla después de HU-07, porque depende de T-07.6. |

---

## 5. Orden de ejecución sugerido

1. **Contrato de endpoints** (primer día): cuerpo de `POST /pedidos` con `metodoPago`, respuestas con el monto a cobrar y los dos `POST` del agricultor, para que las pantallas avancen en paralelo.
2. **Pendientes de HU-19: migraciones** (T-07.1 y T-07.2): se aplican primero en Supabase, antes de desplegar el backend del sprint en staging, porque el CD no migra la base de datos.
3. **Modelo y refactor por pedido** (T-07.3 a T-07.6), con el ajuste de las pruebas de HU-19 (T-07.14, pendiente de HU-19). Desbloquea el resto de HU-07.
4. **Registro del pago y del rechazo** (T-07.7, T-07.8, T-07.11 a T-07.13).
5. **Job de vencimiento** (T-07.9, pendiente de HU-19) **y bloqueo por entregas fallidas** (T-07.10).
6. **Pruebas nuevas** (T-07.15 a T-07.17).

**Demo del sprint:**
1. El comprador realiza un pedido con pago contraentrega y ve el monto a pagar a cada agricultor.
2. El agricultor ve en «Mis pedidos» el monto a cobrar y registra el pago recibido: el pedido pasa a `PAGADO`.
3. En otro pedido, el agricultor registra una entrega no pagada: el pedido se cancela y el stock vuelve al catálogo.
4. Un comprador con 2 entregas fallidas intenta comprar y recibe el bloqueo de contraentrega.
