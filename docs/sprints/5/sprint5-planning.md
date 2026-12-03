# Planning Sprint 5

**Fecha de creación:** 1 de diciembre de 2026
**Última modificación:** 2 de diciembre de 2026
**Origen:** el contenido de HU-07 se planeó el 29 de noviembre para el Sprint 4 y pasó a este sprint el 1 de diciembre.

> [!IMPORTANT]
> **Modificación del alcance (2 de diciembre de 2026).** Al comparar el documento de diseño (`DiseñoAgrovalle`) con lo que hay en la release 1.3.1, el equipo encontró que **siete pantallas del diseño no existen en el frontend aunque su backend ya está hecho** (HU-02, HU-13, HU-18, HU-19 y HU-20). El equipo acordó **completar esa interfaz en este sprint**, en tres fases y en este orden:
>
> 1. **Agricultor:** publicar producto (HU-02) y, después, editar el producto y sus lotes (HU-13), lo que habilita el botón «Editar» del inventario.
> 2. **Comprador:** página de inicio con el catálogo y los filtros por categoría y municipio (HU-20, HU-04 y HU-15), carrito (HU-18) y datos y confirmación del pedido con pago contraentrega (HU-19).
> 3. **Agricultor:** pantalla de pedidos, donde llega el pedido que confirmó el comprador (HU-19).
>
> Si al conectar una pantalla falta algo en el backend o algo no funciona como debe en producción, se corrige dentro de la tarea de esa HU. Ver la sección 3 y las observaciones O-14 a O-18.

> [!NOTE]
> **Por qué HU-07 está en el Sprint 5 (1 de diciembre de 2026).** El equipo acordó dedicar el Sprint 4 solo a la funcionalidad pendiente de los sprints 2 y 3 (HU-04, HU-15 y los complementos de HU-20 y HU-13), que sale como **release 1.3.0**. Las historias planeadas como nuevas para el Sprint 4 pasan a este sprint para no superar la velocidad del equipo. Ver `docs/sprints/4/sprint4-planning.md` y la bitácora de daily scrum.
>
> HU-16 (Cancelar pedido cliente) **no** entra en este sprint: vuelve al backlog (O-7).

## 1. Objetivo y alcance del Sprint 5

El objetivo del Sprint 5 es **registrar el pago de los pedidos con pago contraentrega (HU-07)**. Se construye sobre el flujo de compra del Sprint 3 (HU-18, HU-19 y HU-20), donde el pedido nace en `PENDIENTE` con el stock reservado.

HU-07 estaba en el Sprint 3 según la definición de sprints, pero el planning de ese sprint la dejó fuera («El pago queda fuera (HU-07)»). Se planeó para el Sprint 4 y el 1 de diciembre pasó a este sprint.

Desde el 2 de diciembre el sprint también **completa la interfaz pendiente de historias cuyo backend ya existe** (sección 3).

| HU | Nombre | MoSCoW | Puntos |
| :--- | :--- | :--- | :--- |
| HU-07 | Pagos (contraentrega) | Must | 8 |
| Complemento de HU-02 | Frontend: publicar producto | Must | 2 |
| Complemento de HU-13 | Frontend: editar producto y lotes | Must | 3 |
| Complemento de HU-20 | Frontend: inicio del comprador (con los filtros de HU-04 y HU-15) | Must | 2 |
| Complemento de HU-18 | Frontend: carrito de compras | Must | 3 |
| Complemento de HU-19 | Frontend: datos y confirmación del pedido, y pedidos del agricultor | Must | 2 |
| | **Total estimado** | | 20 |

La velocidad del Sprint 3 fue de 15 puntos. Dentro de HU-07 hay cuatro tareas que son **pendientes de HU-19** (T-07.1, T-07.2, T-07.9 y T-07.14): están marcadas en la tabla de tareas.

### Supuestos confirmados por el equipo

* **Pago contraentrega:** el comprador paga al recibir los productos. No se integra una pasarela de pagos.
* **Quién registra el pago:** el **agricultor dueño del pedido**, que coordina la entrega y recibe el dinero.
* **Envío gratis por ahora:** `envio.costo_envio` sigue en 0 (como lo deja HU-19). El monto a cobrar es solo el de los productos.
* **Pago por agricultor:** una orden con productos de varios agricultores genera un `pedido_agricultor` por cada uno, y cada uno entrega y cobra por separado. El pago es **por pedido**, no por orden.
* **Plazo de entrega y cobro: 3 días.** Los envíos en el Valle del Cauca no suelen tardar más de 2 días; el tercer día es margen para retrasos (acuerdo del 2 de diciembre, O-18; antes eran 7 días). Si en ese plazo el pedido no se paga, se cancela solo y el stock vuelve al inventario.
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
| **Plazo de 3 días vencido** (job) | `CANCELADO` | `ANULADO` | Devuelto a los lotes |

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
| **T-07.9** | **Pendiente de HU-19 (Sprint 3).** Cambiar `VencimientoPedidosJob`: el plazo pasa de 30 minutos a `agrovalle.pedidos.plazo-entrega-horas` (por defecto 72 = 3 días; antes 168 = 7 días, ver O-18); cancela por pedido y deja el pago en `ANULADO` | Spring `@Scheduled`, `application.yml` | Fiabilidad |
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
| **V-07.11** | Vencimiento | El job solo cancela pedidos `PENDIENTE` con 3 días cumplidos, cada uno en su propia transacción | Estado `CANCELADO`, pago `ANULADO` |
| **V-07.12** | Fechas completas | `fecha_orden`, `fecha_asignacion` y `fecha_pago` guardan fecha y hora; las filas existentes conservan su hora con la fecha del pedido | Integridad en BD |
| **V-07.13** | Entregas fallidas | Con 2 o más pagos `RECHAZADO`, el comprador no puede realizar pedidos con contraentrega; el carrito no se modifica | `403 CONTRAENTREGA_BLOQUEADA` |

---

## 3. Frontend pendiente con backend ya implementado (desde el 2 de diciembre)

Se construyen las pantallas del documento de diseño cuyos endpoints ya existen. Las tareas siguen la numeración de cada HU y cada una se publica en el GitHub Project como **sub-issue de su HU**.

### Forma de trabajo

* **Una rama por funcionalidad**, creada desde `develop`, para no acumular todo en una sola rama (ver la tabla de abajo). Un integrante del equipo hace los commits y los Pull Requests.
* **Primero staging, después producción:** cada funcionalidad se prueba contra la base de datos de staging (`develop`). Solo cuando funciona allí pasa a `main` y a producción.
* **Avance controlado:** las fases se hacen en orden y no se empieza la siguiente hasta que el equipo apruebe la anterior.
* **Backend:** si una pantalla necesita un ajuste en el servidor, se hace en la misma rama y queda como tarea de la HU (T-02.15, T-13.24 y T-19.22). Ningún ajuste de este bloque cambia tablas; si alguno lo necesitara, se consulta antes con el equipo y se escribe como migración de Flyway.
* **Funcionalidades sin backend («Próximamente», O-17):** lo que el diseño muestra pero no se desarrolla en este sprint **sí aparece en la pantalla**, igual que el filtro «Fechas de cosecha»: se ve deshabilitado (en gris), no hace nada al hacer clic y al pasar el mouse muestra «Próximamente». Las opciones del menú sin página tampoco llevan a ningún lado y muestran el mismo aviso. Se usa un solo componente para que todas se vean igual.

| Fase | Funcionalidad | HU | Rama | Tareas |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Publicar producto | HU-02 | `feature/frontend-publicar-producto` | T-02.11 a T-02.17 |
| 1 | Editar producto y lotes | HU-13 | `feature/frontend-editar-producto` | T-13.24 a T-13.29 |
| 2 | Inicio del comprador | HU-20 (HU-04 y HU-15) | `feature/frontend-inicio-comprador` | T-20.22 a T-20.24 |
| 2 | Carrito | HU-18 | `feature/frontend-carrito` | T-18.14 a T-18.17 |
| 2 | Datos y confirmación del pedido | HU-19 | `feature/frontend-confirmar-pedido` | T-19.19 a T-19.21 |
| 3 | Pedidos del agricultor | HU-19 | `feature/frontend-pedidos-agricultor` | T-19.22 a T-19.25 |

### Fase 1: Agricultor

#### Publicar producto (complemento de HU-02)

Backend existente: `POST /api/v1/productos` (Sprint 2) registra el producto con su primer lote. El backend genera el código del lote y lo deja en estado `DISPONIBLE`.

| ID Tarea | Descripción técnica | Componente/Tecnología | Atributo ISO 25010 |
| :--- | :--- | :--- | :--- |
| **T-02.11** | Página «Publicar nuevo producto» (`/inventario/publicar`) según el diseño. **Información general:** nombre, tipo de producto, categoría (lista con las 7 categorías), unidad de medida (valores de `UnidadMedida`), precio por unidad e imagen (selector de archivo con vista previa; al publicar, primero se sube con T-02.15 y luego se envía su URL). **Información del lote:** fecha de cosecha, cantidad producida, cantidad disponible y ubicación del lote o finca. El código y el estado del lote **no se piden**, porque los asigna el backend; el formulario lo indica con un texto informativo | React, React Hook Form | Adecuación funcional |
| **T-02.12** | Validación del formulario con las mismas reglas del backend: campos obligatorios, precio mayor que 0, cantidades mayores que 0, cantidad disponible no mayor que la producida y fecha de cosecha no posterior a hoy. Se muestra el aviso del diseño sobre la edición del lote después de publicar | Zod | Fiabilidad |
| **T-02.13** | Servicio `publicarProducto`: envía `POST /api/v1/productos` con `agricultorId` tomado del claim `id` del JWT (`session.ts` todavía no lo lee). Muestra los errores del backend (`400`, `403`) con su mensaje; al publicar, vuelve al inventario con un aviso de éxito y el producto ya en la lista | Axios, React Router | Usabilidad |
| **T-02.14** | Conectar el botón flotante «Publicar nuevo producto» del inicio y del inventario a la página nueva. «Cancelar» vuelve sin guardar | React Router | Usabilidad |
| **T-02.15** | **Backend (O-15).** `POST /api/v1/productos/imagenes` (`multipart/form-data`, solo `AGRICULTOR`): valida que el archivo sea JPG, PNG o WEBP y que no supere 5 MB, lo sube al bucket público de Supabase Storage con un nombre único (UUID) y devuelve su URL pública. Usa la API REST de Storage con `RestClient`, sin dependencias nuevas. La URL se guarda en la columna `imagen` que ya existe (`character varying`), así que **no cambia la base de datos**. Errores: `400 IMAGEN_INVALIDA`, `413` por tamaño y `503 ALMACENAMIENTO_NO_DISPONIBLE` si Storage falla o no está configurado. Pruebas unitarias y de controlador con el cliente de Storage simulado | Spring Web (`MultipartFile`, `RestClient`), Spring Security, JUnit 5, MockMvc | Seguridad |
| **T-02.16** | **Configuración de Storage (O-15).** Crear el bucket público `productos` en el proyecto de Supabase de staging y en el de producción. Agregar las variables `SUPABASE_URL`, `SUPABASE_SERVICE_KEY` y `SUPABASE_BUCKET` en los servicios de Render (nunca en GitHub ni en el repositorio) y `spring.servlet.multipart.max-file-size: 5MB` en `application.yml`. Si faltan las variables, el backend **arranca igual** y solo falla la subida (`503`), para no tumbar producción. Al arrancar, el log indica si Storage quedó configurado o qué variable falta, y si `SUPABASE_URL` trae una ruta de más (por ejemplo `/rest/v1/`) se usa solo `https://<ref>.supabase.co` (ajuste del 2 de diciembre, tras la prueba en local). Documentarlo en el README | Supabase Storage, Render, `application.yml` | Fiabilidad |
| **T-02.17** | Pruebas en staging: publicar un producto con imagen y verlo en el inventario y en el catálogo; imagen de otro formato o de más de 5 MB; formulario con datos inválidos; sesión vencida | Prueba manual en staging | Fiabilidad |

#### Editar producto y lotes (complemento de HU-13)

Backend existente: `PATCH /api/v1/productos/{idProducto}` (precio e imagen) y `PATCH /api/v1/productos/{idProducto}/lotes/{idLote}` (Sprint 2). **Falta un endpoint que liste los lotes de un producto** (pendiente de O-12 del Sprint 4); se crea en T-13.24.

| ID Tarea | Descripción técnica | Componente/Tecnología | Atributo ISO 25010 |
| :--- | :--- | :--- | :--- |
| **T-13.24** | **Backend.** `GET /api/v1/productos/mios/{idProducto}`: devuelve el producto (los mismos datos del inventario) y sus lotes con id, código, fecha de cosecha, cantidad producida, cantidad disponible, ubicación y estado actual (el último registro de trazabilidad). Solo el dueño del producto: otro agricultor recibe `403` y un id inexistente, `404`. No cambia la base de datos. Pruebas unitarias y de controlador | Spring Web, Spring Data JPA, JUnit 5, MockMvc | Adecuación funcional |
| **T-13.25** | Habilitar el botón «Editar» de la tarjeta del inventario (hoy deshabilitado con «Próximamente», T-13.21) para que abra `/inventario/{idProducto}/editar` | React Router | Usabilidad |
| **T-13.26** | Página «Editar producto publicado» según el diseño. Nombre, tipo, categoría y unidad de medida se muestran **en solo lectura**; el precio y la imagen se pueden editar (`PATCH /productos/{idProducto}`); la imagen nueva se sube primero con T-02.15 y se envía su URL. «Guardar cambios» envía solo lo que cambió, porque el backend rechaza una solicitud sin cambios | React, React Hook Form, Zod | Adecuación funcional |
| **T-13.27** | Tabla «Registro de lotes» con id, código, fecha de cosecha y estado de cada lote del producto (T-13.24). Al hacer clic en una fila se despliega debajo el detalle del lote con los campos del diseño; otro clic lo cierra | React | Usabilidad |
| **T-13.28** | Campos del lote según las reglas del backend. **DISPONIBLE:** solo la cantidad disponible (acepta 0 y no puede superar la producida; en 0 el lote pasa a AGOTADO). **AGOTADO:** cantidad producida, cantidad disponible (mayor que 0 y no mayor que la producida) y fecha de cosecha (no posterior a hoy); al guardar, el lote se reabastece y vuelve a DISPONIBLE. Código, ubicación y estado se muestran siempre en solo lectura. Se guarda con `PATCH /productos/{idProducto}/lotes/{idLote}` y la fila muestra el `estadoLote` que devuelve la respuesta | React Hook Form, Zod, Axios | Fiabilidad |
| **T-13.29** | Pruebas en staging: editar el precio, agotar un lote y reabastecerlo, intentar superar la cantidad producida, abrir el producto de otro agricultor | Prueba manual en staging | Fiabilidad |

### Fase 2: Comprador

#### Inicio del comprador (complemento de HU-20, con HU-04 y HU-15)

Backend existente: `GET /api/v1/catalogo` y `GET /api/v1/catalogo/{idProducto}`, con los filtros por categoría y municipio (Sprints 3 y 4).

| ID Tarea | Descripción técnica | Componente/Tecnología | Atributo ISO 25010 |
| :--- | :--- | :--- | :--- |
| **T-20.22** | Menú lateral del comprador según el diseño (Inicio, Mi carrito, Ofertas y Mis pedidos), reutilizando el layout y el menú del agricultor con las opciones según el rol. Componente común «Próximamente» (deshabilitado, en gris y con el aviso al pasar el mouse) para todo lo que no se desarrolla en este sprint (O-17): en el menú del comprador, Ofertas y Mis pedidos; en el del agricultor, Estadísticas, Ofertas y Configuraciones. Ninguna de esas opciones lleva a otra página | React, React Router | Mantenibilidad |
| **T-20.23** | La página de inicio del comprador reemplaza la pantalla provisional (`HomePage`): saludo con el nombre, banner, tarjetas de categorías (filtro de HU-04), barra de filtros con el municipio (HU-15), grilla de productos publicados y paginación. Reutiliza los componentes del inicio del agricultor, sin el filtro de fechas de cosecha (el diseño del comprador no lo tiene). El saludo va en la barra superior y la franja de ofertas debajo, como en el diseño. La tarjeta del comprador muestra precio, unidad y nombre, la calificación y el botón del carrito (sin agricultor ni municipio). Sin backend (O-17): **estrellas grises**, franja de ofertas y botón del carrito con «Próximamente» al pasar el mouse | React, hooks propios (`useConsultaPaginada`) | Adecuación funcional |
| **T-20.24** | Pruebas en staging: el comprador ve los productos publicados, filtra por categoría y por municipio, y abre el detalle de un producto | Prueba manual en staging | Fiabilidad |

#### Carrito (complemento de HU-18)

Backend existente: `GET` y `DELETE /api/v1/carrito`, y `POST`, `PUT` y `DELETE /api/v1/carrito/items` (Sprint 3). El backend calcula el subtotal, el IVA y el total.

| ID Tarea | Descripción técnica | Componente/Tecnología | Atributo ISO 25010 |
| :--- | :--- | :--- | :--- |
| **T-18.14** | Agregar al carrito (solo el comprador, `POST /carrito/items`), con aviso de éxito o de error: desde el **botón del carrito de cada tarjeta** del inicio (1 unidad, como en el diseño; hasta esta tarea se muestra con «Próximamente») y desde el detalle del producto, con selector de cantidad sin superar el stock | React, Axios | Adecuación funcional |
| **T-18.15** | Página «Mi carrito» (`/carrito`) según el diseño: tabla con producto (imagen, nombre y unidad), precio unitario, cantidad editable (`PUT /carrito/items/{idProducto}`), subtotal y opción para quitar el producto (`DELETE /carrito/items/{idProducto}`). Botón «Limpiar carrito» (`DELETE /carrito`) con confirmación. Si un producto no tiene stock suficiente (`stockSuficiente`), se marca en su fila. El número de productos del carrito se muestra sobre «Mi carrito» en el menú, como en el diseño. **Ajuste de backend (3 de diciembre):** cada producto del carrito trae también `tipoProducto`, para mostrar «Maíz dulce» como en las tarjetas; no cambia la base de datos | React, Axios, Spring (record `CarritoRespuesta`) | Usabilidad |
| **T-18.16** | «Resumen de orden»: número de ítems, subtotal, IVA y total, **tal como los devuelve el backend** (el frontend no los recalcula). El campo del cupón de descuento y su botón «Aplicar» se muestran deshabilitados con «Próximamente» (O-17). «Continuar pedido» queda deshabilitado si el carrito está vacío o algún producto no tiene stock suficiente; hasta que exista la página de T-19.19 se muestra con «Próximamente» | React | Fiabilidad |
| **T-18.17** | Pruebas en staging: agregar, cambiar la cantidad, quitar y limpiar; producto con stock insuficiente | Prueba manual en staging | Fiabilidad |

#### Datos y confirmación del pedido (complemento de HU-19)

Backend existente: `POST /api/v1/pedidos` (Sprint 3), que hoy recibe solo `direccionEntrega`. No hay pasarela de pagos: el método es contraentrega.

| ID Tarea | Descripción técnica | Componente/Tecnología | Atributo ISO 25010 |
| :--- | :--- | :--- | :--- |
| **T-19.19** | Página «Datos y confirmación de pedido» (`/carrito/confirmar`) según el diseño: datos de entrega, resumen de los productos del carrito con el total, método de pago fijo «Contra entrega» y los avisos del diseño, con el plazo de **3 días** (O-18). Datos de facturación según O-16: nombre, tipo y número de documento, correo y teléfono **se toman de la cuenta del comprador** (no se vuelven a pedir; nombre y correo se muestran desde la sesión); el comprador escribe la dirección (obligatoria), el código postal y los datos adicionales del lugar de envío, que se envían juntos en `direccionEntrega` con el formato `Dirección · CP: … · Indicaciones: …`, sin superar los 255 caracteres. No cambia la base de datos | React, React Hook Form, Zod | Adecuación funcional |
| **T-19.20** | «Confirmar pedido» envía `POST /api/v1/pedidos`, con el botón bloqueado mientras se envía para evitar el doble clic. Muestra los errores del backend (carrito vacío, stock insuficiente) y, si sale bien, confirma el pedido y deja el carrito vacío. «Volver al carrito» regresa sin confirmar. Si HU-07 ya está integrada, envía `metodoPago: "CONTRAENTREGA"` (T-07.4) | Axios, React Router | Fiabilidad |
| **T-19.21** | Pruebas en staging: confirmar un pedido con productos de uno y de dos agricultores; stock agotado entre el carrito y la confirmación | Prueba manual en staging | Fiabilidad |

### Fase 3: Pedidos del agricultor (complemento de HU-19)

Backend existente: `GET /api/v1/pedidos/recibidos` (T-19.14, Sprint 3). Cuando el comprador confirma un pedido, el backend crea un pedido por cada agricultor, que lo ve en esta pantalla. **La respuesta no trae los datos del comprador** que muestra el diseño, y no hay un endpoint para consultar un solo pedido; se agregan en T-19.22.

| ID Tarea | Descripción técnica | Componente/Tecnología | Atributo ISO 25010 |
| :--- | :--- | :--- | :--- |
| **T-19.22** | **Backend.** `PedidoRecibidoRespuesta` incluye los datos del comprador de la orden (nombre, tipo y número de documento, correo y teléfono), y se crea `GET /api/v1/pedidos/recibidos/{idPedido}` para el detalle, solo para el agricultor dueño del pedido (`403` para otro agricultor, `404` si no existe). No cambia la base de datos. Pruebas unitarias y de controlador | Spring Web, Spring Data JPA, JUnit 5, MockMvc | Adecuación funcional |
| **T-19.23** | Página «Pedidos» (`/pedidos`) según el diseño: tabla con id, número de pedido, fecha y estado, recientes primero y con paginación. Conecta la opción «Pedidos» del menú del agricultor (O-11 del Sprint 4). La barra de filtros se muestra deshabilitada con «Próximamente», porque el endpoint no filtra por estado | React, hooks propios (`useConsultaPaginada`) | Usabilidad |
| **T-19.24** | Detalle del pedido (`/pedidos/{idPedido}`): estado, productos con precio unitario, cantidad y subtotal, total, dirección de entrega y datos del comprador. Botón «Volver» a la lista | React, React Router | Adecuación funcional |
| **T-19.25** | Prueba completa en staging: el comprador confirma un pedido y el pedido aparece en «Pedidos» del agricultor con sus productos y los datos del comprador; otro agricultor no lo ve | Prueba manual en staging | Fiabilidad |

---

## 4. Concurrencia

Se mantiene la estrategia del Sprint 3: cada cambio de estado es un `UPDATE ... WHERE estado = 'PENDIENTE'` y gana el primero.

| Escenario | Riesgo | Mecanismo | Resultado esperado |
| :--- | :--- | :--- | :--- |
| **Pago y vencimiento del plazo al mismo tiempo** | Registrar el pago de un pedido que ya devolvió su stock | `UPDATE ... WHERE estado = 'PENDIENTE'` por pedido | Gana el primero; el otro recibe `409 ESTADO_PEDIDO_INVALIDO` y no toca el stock |
| **Doble clic en «Registrar pago»** | Dos pagos para el mismo pedido | Mismo `UPDATE` + `UNIQUE` de `pago."Id_pedido_agricultor"` | Un solo pago; la segunda solicitud recibe `409` |
| **Pago y rechazo al mismo tiempo** | Pedido pagado con el stock devuelto | Mismo `UPDATE` | Gana el primero |

---

## 5. Observaciones sobre la definición de sprints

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
| **O-14** | Los complementos de frontend de HU-02, HU-13, HU-18, HU-19 y HU-20 (sección 3) entraron el 2 de diciembre, después del planning, y no tienen estimación. | Estimarlos en la revisión del sprint. Si el sprint no alcanza, lo que quede pendiente de la fase 3 pasa al Sprint 6. |
| **O-15** | El diseño pide «Insertar imagen del producto», pero el backend recibe `imagen` como texto (obligatorio al publicar) y no hay un endpoint para subir archivos. | **Decidido (2 de diciembre): opción (b).** El archivo se sube a **Supabase Storage** y en `imagen` se guarda su URL pública (T-02.15 y T-02.16). Se descartó guardar las imágenes dentro del contenedor Docker del backend: en Render el disco del contenedor es temporal y se borra en cada despliegue o reinicio, así que las URL guardadas en la base de datos quedarían rotas. Para no afectar producción, el cambio es solo aditivo (endpoint nuevo, sin migración), las credenciales están solo en Render y el backend arranca aunque falten. Se prueba primero en staging con su propio bucket. |
| **O-16** | El diseño de «Datos y pago» pide nombre, tipo y número de identificación, correo, teléfono, código postal y datos adicionales del lugar de envío, pero `POST /pedidos` solo recibe `direccionEntrega`. | **Decidido (2 de diciembre): opción (a).** Nombre, documento, correo y teléfono se toman de la cuenta del comprador que inició sesión; la dirección, el código postal y los datos adicionales se envían juntos en `direccionEntrega`. No cambia la base de datos (T-19.19). El agricultor ve esos datos del comprador en su pantalla de pedidos (T-19.22). |
| **O-17** | El diseño muestra elementos sin backend: calificación de los productos («5.0»), cupón de descuento en el carrito, banner de ofertas con descuento y las opciones «Ofertas», «Estadísticas» y «Configuraciones» del menú. | **Decidido (2 de diciembre):** sí aparecen en el frontend, pero deshabilitados con «Próximamente» al pasar el mouse, igual que el filtro de fechas de cosecha. La calificación se muestra con estrellas grises, y las opciones del menú sin página no llevan a ningún lado (T-20.22, T-20.23 y T-18.16). Cada una necesita su propia HU en el backlog. |
| **O-18** | El diseño de «Datos y pago» decía que el pedido se cancela a los **3 días** sin pago, pero HU-07 (T-07.9) fijaba el plazo en **7 días** (168 horas), y hoy el job lo cancela a los 30 minutos. | **Decidido (2 de diciembre): 3 días** (72 horas). Los envíos en el Valle del Cauca no suelen tardar más de 2 días, y el tercer día queda como margen para retrasos. Se actualizaron los supuestos de HU-07, T-07.9 y V-07.11. Mientras T-07.9 no esté desplegada, el backend sigue cancelando a los 30 minutos (`plazo-pago-minutos`). |

---

## 6. Orden de ejecución sugerido

1. **Contrato de endpoints** (primer día): cuerpo de `POST /pedidos` con `metodoPago`, respuestas con el monto a cobrar y los dos `POST` del agricultor, para que las pantallas avancen en paralelo.
2. **Pendientes de HU-19: migraciones** (T-07.1 y T-07.2): se aplican primero en Supabase, antes de desplegar el backend del sprint en staging, porque el CD no migra la base de datos.
3. **Modelo y refactor por pedido** (T-07.3 a T-07.6), con el ajuste de las pruebas de HU-19 (T-07.14, pendiente de HU-19). Desbloquea el resto de HU-07.
4. **Registro del pago y del rechazo** (T-07.7, T-07.8, T-07.11 a T-07.13).
5. **Job de vencimiento** (T-07.9, pendiente de HU-19) **y bloqueo por entregas fallidas** (T-07.10).
6. **Pruebas nuevas** (T-07.15 a T-07.17).

> [!NOTE]
> **Release 1.4.0 (3 de diciembre de 2026).** El equipo decidió publicar en producción lo terminado hasta ahora en lugar de esperar al final del sprint: publicar y editar producto (fase 1), inicio del comprador y carrito (parte de la fase 2). «Datos y confirmación de pedido» (T-19.19 a T-19.21) y los pedidos del agricultor (fase 3) siguen pendientes para una siguiente release; mientras tanto, «Continuar pedido» del carrito se muestra con «Próximamente».

**Frontend pendiente (sección 3), en fases y con la aprobación del equipo antes de pasar a la siguiente:**

1. **Fase 1, agricultor:** publicar producto (T-02.11 a T-02.17) y luego editar producto y lotes (T-13.24 a T-13.29).
2. **Fase 2, comprador:** inicio (T-20.22 a T-20.24), carrito (T-18.14 a T-18.17) y datos y confirmación del pedido (T-19.19 a T-19.21).
3. **Fase 3, agricultor:** pedidos recibidos (T-19.22 a T-19.25).

Cada funcionalidad va en su propia rama, se prueba en staging y después pasa a producción.

**Demo del sprint:**
1. El comprador realiza un pedido con pago contraentrega y ve el monto a pagar a cada agricultor.
2. El agricultor ve en «Mis pedidos» el monto a cobrar y registra el pago recibido: el pedido pasa a `PAGADO`.
3. En otro pedido, el agricultor registra una entrega no pagada: el pedido se cancela y el stock vuelve al catálogo.
4. Un comprador con 2 entregas fallidas intenta comprar y recibe el bloqueo de contraentrega.
5. El agricultor publica un producto, lo edita y reabastece un lote agotado.
6. El comprador encuentra el producto en el inicio filtrando por categoría y municipio, lo agrega al carrito y confirma el pedido con pago contraentrega.
7. El agricultor ve el pedido en «Pedidos», con sus productos y los datos del comprador.
