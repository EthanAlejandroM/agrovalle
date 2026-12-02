# Sprint 4 Review – AgroValle Connect

**Proyecto:** AgroValle Connect  
**Sprint:** Sprint 4  
**Periodo:** 29 de noviembre – 1 de diciembre de 2026  
**Release:** 1.3.0  
**Equipo:** Ethan Alejandro Mezu Quizaboni, Julián David Peña Chocue, Bairon Palacios Urrutia, Nicolle Mera Gomez  

---

## 1. Objetivo del Sprint 4

Completar la funcionalidad pendiente del catálogo y del inventario que quedó sin interfaz o sin endpoint en los sprints 2 y 3: los filtros del catálogo en la página de inicio (HU-04 y HU-15), el detalle de producto (complemento de HU-20) y el inventario del agricultor (complemento de HU-13). Lo terminado sale como **release 1.3.0**. Además, para la entrega del tercer corte, se preparó el entorno de producción con el esquema de la base de datos gestionado por Flyway.

---

## 2. Resumen del trabajo comprometido y entregado

| ID | Trabajo | Prioridad | Estimación | Estado | Evidencia técnica verificada |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **HU-04** | Filtro de categoría de producto | Should | 3 | Completado | Página de inicio conectada a `GET /api/v1/catalogo`: `apiV1` con token, `catalogoService`, `useCatalogo` con cancelación de peticiones, `CategoryCards` como filtro, `ProductCard` con datos reales, estados de `ProductGrid`, paginación, búsqueda y orden (T-04.1 a T-04.12). |
| **HU-15** | Filtro por municipio | Should | 3 | Completado | Lista cerrada de los 42 municipios del Valle en el registro (`z.enum`) y en el inicio, barra «Filtros:» desplegable, «Fechas de cosecha» deshabilitado con «Próximamente» y diseño adaptable (T-15.1 a T-15.7). |
| **Complemento de HU-20** | Detalle de producto | Must | Sin estimar (O-10) | Completado | `GET /api/v1/catalogo/{idProducto}`, regla de seguridad, pruebas y escenarios BDD (T-20.12 a T-20.17); página `ProductDetailPage` igual al diseño (T-20.18 a T-20.21). |
| **Complemento de HU-13** | Inventario del agricultor | Must | Sin estimar (O-12) | Completado | `GET /api/v1/productos/mios` con los productos agotados en 0, pruebas y `inventarioBDD.feature` (T-13.11 a T-13.16); `FarmerLayout`, navegación del menú lateral y página `FarmerInventoryPage` (T-13.17 a T-13.23). |
| **Entorno de producción** | Flyway y despliegue | Must | Sin estimar (O-13) | En cierre para la entrega | Flyway con las migraciones `V1__esquema_inicial.sql` y `V2__categorias_iniciales.sql`, verificado sobre una base vacía y sobre una base existente (T-INF.1 a T-INF.3). Proyecto de Supabase de producción, servicios de Render, `cd.yml` y tag `v3.0.0-final` (T-INF.4 a T-INF.7). |

**Puntos estimados completados:** 6 (HU-04 y HU-15), más los complementos de HU-20 y HU-13 y el entorno de producción, que se estiman en esta revisión.

---

## 3. Incremento funcional demostrado

### 3.1. Catálogo en la página de inicio (`HU-04` y `HU-15`)
- La página de inicio deja los datos de ejemplo y consulta el catálogo real. Las tarjetas de categoría funcionan como filtro: un clic la activa y otro la quita.
- El municipio se escoge de la misma lista cerrada en el registro y en el filtro, así que el nombre guardado siempre coincide con el que se busca (por ejemplo, «Jamundí»).
- Categoría, municipio, búsqueda por nombre y orden se combinan en una sola consulta; si un filtro cambia antes de que llegue la respuesta, la petición anterior se cancela.
- Estados de carga, catálogo vacío con «Limpiar filtros», error con «Reintentar» y sesión vencida (vuelve al inicio de sesión).

### 3.2. Detalle de producto (complemento de `HU-20`)
- Al hacer clic en una tarjeta se abre el detalle con la imagen, el precio por unidad, el stock, la información general y el agricultor, siguiendo el diseño de Canva.
- El endpoint reutiliza la consulta del catálogo, así que los datos y la regla de stock son los mismos del listado, sin exponer datos sensibles del agricultor.
- El agricultor ve el detalle sin botón de compra (`puedeComprar = false`).

### 3.3. Inventario del agricultor (complemento de `HU-13`)
- El agricultor ve en «Inventario» solo los productos que publicó, incluidos los agotados con la etiqueta «Agotado», para saber qué reabastecer.
- El menú lateral navega entre «Inicio» e «Inventario» y resalta la sección activa.

### 3.4. Base de datos gestionada con Flyway
- El esquema pasa de un script que se aplicaba a mano a migraciones versionadas que el backend aplica al arrancar.
- Una base vacía queda con las 14 tablas y las 7 categorías; las bases existentes (local y staging) se marcan como versión 1 sin perder datos.
- Las migraciones del Sprint 5 (T-07.1 y T-07.2) se escribirán como `V3` y `V4`, sin pasos manuales en Supabase.

---

## 4. Verificación de calidad y pruebas (TDD, BDD y CI)

- **Pruebas BDD (Cucumber / Gherkin en español):**
  - Nuevos escenarios del detalle de producto en `catalogoBDD.feature`: comprador, agricultor sin compra, cantidad actualizada, producto agotado, id inexistente o inválido y sin sesión.
  - Nueva suite `inventarioBDD.feature`: solo productos propios, agotados con cantidad 0, filtros, orden, categoría inexistente, parámetros inválidos, comprador (`403`) y sin sesión (`401`).
- **Pruebas unitarias, de integración y de seguridad:**
  - Repositorio contra H2, servicio, controlador y seguridad para los dos endpoints nuevos.
  - `mvn verify`: **506 pruebas, 0 fallos** (122 escenarios BDD).
- **Calidad estática y cobertura:**
  - Checkstyle con 0 violaciones y umbral global de cobertura JaCoCo (≥ 60 %) cumplido.
  - Frontend: `npm run build` y `npm run lint` sin errores.
- **Migraciones:** V1 y V2 verificadas sobre PostgreSQL 17, con una base vacía y con una base existente.

---

## 5. Elementos fuera de alcance / pendientes para el siguiente incremento

- **Filtro por fecha de cosecha (O-8):** queda deshabilitado con «Próximamente» hasta crear los parámetros en el backend.
- **Edición desde el inventario (O-12):** el botón «Editar» espera el diseño de la pantalla y un endpoint que liste los lotes de un producto.
- **Foto de perfil del agricultor (O-10):** se usa la imagen por defecto; la foto real necesita una columna nueva en `usuario`.
- **Pagos contraentrega (`HU-07`):** planeados para el Sprint 5, con las tareas pendientes de HU-19.
