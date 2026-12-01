# Diseño y pruebas BDD de AgroValle Connect
 
## Propósito y enfoque
 
Las pruebas BDD describen el comportamiento esperado desde el punto de vista de una persona. Los archivos están vinculados a las historias HU-01 (registro de agricultores), HU-11 (registro de compradores), HU-02 (publicación de productos), HU-13 (control de inventario), HU-18 (gestión del carrito de compras) y HU-20 (catálogo de productos).
 
La documentación diferencia los escenarios Gherkin de las pruebas Java de integración que verifican comportamientos relacionados. Así se puede saber qué está expresado como BDD sin sumar pruebas de otra forma como si fueran escenarios `.feature`.
 
## Escenarios BDD implementados
 
| Historia | Escenario | Resultado esperado |
|---|---|---|
| HU-01: registro de agricultores | Registrar un agricultor con datos válidos | Respuesta HTTP 201 y agricultor registrado. |
| HU-01: registro de agricultores | Registrar otro agricultor con documento duplicado | Respuesta HTTP 409 y código de error `DOCUMENTO_DUPLICADO`. |
| HU-01: registro de agricultores | Registrar un agricultor con documento inválido | Respuesta HTTP 400 y código `VALIDACION_FALLIDA`. |
| HU-11: registro de compradores | Registrar un comprador con datos válidos | Respuesta HTTP 201 y comprador registrado con rol `COMPRADOR`. |
| HU-11: registro de compradores | Registrar otro comprador con documento duplicado | Respuesta HTTP 409 y código de error `DOCUMENTO_DUPLICADO`. |
| HU-11: registro de compradores | Registrar un comprador con documento inválido | Respuesta HTTP 400 y código `VALIDACION_FALLIDA`. |
| HU-02: publicación de productos | Publicar un producto con datos válidos | Respuesta HTTP 201 con `idProducto`; producto, lote inicial y trazabilidad `DISPONIBLE` guardados. |
| HU-02: publicación de productos | Cada producto publicado recibe un identificador único | Dos publicaciones devuelven `idProducto` distintos. |
| HU-02: publicación de productos | Rechazar un producto con precio inválido (0 o negativo) | Respuesta HTTP 400, código `VALIDACION_FALLIDA` y nada guardado. |
| HU-02: publicación de productos | Rechazar un producto con cantidad producida igual a cero | Respuesta HTTP 400, código `VALIDACION_FALLIDA` y nada guardado. |
| HU-02: publicación de productos | Rechazar un producto cuya cantidad disponible supera la producida | Respuesta HTTP 400, código `CANTIDAD_LOTE_INVALIDA` y nada guardado. |
| HU-02: publicación de productos | Rechazar un producto en una categoría que no existe | Respuesta HTTP 404, código `CATEGORIA_NO_ENCONTRADA` y nada guardado. |
| HU-02: publicación de productos | Rechazar la publicación hecha por un comprador | Respuesta HTTP 403, código `ROL_AGRICULTOR_INVALIDO` y nada guardado. |
| HU-02: publicación de productos | Rechazar la publicación sin sesión iniciada | Respuesta HTTP 401 y nada guardado. |
| HU-02: publicación de productos | Rechazar la publicación con un token JWT inválido | Respuesta HTTP 401 y nada guardado. |
| HU-02: publicación de productos | Rechazar un producto con fecha de cosecha posterior a hoy | Respuesta HTTP 400, código `FECHA_COSECHA_INVALIDA` y nada guardado. |
| HU-02: publicación de productos | Rechazar la publicación a nombre de otro agricultor | Respuesta HTTP 403, código `AGRICULTOR_NO_AUTORIZADO` y nada guardado. |
| HU-02: publicación de productos | Rechazar la publicación de un comprador a nombre de un agricultor | Respuesta HTTP 403, código `AGRICULTOR_NO_AUTORIZADO` y nada guardado. |
| HU-13: control de inventario | Reducir la cantidad disponible de un lote | Respuesta HTTP 200, lote en estado `DISPONIBLE` con la nueva cantidad, producción sin cambios y un registro de trazabilidad nuevo. |
| HU-13: control de inventario | Aceptar cantidades disponibles en los límites permitidos (1 y la cantidad producida) | Respuesta HTTP 200 y lote `DISPONIBLE` con la cantidad indicada. |
| HU-13: control de inventario | Agotar un lote al dejar la cantidad disponible en cero | Respuesta HTTP 200, `estadoLote` `AGOTADO` y trazabilidad `AGOTADO`. |
| HU-13: control de inventario | Reabastecer un lote agotado con nueva producción y fecha de cosecha | Respuesta HTTP 200, lote de nuevo `DISPONIBLE` con producción y disponible actualizados y trazabilidad `DISPONIBLE`. |
| HU-13: control de inventario | Reabastecer un lote agotado indicando solo la cantidad disponible | Respuesta HTTP 200, lote `DISPONIBLE` y producción sin cambios. |
| HU-13: control de inventario | Rechazar una cantidad disponible mayor que la producida | Respuesta HTTP 400, código `CANTIDAD_LOTE_INVALIDA` e inventario sin cambios. |
| HU-13: control de inventario | Rechazar una cantidad disponible negativa | Respuesta HTTP 400, código `VALIDACION_FALLIDA` e inventario sin cambios. |
| HU-13: control de inventario | Rechazar el cambio de cantidad producida o de fecha de cosecha en un lote disponible (2 escenarios) | Respuesta HTTP 409, código `CAMPO_NO_EDITABLE` e inventario sin cambios. |
| HU-13: control de inventario | Rechazar una actualización sin ningún campo | Respuesta HTTP 400, código `SOLICITUD_SIN_CAMBIOS` e inventario sin cambios. |
| HU-13: control de inventario | Rechazar reabastecer un lote agotado con cantidad cero, sin cantidad disponible o con disponible mayor que la nueva producción (3 escenarios) | Respuesta HTTP 400, código `CANTIDAD_LOTE_INVALIDA` e inventario sin cambios. |
| HU-13: control de inventario | Rechazar reabastecer un lote agotado con fecha de cosecha posterior a hoy | Respuesta HTTP 400, código `FECHA_COSECHA_INVALIDA` e inventario sin cambios. |
| HU-13: control de inventario | Rechazar la actualización hecha por otro agricultor o por un comprador (2 escenarios) | Respuesta HTTP 403, código `AGRICULTOR_NO_AUTORIZADO` e inventario sin cambios. |
| HU-13: control de inventario | Rechazar la actualización sin sesión iniciada o con un token JWT inválido (2 escenarios) | Respuesta HTTP 401 e inventario sin cambios. |
| HU-13: control de inventario | Rechazar la actualización de un producto que no existe | Respuesta HTTP 404 y código `PRODUCTO_NO_ENCONTRADO`. |
| HU-13: control de inventario | Rechazar la actualización de un lote que no existe o que pertenece a otro producto (2 escenarios) | Respuesta HTTP 404, código `LOTE_NO_ENCONTRADO` e inventario sin cambios. |
| HU-18: carrito de compras | Aumentar o reducir la cantidad de un producto del carrito (2 escenarios) | Respuesta HTTP 200, línea con la nueva cantidad y subtotal, subtotal del carrito recalculado y cantidad persistida al consultar de nuevo. |
| HU-18: carrito de compras | Modificar la cantidad hasta el máximo del stock disponible | Respuesta HTTP 200, línea y subtotal del carrito actualizados. |
| HU-18: carrito de compras | Rechazar una cantidad mayor que el stock disponible | Respuesta HTTP 409, código `STOCK_INSUFICIENTE` y carrito sin cambios. |
| HU-18: carrito de compras | Rechazar una cantidad cero o negativa (esquema con 2 ejemplos) | Respuesta HTTP 400, código `VALIDACION_FALLIDA` y carrito sin cambios. |
| HU-18: carrito de compras | Rechazar la modificación o la eliminación de un producto que no está en el carrito (2 escenarios) | Respuesta HTTP 404, código `ITEM_CARRITO_NO_ENCONTRADO` y carrito sin cambios. |
| HU-18: carrito de compras | Rechazar la modificación sin sesión iniciada o la eliminación con un token JWT inválido (2 escenarios) | Respuesta HTTP 401 y carrito sin cambios. |
| HU-18: carrito de compras | Rechazar la modificación hecha por un agricultor | Respuesta HTTP 403, código `ROL_COMPRADOR_INVALIDO` y carrito sin cambios. |
| HU-18: carrito de compras | Eliminar un producto del carrito | Respuesta HTTP 200, el producto ya no está en el carrito, subtotal y total recalculados y el producto sigue publicado en el catálogo. |
| HU-18: carrito de compras | Eliminar uno por uno todos los productos deja el carrito en cero | Respuesta HTTP 200, carrito con 0 productos y subtotal, IVA y total en 0. |
| HU-18: carrito de compras | Eliminar dos veces el mismo producto | Segunda eliminación con HTTP 404 y código `ITEM_CARRITO_NO_ENCONTRADO`; el resto del carrito no cambia. |
| HU-18: carrito de compras | Vaciar el carrito | Respuesta HTTP 200, carrito con 0 productos y subtotal y total en 0. |
| HU-18: carrito de compras | El subtotal se recalcula al modificar la cantidad (esquema con 4 ejemplos) | Respuesta HTTP 200, subtotal de la línea y del carrito correctos, IVA en 0 y total igual al subtotal. |
| HU-18: carrito de compras | El subtotal se recalcula al eliminar un producto | Respuesta HTTP 200, subtotal y total sin el producto eliminado. |
| HU-18: carrito de compras | El IVA del 5 % se recalcula solo para los productos de la categoría 7 | Respuesta HTTP 200, IVA solo en la línea de categoría 7, y subtotal, IVA y total del carrito correctos. |
| HU-18: carrito de compras | Eliminar el producto con IVA quita el IVA del total | Respuesta HTTP 200, IVA del carrito en 0 y total igual al subtotal. |
| HU-13: control de inventario | El comprador ve la nueva cantidad disponible después de la actualización | El catálogo (`GET /api/v1/catalogo`) consultado por un comprador muestra la cantidad nueva. |
| HU-13: control de inventario | El comprador deja de ver el producto cuando el lote se agota | El catálogo ya no muestra el producto. |
| HU-20: catálogo de productos | El comprador ve el listado de productos con stock y sus datos | Respuesta HTTP 200 con `Cache-Control: no-store`; cada producto trae nombre, categoría, precio, unidad, municipio, cantidad disponible y nombre del agricultor; sin datos sensibles; `puedeComprar` en `true`. |
| HU-20: catálogo de productos | El agricultor ve el catálogo de todos los agricultores pero no puede comprar | Respuesta HTTP 200 con los productos de otros agricultores y `puedeComprar` en `false`. |
| HU-20: catálogo de productos | El agricultor que intenta agregar un producto al carrito es rechazado | Respuesta HTTP 403 y código `ROL_COMPRADOR_INVALIDO`. |
| HU-20: catálogo de productos | El comprador ve la cantidad que el agricultor acaba de actualizar | El catálogo muestra la cantidad nueva del lote. |
| HU-20: catálogo de productos | Un producto agotado desaparece y uno reabastecido reaparece (2 escenarios) | El producto deja de aparecer con el lote en 0 y vuelve con la cantidad repuesta. |
| HU-20: catálogo de productos | Filtrar por categoría, municipio y texto (esquema con 5 ejemplos) | Respuesta HTTP 200 solo con los productos que coinciden; mayúsculas y espacios en los extremos no importan. |
| HU-20: catálogo de productos | Los comodines de búsqueda se toman como texto | `texto=%` no devuelve todo el catálogo. |
| HU-20: catálogo de productos | Si ningún producto coincide el catálogo llega vacío | Respuesta HTTP 200 con lista vacía. |
| HU-20: catálogo de productos | Ordenar por precio y paginar (2 escenarios) | Orden pedido y datos de paginación (`totalElementos`, `totalPaginas`) correctos. |
| HU-20: catálogo de productos | Rechazar parámetros inválidos (esquema con 5 ejemplos) | Respuesta HTTP 400 y código `VALIDACION_FALLIDA`. |
| HU-20: catálogo de productos | Rechazar el filtro por una categoría que no existe | Respuesta HTTP 404 y código `CATEGORIA_NO_ENCONTRADA`. |
| HU-20: catálogo de productos | Rechazar la consulta sin sesión o con un token JWT inválido (2 escenarios) | Respuesta HTTP 401. |
 
Los tres casos de HU-01 y HU-11 cubren el registro exitoso, el rechazo de un documento duplicado y el rechazo de un documento inválido.
 
El feature de HU-18 usa un bloque `Antecedentes` común a todos sus escenarios: existe la categoría «Hortalizas», un agricultor que publica productos y un comprador con sesión iniciada, con «Tomate chonto» (2 × 2000) y «Cebolla larga» (3 × 500) en el carrito. El estado inicial es subtotal 5500, IVA 0 y total 5500.
 
> [!NOTE]
> **El escenario pendiente de HU-13 ya se ejecuta (HU-20, T-20.7).** «El comprador ve la nueva cantidad disponible después de la actualización» estaba marcado `@pendiente` porque no existía una consulta de productos. Con `GET /api/v1/catalogo` se implementó su paso en `ControlInventarioSteps.java`, se retiró el tag y se agregó el caso del lote agotado. `RunCucumberTest` conserva el filtro `not @pendiente` para futuros escenarios que dependan de algo aún no construido.
 
> [!NOTE]
> **HU-19 (realizar pedido) y la confirmación de pago o liberación de reserva aún no tienen escenarios `.feature`.** Se cubren con pruebas unitarias (`PedidoServiceTest` y `PedidoEstadoServiceTest`). Las tablas de pedido ya se limpian en `Hooks`, de modo que agregar su feature BDD no exigirá cambiar el aislamiento entre escenarios.
 
Archivos: [controlInventarioBDD.feature](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/resources/features/controlInventarioBDD.feature), [publicacionProductosBDD.feature](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/resources/features/publicacionProductosBDD.feature), [registroAgricultoresBDD.feature](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/resources/features/registroAgricultoresBDD.feature), [registroCompradoresBDD.feature](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/resources/features/registroCompradoresBDD.feature) y el feature de gestión del carrito de compras (HU-18) en la misma carpeta `backend/src/test/resources/features`.
 
## Cómo se implementan
 
- [RegistroUsuarioSteps.java](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/java/com/agrovalle/bdd/RegistroUsuarioSteps.java) enlaza los pasos en español con acciones y comprobaciones Java. Envía solicitudes `POST` a `/api/v1/auth/register` por medio de `MockMvc` y consulta `UsuarioRepository` para verificar persistencia o duplicados.
- [CucumberSpringConfiguration.java](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/java/com/agrovalle/bdd/CucumberSpringConfiguration.java) integra los escenarios con Spring Boot y configura `MockMvc`.
- [PublicacionProductoSteps.java](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/java/com/agrovalle/bdd/PublicacionProductoSteps.java) implementa los pasos de HU-02. Registra un usuario, inicia sesión en `/api/v1/auth/login` para obtener el JWT y publica en `POST /api/v1/productos` con `Authorization: Bearer`. Verifica en `ProductoRepository`, `LoteProduccionRepository` y `EstadoTrazabilidadRepository` lo que quedó guardado.
- [ControlInventarioSteps.java](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/java/com/agrovalle/bdd/ControlInventarioSteps.java) implementa los pasos de HU-13. Registra y autentica usuarios, publica el producto con `POST /api/v1/productos` y actualiza el lote con `PATCH /api/v1/productos/{idProducto}/lotes/{idLote}` usando `Authorization: Bearer`. Verifica en `LoteProduccionRepository` las cantidades guardadas y, con una consulta JPQL, el último estado y el número de registros de trazabilidad del lote. Es independiente de `PublicacionProductoSteps` (token y respuesta propios) y usa redacciones de pasos distintas para evitar definiciones duplicadas en Cucumber.
- [CarritoSteps.java](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/java/com/agrovalle/bdd/CarritoSteps.java) implementa los pasos de HU-18. Registra y autentica a un agricultor y a un comprador, publica los productos con `POST /api/v1/productos`, arma el carrito con `POST /api/v1/carrito/items` y ejecuta las operaciones `PUT /api/v1/carrito/items/{idProducto}`, `DELETE /api/v1/carrito/items/{idProducto}`, `DELETE /api/v1/carrito` y `GET /api/v1/carrito`. Detalles de diseño:
  - Cada petición del paso `Cuando` se envía con el token que indique el escenario: el del comprador por defecto, ninguno, uno inválido o el del agricultor.
  - La comprobación «el carrito del comprador queda sin cambios» consulta siempre el carrito con la sesión del comprador y lo compara con el estado inicial registrado en el `Antecedentes`.
  - Los importes se expresan como enteros porque el analizador de números de Cucumber depende del idioma del feature. Los redondeos con decimales no están cubiertos por estos escenarios.
  - Como las demás clases de pasos, usa textos propios para no duplicar definiciones (Cucumber falla si dos pasos tienen el mismo texto).
- [CatalogoSteps.java](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/java/com/agrovalle/bdd/CatalogoSteps.java) implementa los pasos de HU-20. Registra y autentica a dos agricultores de municipios distintos y a un comprador, publica productos, cambia el stock con el `PATCH` de HU-13 y consulta `GET /api/v1/catalogo`. Los parámetros de consulta se escriben en el feature como `clave=valor&clave=valor` y se envían con `param(...)`, sin codificar, para poder probar valores como `%`. La comprobación de datos sensibles revisa los nombres de los campos y que el correo y el documento de los agricultores no aparezcan en ninguna parte del JSON. Reutiliza de `CarritoSteps` el paso que crea categorías con identificador fijo.
- [BddSecurityConfig.java](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/java/com/agrovalle/bdd/BddSecurityConfig.java) replica la cadena de `SecurityConfig` (que no se carga con el perfil `test`) para que el JWT se exija de verdad en las pruebas BDD. Si cambia `SecurityConfig`, debe actualizarse también.
- [CategoriaProductoFabrica.java](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/java/com/agrovalle/entity/CategoriaProductoFabrica.java) crea categorías de prueba, ya que `CategoriaProducto` tiene constructor `protected`.
- [Hooks.java](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/java/com/agrovalle/bdd/Hooks.java) vacía las tablas antes de cada escenario para aislar sus datos. Borra en orden inverso a las llaves foráneas (primero las tablas hijas y al final `usuario`):
  1. `carrito` (con `detalle_carrito`, que se elimina por cascada).
  2. Pedidos: `detalle_lote`, `envio`, `pedido_agricultor`, `detalle_compra` y `orden_compra`.
  3. Catálogo: `estado_trazabilidad`, `lote_produccion`, `producto` y `categoria_producto`.
  4. `usuario`.
- [RunCucumberTest.java](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/java/com/agrovalle/bdd/RunCucumberTest.java) define una suite JUnit Platform que incluye el motor `cucumber`, busca las definiciones en `com.agrovalle.bdd`, excluye los escenarios con el tag `@pendiente` y configura los reportes `pretty`, `summary` y `backend/target/cucumber-reports/cucumber.html`.
- [application.yml de pruebas](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/resources/application.yml) configura H2 en memoria en modo de compatibilidad PostgreSQL. Las credenciales se leen de `DB_USERNAME` y `DB_PASSWORD`.
En [pom.xml](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/pom.xml) se declaran Java 17, Cucumber 7.20.1 (`cucumber-java`, `cucumber-junit-platform-engine` y `cucumber-spring`), JUnit Platform Suite y Maven Surefire 3.5.4.
 
## Aislamiento entre escenarios (`Hooks`)
 
El contexto de Spring y la base H2 se comparten entre todos los escenarios, por eso `Hooks` limpia la base antes de cada uno. Para mantenerlo funcionando:
 
- **Regla:** cada vez que un feature nuevo cree filas en una tabla nueva, esa tabla debe agregarse a `Hooks` antes de las tablas de las que depende. Si se olvida, el borrado de una tabla padre falla con una violación de integridad referencial (por ejemplo, `detalle_carrito` apuntando a `producto`) y el error aparece en **todos** los escenarios siguientes, aunque no tengan relación con la tabla olvidada.
- **Por qué `deleteAll()` y no `deleteAllInBatch()`:** `Carrito` tiene `cascade = ALL` y `orphanRemoval` sobre sus ítems. Con `deleteAll()` Hibernate carga cada carrito y borra también sus `detalle_carrito`; con `deleteAllInBatch()` ese cascade no se ejecutaría.
- **Cómo diagnosticarlo:** si `mvn test` falla en `Hooks.limpiarBaseDeDatos` con `Referential integrity constraint violation`, el nombre de la restricción indica qué tabla hija falta limpiar.
## Ejecución
 
El workflow de GitHub Actions prepara Temurin Java 17 y define las variables de H2. Desde la carpeta `backend/`, su ejecución de pruebas es:
 
```bash
mvn --batch-mode --no-transfer-progress verify
```
 
Para ejecutar de forma local la suite Cucumber desde Maven, se puede usar el runner definido en el proyecto:
 
```bash
mvn -Dtest=RunCucumberTest test
```
 
CI también ejecuta `mvn --batch-mode --no-transfer-progress checkstyle:check`. Los reportes de Surefire se guardan en `backend/target/surefire-reports/`; la suite configura el reporte HTML de Cucumber en `backend/target/cucumber-reports/cucumber.html`. El workflow publica los resultados de Surefire y JaCoCo como el artefacto `ci-reports`.
 
## Referencias del repositorio
 
Esta revisión corresponde a la rama [`develop`](https://github.com/EthanAlejandroM/agrovalle/tree/develop), especialmente a `backend/src/test/resources/features`, `backend/src/test/java/com/agrovalle/bdd`, `backend/pom.xml` y `.github/workflows/ci.yml`.
 