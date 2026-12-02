# Planning Sprint 4

**Fecha de creación:** 29 de noviembre de 2026
**Última modificación:** 1 de diciembre de 2026
**Release:** 1.3.0

> [!IMPORTANT]
> **Reorganización del sprint (1 de diciembre de 2026).** El equipo acordó que el Sprint 4 **solo** completa la funcionalidad que quedó pendiente de los sprints 2 y 3, para que el sprint no quede lleno por encima de la velocidad. Lo que se termine sale como **release 1.3.0**. Las historias nuevas que se habían planeado para este sprint pasan al Sprint 5:
>
> * **HU-07 (Pagos)** pasa al Sprint 5, con todas sus tareas, validaciones y observaciones (O-1 a O-7). Ver `docs/sprints/5/sprint5-planning.md`.
> * **HU-16 (Cancelar pedido cliente)** vuelve al backlog.
> * Las tareas de HU-07 que corrigen HU-19 (T-07.1, T-07.2, T-07.9 y T-07.14) también pasan al Sprint 5, marcadas como «Pendiente de HU-19», porque el pago depende de ellas y dos son migraciones de la base de datos.

> [!NOTE]
> **Modificación del alcance (30 de noviembre de 2026).** Se quitó **HU-16 (Cancelar pedido cliente)** y en su lugar entraron **HU-04 (Filtro de categoría de producto)** y **HU-15 (Filtro por municipio)**. El filtro por categoría (y también el de municipio) tiene que ver directamente con **HU-20 (Visualizar catálogo de productos)** del Sprint 3: el endpoint `GET /api/v1/catalogo` ya recibe esos filtros y faltaba llevarlos a la interfaz. En los daily scrums el equipo llegó a la decisión de aprovechar ese trabajo en este sprint. HU-16 vuelve al backlog para un sprint posterior (ver O-7 en el planning del Sprint 5).

> [!NOTE]
> **Trabajo agregado durante el sprint (1 de diciembre de 2026).** El diseño de Canva incluye la vista de detalle de un producto, que se abre al hacer clic en una tarjeta del inicio. No existía un endpoint para consultar un solo producto, así que el equipo acordó por mensajes crear `GET /api/v1/catalogo/{idProducto}` como **complemento de HU-20** y construir la pantalla en este sprint (sección «Detalle de producto», T-20.12 a T-20.21). No requiere cambios en la base de datos. Ver también la bitácora de daily scrum.
>
> El mismo día se agregó la página **«Inventario»** del diseño, donde el agricultor ve solo los productos que publicó. Tampoco existía un endpoint para eso, así que se acordó crear `GET /api/v1/productos/mios` como **complemento de HU-13** (sección «Inventario del agricultor», T-13.11 a T-13.23). Tampoco requiere cambios en la base de datos.
>
> También el 1 de diciembre, para la entrega del tercer corte, se agregó el **entorno de producción** y la gestión del esquema con **Flyway** (sección «Entorno de producción y Flyway», T-INF.1 a T-INF.7). La rúbrica exige Flyway y un entorno de producción que responda `200`. No cambia ninguna tabla: el esquema actual pasa a ser la migración V1.

## 1. Objetivo y alcance del Sprint 4

El objetivo del Sprint 4 es **completar la funcionalidad pendiente del catálogo y del inventario**, que quedó sin interfaz o sin endpoint en los sprints 2 y 3:

* **Catálogo (HU-20, Sprint 3):** el backend ya filtraba por categoría y municipio, pero faltaba la interfaz (HU-04 y HU-15) y el detalle de cada producto.
* **Inventario (HU-13, Sprint 2):** el agricultor podía actualizar sus lotes, pero no tenía dónde ver sus productos.

No es un sprint de correcciones: son historias incompletas que vuelven a planearse para terminarlas. Los errores encontrados al revisar las pantallas se resolvieron dentro de las tareas de cada historia y quedan en la bitácora de daily scrum.

| Trabajo pendiente | Nombre | Sprint de origen | MoSCoW | Puntos |
| :--- | :--- | :--- | :--- | :--- |
| HU-04 | Filtro de categoría de producto | Backlog; su backend se hizo en HU-20 (Sprint 3) | Should | 3 |
| HU-15 | Filtro por municipio | Backlog; su backend se hizo en HU-20 (Sprint 3) | Should | 3 |
| Complemento de HU-20 | Detalle de producto | Sprint 3 | Must | Sin estimar (O-10) |
| Complemento de HU-13 | Inventario del agricultor | Sprint 2 | Must | Sin estimar (O-12) |
| | **Total estimado** | | | **6 + complementos** |

La velocidad del Sprint 3 fue de 15 puntos. Las historias nuevas (HU-07, 8 puntos) quedan para el Sprint 5.

### Supuestos confirmados por el equipo

* **HU-04 y HU-15** son solo frontend: los filtros `idCategoria` y `municipio` del catálogo ya están implementados y probados en HU-20 (T-20.4, V-20.10). Ver «Tareas de backend» en cada HU.
* **Municipios del Valle:** el filtro por municipio compara el nombre exacto (sin distinguir mayúsculas), así que el registro debe guardar el municipio escrito siempre igual. Por eso el registro pasa de texto libre a una lista cerrada (T-15.2).
* **Fechas de cosecha:** el diseño muestra ese filtro, pero el catálogo no filtra ni devuelve la fecha de cosecha. En este sprint se muestra deshabilitado con el aviso «Próximamente» (T-15.5); el filtro real queda para un sprint de backend (O-8).
* **Detalle de producto:** muestra los mismos datos de la tarjeta del catálogo y sigue su misma regla: un producto sin stock no se muestra (`404`). La base de datos no guarda foto de perfil del agricultor, así que se usa la imagen por defecto (O-10).
* **Sin cambios en la base de datos:** todo el trabajo del sprint usa las tablas actuales. La release 1.3.0 no necesita migraciones en Supabase.

---

## 2. Trabajo pendiente a realizar

### HU-04: Filtro de categoría de producto (Should · 3)

| Historia de Usuario | Detalles |
| :--- | :--- |
| **Descripción** | Como comprador, quiero filtrar los productos por categoría para encontrar rápidamente los productos agrícolas que necesito. |
| **Priorización** | Should |
| **Estimación** | 3 |
| **Escenario BDD** | **Given:** Existen productos publicados de diferentes categorías en la plataforma.<br>**When:** El usuario selecciona una categoría específica, por ejemplo, categoría verdura.<br>**Then:** El sistema muestra únicamente los productos que pertenecen a la categoría seleccionada. |

La página de inicio deja de mostrar datos de ejemplo y pasa a consultar el catálogo real (`GET /api/v1/catalogo`, HU-20). Las tarjetas de categoría del diseño funcionan como filtro: un clic activa la categoría y otro clic la desactiva.

Categorías de la tabla `categoria_producto` que usa la interfaz:

| `Id_categoria` | Nombre en la base de datos | Texto de la tarjeta |
| :--- | :--- | :--- |
| 1 | Frutas Frescas | Frutas |
| 2 | Verduras y Hortalizas | Verduras |
| 3 | Legumbres y Granos | Legumbres y cereales |
| 4 | Hierbas y Especias | Especias y hierbas |
| 5 | Frutos secos y semillas | Frutos secos y semillas |
| 6 | Café, Cacao y Té | Café y Cacao |
| 7 | Alimentos Procesados y Conservas | Procesados y conservas |

#### Tareas de backend (HU-04)

**No hay tareas de backend nuevas.** El filtro se implementó y se probó en HU-20 (Sprint 3):

* `GET /api/v1/catalogo?idCategoria=...` (T-20.4) responde `404 CATEGORIA_NO_ENCONTRADA` si la categoría no existe (V-20.10).
* Pruebas existentes: `CatalogoServiceTest.filtraPorCategoriaExistente` y `rechazaCategoriaInexistente`, `CatalogoConsultaRepositoryTest.porCategoria`, `CatalogoControllerTest.categoriaInexistente` y el escenario BDD «Filtrar el catálogo» de `catalogoBDD.feature` (ejemplo `idCategoria=2`).

#### Tareas (HU-04)

| ID Tarea | Descripción técnica | Componente/Tecnología | Atributo ISO 25010 |
| :--- | :--- | :--- | :--- |
| **T-04.1** | Crear la instancia `apiV1` de axios para los endpoints protegidos, con un interceptor que agrega `Authorization: Bearer <token>` de la sesión | Axios, `services/api.ts` | Seguridad |
| **T-04.2** | Crear `types/catalogo.ts` con el contrato de HU-20 (`ProductoCatalogo`, `PaginaRespuesta`, `UnidadMedida`, `OrdenCatalogo`) y `services/catalogoService.ts`, que no envía los filtros vacíos | TypeScript, Axios | Mantenibilidad |
| **T-04.3** | Hook `useCatalogo`: consulta el catálogo cada vez que cambian los filtros y cancela la petición anterior (`AbortController`) para que una respuesta vieja no reemplace a una nueva; expone `datos`, `cargando`, `error` y `recargar` | React hooks | Fiabilidad |
| **T-04.4** | Constante `constants/categorias.ts` con los `Id_categoria` reales de `categoria_producto` (1 a 7), el texto y la imagen de cada tarjeta | TypeScript | Adecuación funcional |
| **T-04.5** | `CategoryCards`: clic para activar o desactivar el filtro (`aria-pressed`), resaltar la categoría activa y volver a la página 1 | React | Usabilidad |
| **T-04.6** | `ProductCard` con los datos reales: imagen (con imagen de reemplazo si falla), nombre, precio en pesos colombianos con la unidad (`$2.500 c/kg`), cantidad disponible, municipio y nombre del agricultor. Sin botón de compra cuando `puedeComprar` es `false` (agricultor) | React, `Intl.NumberFormat` | Usabilidad |
| **T-04.7** | `ProductGrid` con los estados de carga (esqueleto), catálogo vacío (con «Limpiar filtros»), error con «Reintentar» y mensaje para `404 CATEGORIA_NO_ENCONTRADA` | React | Usabilidad |
| **T-04.8** | Paginación del servidor (12 productos por página), visible solo cuando hay más de una página; si la página actual deja de existir se pasa a la última | React | Adecuación funcional |
| **T-04.9** | Búsqueda por nombre en la barra superior (con espera de 300 ms antes de consultar, `useValorDiferido`) y selector de orden (nombre A-Z / Z-A, menor / mayor precio), con los parámetros `texto` y `orden` de HU-20 | React hooks | Usabilidad |
| **T-04.10** | Manejo de sesión vencida: si el catálogo responde `401`, borrar el token y volver al inicio de sesión | React Router | Seguridad |
| **T-04.11** | Quitar los datos de ejemplo de la página de inicio (`types/producto.ts`, `useProductosPublicados`, `utils/productFilters`) | TypeScript | Mantenibilidad |
| **T-04.12** | Verificación: `npm run build` y `npm run lint` sin errores, y prueba contra el backend con datos de Supabase (cada categoría del 1 al 7, categoría inexistente, `puedeComprar` del agricultor, paginación) | Vite, ESLint | Mantenibilidad |

#### Validaciones (HU-04)

| ID | Validación | Regla | Resultado esperado |
| :--- | :--- | :--- | :--- |
| **V-04.1** | Solo la categoría seleccionada | Con una categoría activa, todas las tarjetas tienen ese `idCategoria` | Se muestran solo esos productos |
| **V-04.2** | Activar y desactivar | Un segundo clic en la misma categoría quita el filtro | Vuelve el catálogo completo |
| **V-04.3** | Categoría sin productos | La consulta responde una lista vacía | Mensaje de catálogo vacío, no error |
| **V-04.4** | Categoría inexistente | El backend responde `404 CATEGORIA_NO_ENCONTRADA` | Mensaje de error sin romper la página |
| **V-04.5** | Filtros combinados | La categoría se combina con la búsqueda, el municipio y el orden | Se envían todos en la misma consulta |
| **V-04.6** | Respuesta vieja | Si el filtro cambia antes de que llegue la respuesta, la petición anterior se cancela | Siempre se muestra la consulta más reciente |
| **V-04.7** | Sesión | Sin token o con token vencido | `401`: vuelve al inicio de sesión |
| **V-04.8** | Agricultor no compra | `puedeComprar = false` | La tarjeta no muestra botón de compra |

---

### HU-15: Filtro por municipio (Should · 3)

| Historia de Usuario | Detalles |
| :--- | :--- |
| **Descripción** | Como comprador, quiero filtrar los productos por municipio para encontrar los productos agrícolas según el municipio que yo considere buscar. |
| **Priorización** | Should |
| **Estimación** | 3 |
| **Escenario BDD** | **Given:** Existen productos publicados en diferentes municipios en la plataforma.<br>**When:** El usuario selecciona un municipio específico, por ejemplo, Dagua.<br>**Then:** El sistema muestra únicamente los productos que pertenecen al municipio seleccionado. |

El municipio de un producto es el del agricultor (`usuario.ubicacion_valle`). El backend lo compara por **nombre exacto**, sin distinguir mayúsculas: «Jamundi» (sin tilde) no coincide con «Jamundí». Como el registro hoy recibe la ubicación como texto libre, el municipio pasa a escogerse de una lista cerrada de los 42 municipios del Valle del Cauca, tanto en el registro como en el filtro. Los registros actuales son de prueba y se eliminarán, así que no hace falta corregirlos.

#### Tareas de backend (HU-15)

**No hay tareas de backend nuevas.** El filtro se implementó y se probó en HU-20 (Sprint 3):

* `GET /api/v1/catalogo?municipio=...` (T-20.4): coincidencia exacta sin distinguir mayúsculas, máximo 100 caracteres.
* Pruebas existentes: `CatalogoConsultaRepositoryTest.porMunicipio`, `CatalogoControllerTest.rechazaMunicipioLargo` y el escenario BDD «Filtrar el catálogo» de `catalogoBDD.feature` (ejemplo `municipio=dagua`).

#### Tareas (HU-15)

| ID Tarea | Descripción técnica | Componente/Tecnología | Atributo ISO 25010 |
| :--- | :--- | :--- | :--- |
| **T-15.1** | Constante `constants/municipios.ts` con los 42 municipios del Valle del Cauca (con tildes y mayúsculas), compartida por el registro y el inicio | TypeScript | Mantenibilidad |
| **T-15.2** | Registro: el campo «Ubicación» pasa de texto libre a un selector con la lista de municipios, y el esquema valida con `z.enum(MUNICIPIOS_VALLE)` («Selecciona tu municipio») | React Hook Form, Zod | Adecuación funcional |
| **T-15.3** | Filtro de municipio en el inicio: selector con «Todos los municipios» y la misma lista; consulta de inmediato al cambiar y vuelve a la página 1 | React | Usabilidad |
| **T-15.4** | Barra «Filtros:» desplegable: un clic muestra u oculta el municipio y el orden (`aria-expanded`); cerrada, indica cuántos filtros están en uso. «Limpiar filtros» quita categoría, búsqueda, municipio y orden | React, CSS | Usabilidad |
| **T-15.5** | Filtro «Fechas de cosecha» del diseño: se muestra deshabilitado con el aviso «Próximamente», porque el catálogo todavía no filtra por fecha de cosecha (O-8) | React, CSS | Usabilidad |
| **T-15.6** | Diseño adaptable de la barra de filtros: en celular los filtros ocupan todo el ancho, uno debajo del otro | CSS | Usabilidad |
| **T-15.7** | Verificación: `npm run build` y `npm run lint` sin errores, y prueba contra el backend con datos de Supabase (municipio con y sin mayúsculas, municipio combinado con categoría, registro con un municipio de la lista) | Vite, ESLint | Mantenibilidad |

#### Validaciones (HU-15)

| ID | Validación | Regla | Resultado esperado |
| :--- | :--- | :--- | :--- |
| **V-15.1** | Solo el municipio seleccionado | Con un municipio escogido, todas las tarjetas tienen ese municipio | Se muestran solo esos productos |
| **V-15.2** | Todos los municipios | Con «Todos los municipios» no se envía el parámetro `municipio` | Vuelve el catálogo completo |
| **V-15.3** | Municipio sin productos | La consulta responde una lista vacía | Mensaje de catálogo vacío, no error |
| **V-15.4** | Registro con lista cerrada | Sin municipio escogido no se envía el formulario | «Selecciona tu municipio» |
| **V-15.5** | Mismo nombre en registro y filtro | El municipio se guarda tal como aparece en la lista (por ejemplo, «Jamundí») | El filtro lo encuentra |
| **V-15.6** | Filtros combinados | El municipio se combina con la categoría, la búsqueda y el orden | Se envían todos en la misma consulta |
| **V-15.7** | Filtros ocultos en uso | Con la barra cerrada y un municipio u orden escogido | El botón «Filtros:» muestra cuántos están en uso |
| **V-15.8** | Fechas de cosecha | Los campos de fecha no se pueden usar | Deshabilitados, con «Próximamente» |

---

### Detalle de producto (complemento de HU-20, agregado el 1 de diciembre)

| Detalle | Descripción |
| :--- | :--- |
| **Descripción** | Como usuario (comprador o agricultor), quiero hacer clic en un producto del inicio y ver su información completa, para conocer la oferta antes de decidir. |
| **Origen** | Diseño de Canva de la página de inicio. Acordado por el equipo por mensajes el 1 de diciembre (ver la bitácora de daily scrum). |
| **Escenario BDD** | **Given:** Existe un producto publicado con stock disponible.<br>**When:** El usuario hace clic en su tarjeta en la página de inicio.<br>**Then:** El sistema muestra la imagen, el precio por unidad, el stock, la información general (nombre, tipo, categoría, unidad de medida y ubicación) y el agricultor que lo publica. |

Endpoint nuevo: `GET /api/v1/catalogo/{idProducto}`. Devuelve un `ProductoCatalogoRespuesta`, el mismo objeto de cada producto del listado, con la misma consulta, la misma regla de stock y los mismos roles. **No requiere cambios en la base de datos.**

Contenido de la pantalla según el diseño:

| Elemento del diseño | Dato | Origen |
| :--- | :--- | :--- |
| Imagen | `imagen` | Producto |
| `$370 c/Kg` | `precio` y símbolo de `unidadMedida` | Producto |
| `Stock: 3` | `cantidadDisponible` (suma de los lotes con existencias) | Lotes |
| Nombre, tipo y categoría del producto | `nombre`, `tipoProducto`, `categoria` | Producto y categoría |
| Unidad de medida (`Kilogramos`) | Nombre en plural de `unidadMedida` | Producto |
| Ubicación | `municipio` (`usuario.ubicacion_valle`) | Agricultor |
| Nombre y rol del agricultor | `nombreAgricultor` y el texto fijo «Agricultor» | Agricultor |
| Foto del agricultor | Imagen por defecto: la base de datos no guarda foto de perfil | O-10 |

#### Tareas de backend (detalle)

| ID Tarea | Descripción técnica | Componente/Tecnología | Atributo ISO 25010 |
| :--- | :--- | :--- | :--- |
| **T-20.12** | `CatalogoConsultaRepository.buscarProductoCatalogo(idProducto)`: reutiliza la selección, el origen y la agrupación de la consulta del catálogo, filtrada por id, en una sola consulta | Spring Data JPA, JPQL | Eficiencia de desempeño |
| **T-20.13** | `CatalogoService.obtener(idProducto, puedeComprar)`: un id no positivo, inexistente o sin stock lanza `ProductoNoEncontradoException` (`404 PRODUCTO_NO_ENCONTRADO`) | Spring `@Service`, `@Transactional(readOnly = true)` | Adecuación funcional |
| **T-20.14** | `GET /api/v1/catalogo/{idProducto}` en `CatalogoController`, con `Cache-Control: no-store` y `puedeComprar` según el rol | Spring Web | Fiabilidad |
| **T-20.15** | `SecurityConfig` (y `BddSecurityConfig` de las pruebas): `/api/v1/catalogo/*` solo para `COMPRADOR` y `AGRICULTOR` | Spring Security | Seguridad |
| **T-20.16** | Pruebas: repositorio contra H2 (datos y suma de lotes, sin stock, id inexistente), servicio (datos, `puedeComprar`, 404, id no positivo), controlador (200 por rol, `no-store`, sin datos sensibles, 404, 400 con id no numérico) y seguridad (401 sin token o con token inválido, 200 por rol) | JUnit 5, Mockito, MockMvc, H2 | Mantenibilidad |
| **T-20.17** | Escenarios BDD en `catalogoBDD.feature`: detalle para el comprador, detalle para el agricultor sin compra, cantidad actualizada, producto agotado (404), id inexistente, `0` o no numérico, y sin sesión (401) | Cucumber | Adecuación funcional |

#### Tareas de frontend (detalle)

| ID Tarea | Descripción técnica | Componente/Tecnología | Atributo ISO 25010 |
| :--- | :--- | :--- | :--- |
| **T-20.18** | `catalogoService.obtener(idProducto)` y hook `useProductoCatalogo`: muestra de una vez el producto de la tarjeta en la que se hizo clic y siempre consulta el detalle para tener el stock actualizado; cancela la petición si se cambia de producto | React hooks, Axios | Fiabilidad |
| **T-20.19** | Página `ProductDetailPage` (ruta `/productos/:idProducto`) igual al diseño: «volver», imagen, precio por unidad, stock, logo (`logo-agrovalle.png`), «Información general:» y tarjeta del agricultor; sin botón de compra para el agricultor. Tamaños de letra y de las tarjetas de información y del agricultor ajustados tras la revisión del 1 de diciembre; la sección «Información general» y la tarjeta del agricultor se subieron para que el logo no las empuje hacia abajo | React, React Router, CSS | Usabilidad |
| **T-20.20** | Estados de la página: carga (esqueleto), producto no disponible o agotado (solo con el código `404 PRODUCTO_NO_ENCONTRADO`, con «Ir al inicio»), cualquier otro error, incluido un `404` sin ese código, con «Reintentar», y sesión vencida (401: vuelve al inicio de sesión) | React | Usabilidad |
| **T-20.21** | La tarjeta del inicio pasa a ser un enlace al detalle (clic o teclado), con efecto al pasar el mouse; diseño adaptable para celular | React Router, CSS | Usabilidad |

#### Validaciones (detalle)

| ID | Validación | Regla | Respuesta |
| :--- | :--- | :--- | :--- |
| **V-20.14** | Autenticación | Sin token o con token inválido | `401` |
| **V-20.15** | Acceso por rol | `COMPRADOR` y `AGRICULTOR` ven el detalle; `puedeComprar` es `true` solo para el comprador | `200` |
| **V-20.16** | Solo productos con stock | Si el producto no existe, el id no es positivo o ya no tiene stock | `404 PRODUCTO_NO_ENCONTRADO` |
| **V-20.17** | Id con formato inválido | El id no es un número (`/catalogo/abc`) | `400 PARAMETRO_INVALIDO` |
| **V-20.18** | Mismos datos que el listado | Los campos coinciden con los de la tarjeta, sin correo, documento, teléfono ni contraseña del agricultor | `200` |
| **V-20.19** | Frescura | Después de actualizar un lote, el detalle muestra la cantidad nueva; `Cache-Control: no-store` | `200` |
| **V-20.20** | Volver | Desde el inicio, «volver» regresa a la página anterior; con el enlace abierto directamente, va al inicio | Navegación |

---

### Inventario del agricultor (complemento de HU-13, agregado el 1 de diciembre)

| Detalle | Descripción |
| :--- | :--- |
| **Descripción** | Como agricultor, quiero ver en la pantalla «Inventario» todos los productos que he publicado, con su stock, para controlar mi inventario y saber cuáles se agotaron. |
| **Origen** | Diseño de Canva de la página «Inventario» (sección «Mis productos»). Complementa HU-13 (Control de inventario): el agricultor necesita ver sus productos para mantener actualizado su inventario. Acordado por el equipo por mensajes el 1 de diciembre (ver la bitácora de daily scrum). |
| **Escenario BDD** | **Given:** Un agricultor autenticado que publicó productos, algunos con stock y otros agotados.<br>**When:** Abre la página «Inventario».<br>**Then:** El sistema muestra solo sus productos, cada uno con su precio, unidad y stock; los agotados aparecen con la etiqueta «Agotado». |

No existía un endpoint para listar los productos del agricultor: `GET /api/v1/catalogo` muestra los de todos los agricultores, no filtra por agricultor y oculta los productos sin stock. Se crea `GET /api/v1/productos/mios`. **No requiere cambios en la base de datos.**

Decisiones del equipo (1 de diciembre):

* **Endpoint nuevo** solo para el agricultor, con paginación, filtros de categoría y texto y el mismo orden del catálogo. No tiene filtro de municipio, porque todos los productos son del mismo agricultor.
* **Productos agotados:** el backend los incluye con `cantidadDisponible = 0` (el agricultor ve todo lo que publicó). El frontend muestra la etiqueta «Agotado» en lugar del stock.
* **Botón «Editar»:** se muestra como en el diseño, pero deshabilitado con el aviso «Próximamente», hasta tener el diseño de la pantalla de edición (O-12).
* **Fechas de cosecha:** igual que en el inicio, deshabilitado con «Próximamente» (O-8).

> Los identificadores empiezan en T-13.11 porque HU-13 ya tenía tareas con los números anteriores. Las de backend son T-13.11 a T-13.16 y las de frontend T-13.17 a T-13.23.

#### Tareas de backend (inventario)

| ID Tarea | Descripción técnica | Componente/Tecnología | Atributo ISO 25010 |
| :--- | :--- | :--- | :--- |
| **T-13.11** | `InventarioConsultaRepository.buscarInventario(idAgricultor, criterios, pageable)`: parte de los productos del agricultor y une sus lotes con existencias con `left join`, así aparecen también los productos sin stock (suma 0). Una consulta por página más el conteo cuando hace falta; escape de `%` y `_` en el texto | Spring Data JPA, JPQL con proyección | Eficiencia de desempeño |
| **T-13.12** | `InventarioConsultaSolicitud` (página, tamaño 1-50, categoría, texto de máximo 100 caracteres y orden) y `ProductoInventarioRespuesta` (sin datos del agricultor) | Java records, Jakarta Validation | Adecuación funcional |
| **T-13.13** | `InventarioService.listar(correo, consulta)`: el agricultor sale del token y su rol se lee de la base de datos; valida que la categoría exista | Spring `@Service`, `@Transactional(readOnly = true)` | Seguridad |
| **T-13.14** | `InventarioController`: `GET /api/v1/productos/mios` con `Cache-Control: no-store`, en un controlador aparte para no cambiar `ProductoController` | Spring Web | Fiabilidad |
| **T-13.15** | Pruebas: repositorio contra H2 (solo productos propios, agotados con 0, suma de lotes, filtros, comodines, orden, paginación, inventario vacío), servicio (datos, criterios, texto en blanco, categoría inexistente, comprador, usuario inexistente), controlador (200, valores por defecto, parámetros, 400, 404, 403, vacío) y seguridad (401 sin token o con token inválido, 200 con token) | JUnit 5, Mockito, MockMvc, H2 | Mantenibilidad |
| **T-13.16** | Escenarios BDD `inventarioBDD.feature`: solo los productos propios, agotado con cantidad 0, filtros por categoría y texto, orden por precio, categoría inexistente (404), parámetros inválidos (400), comprador (403) y sin sesión (401) | Cucumber | Adecuación funcional |

#### Tareas de frontend (inventario)

| ID Tarea | Descripción técnica | Componente/Tecnología | Atributo ISO 25010 |
| :--- | :--- | :--- | :--- |
| **T-13.17** | `FarmerLayout`: estructura común de las páginas del agricultor (menú lateral, barra superior con búsqueda y botón «Publicar nuevo producto»), reutilizada por el inicio y el inventario | React | Mantenibilidad |
| **T-13.18** | Menú lateral con navegación: «Inicio» e «Inventario» llevan a su página y la sección activa queda resaltada. Los íconos se pintan con el color del texto (máscara CSS): blancos si la opción está inactiva y verdes si está activa, sin importar el color con el que se exportó cada SVG | React Router, CSS | Usabilidad |
| **T-13.19** | `inventarioService`, tipos `ProductoInventario` y hook `useInventario`, sobre un hook genérico `useConsultaPaginada` que también usa el catálogo (cancela la petición anterior si cambian los filtros) | React hooks, Axios | Mantenibilidad |
| **T-13.20** | Página `FarmerInventoryPage` (ruta `/inventario`, solo para agricultores) igual al diseño: «Categorias», tarjetas de categoría, «Mis productos», fechas de cosecha deshabilitadas, «Filtros:» con el orden, paginación y cuadrícula | React, CSS | Usabilidad |
| **T-13.21** | `InventoryCard`: imagen, nombre, precio, «Stock: N» y unidad; etiqueta «Agotado» cuando el stock es 0; botón «Editar» deshabilitado con «Próximamente» | React, CSS | Usabilidad |
| **T-13.22** | Reutilización: `ProductGrid` recibe la tarjeta a mostrar (catálogo o inventario) y `CatalogFilters` permite ocultar el municipio | React | Mantenibilidad |
| **T-13.23** | Estados de la página: carga, inventario vacío («Todavía no has publicado productos»), sin coincidencias con «Limpiar filtros», error con «Reintentar» y sesión vencida (401: vuelve al inicio de sesión) | React | Usabilidad |

#### Validaciones (inventario)

| ID | Validación | Regla | Respuesta |
| :--- | :--- | :--- | :--- |
| **V-13.1** | Autenticación | Sin token o con token inválido | `401` |
| **V-13.2** | Rol | Solo `AGRICULTOR`; un comprador no tiene inventario | `403 ROL_AGRICULTOR_INVALIDO` |
| **V-13.3** | Solo productos propios | El agricultor sale del token; nunca ve productos de otro agricultor | `200` |
| **V-13.4** | Productos agotados | Aparecen con `cantidadDisponible = 0`; la interfaz muestra «Agotado» | `200` |
| **V-13.5** | Parámetros | `pagina` ≥ 0, `tamano` de 1 a 50, `idCategoria` positivo, `texto` de máximo 100 caracteres y `orden` de la lista | `400 VALIDACION_FALLIDA` |
| **V-13.6** | Categoría | Si el id no existe | `404 CATEGORIA_NO_ENCONTRADA` |
| **V-13.7** | Frescura | Después de actualizar un lote, el inventario muestra la cantidad nueva; `Cache-Control: no-store` | `200` |
| **V-13.8** | Inventario vacío | Un agricultor sin productos recibe una lista vacía, no un error | `200` |
| **V-13.9** | Acceso a la página | `/inventario` solo para agricultores; otro rol vuelve al inicio | Navegación |

---

### Entorno de producción y Flyway (agregado el 1 de diciembre)

| Detalle | Descripción |
| :--- | :--- |
| **Origen** | Requisitos técnicos de la entrega del tercer corte (sustentación del 3 de diciembre): base de datos PostgreSQL gestionada con Flyway, workflow `cd.yml`, tag `v3.0.0-final` y entorno de producción que responda `HTTP 200`. |
| **Decisión** | La base de datos de Supabase que ya existe es solo de pruebas (staging), así que producción tiene su **propio proyecto de Supabase** (PostgreSQL). El backend se despliega en Render con el `Dockerfile` y el frontend como sitio estático de Render. |

Antes de este cambio, `schema.sql` no lo ejecutaba nadie (`spring.sql.init.mode: never`), las categorías se cargaban a mano y cada cambio del esquema se aplicaba a mano en Supabase. Una base de datos de producción nueva habría arrancado vacía.

#### Tareas (entorno de producción)

| ID Tarea | Descripción técnica | Componente/Tecnología | Atributo ISO 25010 |
| :--- | :--- | :--- | :--- |
| **T-INF.1** | Agregar Flyway (`flyway-core` y `flyway-database-postgresql`). `schema.sql` pasa a `db/migration/V1__esquema_inicial.sql`, sin las líneas `SET` de `pg_dump` (`search_path` vacío y `transaction_timeout`, que no existe antes de PostgreSQL 17) | Flyway, PostgreSQL | Mantenibilidad |
| **T-INF.2** | `V2__categorias_iniciales.sql`: las 7 categorías con los ids que usa el frontend (`constants/categorias.ts`), con `ON CONFLICT DO NOTHING` y la secuencia ajustada al id más alto | Flyway, SQL | Fiabilidad |
| **T-INF.3** | `baseline-on-migrate`: las bases que ya tenían las tablas (local y staging) se marcan como versión 1 sin ejecutar V1. Las pruebas (H2) desactivan Flyway | `application.yml` | Compatibilidad |
| **T-INF.4** | Proyecto de Supabase de producción, conectado por el *session pooler* (IPv4) | Supabase (PostgreSQL) | Fiabilidad |
| **T-INF.5** | Backend en Render (Docker) con sus variables de entorno (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` propio y `APP_CORS_ALLOWED_ORIGINS`) y frontend como sitio estático (`VITE_API_URL`, regla de *rewrite* a `index.html`) | Render | Portabilidad |
| **T-INF.6** | Workflow `cd.yml`: pruebas y Checkstyle, despliegue con los *deploy hooks* de Render y prueba de humo (frontend `200`, login `401`) | GitHub Actions | Fiabilidad |
| **T-INF.7** | Tag `v3.0.0-final` | Git | Mantenibilidad |

#### Validaciones (entorno de producción)

| ID | Validación | Regla | Resultado |
| :--- | :--- | :--- | :--- |
| **V-INF.1** | Base vacía | Al arrancar, Flyway aplica V1 y V2: 14 tablas y 7 categorías | Verificado en PostgreSQL 17 local |
| **V-INF.2** | Base existente | Con las tablas y las categorías ya creadas, Flyway marca la versión 1 y V2 no inserta nada ni falla | Verificado en PostgreSQL 17 local |
| **V-INF.3** | Pruebas | `mvn verify` (506 pruebas, JaCoCo) y Checkstyle siguen pasando | Verificado |
| **V-INF.4** | Producción | El frontend responde `200` y `POST /api/v1/auth/login` con un usuario inexistente responde `401` (la base de datos responde) | Prueba de humo de `cd.yml` |

---

## 3. Concurrencia

Este sprint no cambia estados de pedidos ni de lotes: sus endpoints son de solo lectura. El único riesgo de concurrencia está en la interfaz.

| Escenario | Riesgo | Mecanismo | Resultado esperado |
| :--- | :--- | :--- | :--- |
| **Cambios rápidos de filtro en el catálogo** (HU-04, HU-15) | Una respuesta vieja reemplaza a la más reciente | `AbortController` en `useCatalogo` (T-04.3) | Se cancela la petición anterior; se muestra siempre la última consulta |
| **Cambios rápidos de filtro en el inventario** (complemento de HU-13) | Una respuesta vieja reemplaza a la más reciente | `AbortController` en `useConsultaPaginada` (T-13.19) | Se cancela la petición anterior; se muestra siempre la última consulta |

---

## 4. Observaciones

Las observaciones O-1 a O-7 eran de HU-07 y pasaron al planning del Sprint 5. Estas conservan su número para no romper las referencias de la bitácora.

| # | Observación | Propuesta |
| :--- | :--- | :--- |
| **O-8** | El diseño de la página de inicio incluye el filtro «Fechas de cosecha», pero `GET /api/v1/catalogo` no recibe ni devuelve la fecha de cosecha. El dato existe en `lote_produccion.fecha_cosecha`. | Crear una tarea de backend en un sprint posterior (parámetros como `cosechaDesde` y `cosechaHasta`) y luego habilitar el filtro de T-15.5. |
| **O-9** | HU-04 y HU-15 están escritas «como comprador», pero la página que se construye es el inicio del agricultor, que también ve el catálogo (sin comprar). Todavía no existe una página de inicio del comprador. | Reutilizar los mismos componentes (`CategoryCards`, `CatalogFilters`, `ProductGrid`) y la página de detalle (`ProductDetailPage`) cuando se haga el inicio del comprador. |
| **O-10** | El detalle de producto (complemento de HU-20) entró el 1 de diciembre, después del planning, y no tiene estimación. El diseño muestra una foto del agricultor, pero la base de datos no guarda foto de perfil. El logo se corrigió el 1 de diciembre con `logo-agrovalle.png`: canasta y texto «AgroValle Connect», con fondo transparente (153 × 203 px). | Estimarlo en la revisión del sprint. Por ahora se usa la imagen de perfil por defecto. Si se quiere la foto real, hace falta una columna nueva en `usuario` (cambio de base de datos para otro sprint) y una forma de subirla. |
| **O-11** | En el menú lateral del agricultor, la opción «Transporte» pasó a llamarse «Pedidos» (acordado por mensajes el 1 de diciembre). Por ahora no lleva a ninguna página, igual que antes. | Conectarla a «Mis pedidos» (`GET /api/v1/pedidos/recibidos`) cuando se haga esa pantalla. |
| **O-12** | El inventario del agricultor (complemento de HU-13) entró el 1 de diciembre, después del planning, y no tiene estimación. Su botón «Editar» está deshabilitado: falta el diseño de la pantalla de edición, y para editar un lote hace falta conocer su `idLote`, pero no existe un endpoint que liste los lotes de un producto. | Estimarlo en la revisión del sprint. Cuando llegue el diseño de la edición, agregar `GET /api/v1/productos/{idProducto}/lotes` (solo para el dueño) y conectar «Editar» con los `PATCH` de producto y lote que ya existen. |
| **O-13** | El entorno de producción y Flyway (T-INF.1 a T-INF.7) entraron el 1 de diciembre por la entrega del tercer corte, después del planning, y no tienen estimación. Con Flyway, las migraciones T-07.1 y T-07.2 del Sprint 5 ya no se aplican a mano en Supabase. | Estimarlo en la revisión del sprint. En el Sprint 5, escribir T-07.1 y T-07.2 como migraciones nuevas (`V3__...`, `V4__...`). |

---

## 5. Release 1.3.0

| Detalle | Descripción |
| :--- | :--- |
| **Versión** | 1.3.0. Según el versionado semántico, sube el número menor porque agrega funcionalidad nueva compatible con lo anterior (endpoints de detalle e inventario y páginas nuevas); no es solo una corrección de errores (1.2.x). |
| **Contenido** | HU-04, HU-15, detalle de producto (complemento de HU-20) e inventario del agricultor (complemento de HU-13). |
| **Endpoints nuevos** | `GET /api/v1/catalogo/{idProducto}` y `GET /api/v1/productos/mios`. Ningún endpoint existente cambia de contrato. |
| **Base de datos** | Sin cambios en las tablas. Desde esta versión el esquema lo gestiona Flyway (T-INF.1 a T-INF.3): en las bases existentes solo se crea la tabla `flyway_schema_history`. |
| **Rama** | `release/v1.3.0`, siguiendo el flujo GitFlow del README. |
| **Antes de publicarla** | `mvn test` en `backend` (incluye las pruebas BDD), y `npm run build` y `npm run lint` en `frontend`. Prueba manual contra Supabase del inicio, el detalle y el inventario. |

---

## 6. Orden de ejecución sugerido

1. **HU-04 y HU-15** (T-04.1 a T-04.12 y T-15.1 a T-15.7): solo frontend. Primero la conexión al catálogo (T-04.1 a T-04.3), luego las categorías y las tarjetas, y al final el municipio y la barra de filtros.
2. **Detalle de producto** (T-20.12 a T-20.21): primero el endpoint y sus pruebas (T-20.12 a T-20.17), luego la página (T-20.18 a T-20.21).
3. **Inventario del agricultor** (T-13.11 a T-13.23): primero el endpoint y sus pruebas (T-13.11 a T-13.16), luego la página (T-13.17 a T-13.23).
4. **Release 1.3.0**: pruebas completas, pull request a `develop` y rama `release/v1.3.0`.

**Demo del sprint:**
1. En la página de inicio, se escoge la categoría «Verduras»: solo aparecen sus productos; otro clic quita el filtro.
2. Se abre «Filtros:» y se escoge el municipio «Dagua»: solo aparecen los productos de agricultores de Dagua, combinables con la categoría y la búsqueda.
3. Un usuario nuevo se registra escogiendo su municipio de la lista, y sus productos aparecen al filtrar por ese municipio.
4. Se hace clic en un producto del inicio: se abre su detalle con la imagen, el precio por unidad, el stock, la información general y el agricultor; «volver» regresa al inicio.
5. El agricultor abre «Inventario» en el menú: ve solo sus productos, con su stock; un producto con el lote en 0 aparece con la etiqueta «Agotado» y el botón «Editar» dice «Próximamente».
