# Bitácora de Daily Scrums — AgroValle Connect

**Equipo:** Ethan Alejandro Mezu Quizaboni, Julián David Peña Chocue, Bairon Palacios Urrutia, Nicolle Mera Gomez
**Periodo cubierto:** Sprint 0 (7–18 de septiembre), Sprint 1 (23–30 de septiembre), seguimiento del Sprint de Diseño/Sprint 2 (16 de octubre–16 de noviembre de 2026) y acuerdos del Sprint 4 (desde el 30 de noviembre de 2026)
**Formato:** cada Daily responde tres preguntas: ¿qué se hizo desde la última reunión?, ¿qué se hará hasta la próxima? y ¿qué impedimentos existen?

> **Fuentes y alcance:** las entradas de Sprint 0 y Sprint 1 se reconstruyeron a partir de la evidencia disponible en el repositorio. El seguimiento de octubre se basa en transcripciones y notas de reuniones de Teams compartidas por el equipo. El seguimiento del 6 al 16 de noviembre se reconstruye a partir del historial de `develop` y de la ejecución local compartida por el equipo, porque el repositorio no conserva minutas de Daily para esas fechas. Cuando una minuta no permite confirmar un avance o una asistencia, se registra como pendiente de confirmar; el avance reportado no equivale por sí solo al cierre de una tarea.

---

# Sprint 0 — Preparación del proyecto (7–18 de septiembre de 2026)

**Objetivo:** preparar el entorno, el flujo de trabajo y los artefactos iniciales antes de comenzar el desarrollo funcional.

> **Reconstrucción documental:** esta sección se contrastó con la rama `develop` y los Pull Requests públicos #1, #2, #3 y #6. El repositorio permite verificar cambios, autores, revisiones y fechas de integración; no conserva el contenido de las conversaciones de Daily Scrum. Por ello, las tablas registran únicamente evidencia verificable y no atribuyen intervenciones individuales que no constan allí.

## Daily 0.1 — Lunes 7 de septiembre de 2026

| Integrante | Ayer | Hoy | Impedimentos |
|---|---|---|---|
| Equipo | No se encontró actividad anterior registrada en la rama. | El historial del proyecto señala el commit inicial del repositorio `agrovalle`. | No consta en el repositorio. |

**Evidencia:** commit `Initial commit` (7 sep), referido en la bitácora original.

## Daily 0.2 — Martes 15 de septiembre de 2026

| Integrante | Ayer | Hoy | Impedimentos |
|---|---|---|---|
| Equipo | Sin registro público verificable para esta fecha. | Sin registro público verificable para esta fecha. | No consta en el repositorio. |

**Nota:** no se completan avances ni participantes de una Daily a partir de suposiciones.

## Daily 0.3 — Miércoles 16 de septiembre de 2026

| Integrante | Ayer | Hoy | Impedimentos |
|---|---|---|---|
| Ethan | Preparación de la base del proyecto. | PR #1 integró Maven y Spring Boot, Checkstyle, `.gitignore`, Husky/pre-commit, estructura inicial y pruebas. PR #2 actualizó el README con visión, integrantes y Git Flow. | No se reportaron impedimentos en la descripción de los PR. |
| Nicolle | Preparación de artefactos de documentación. | PR #3 integró `docs/dod.md` y el documento inicial de historias de usuario. | No se reportaron impedimentos en el PR. |
| Equipo revisor | — | PR #1 recibió comentarios de revisión de Julián y Nicolle; Ethan aprobó los cambios del PR #3. | — |

**Evidencia:** PR #1 (integrado el 16 sep; verificación declarada: `mvn test`, Checkstyle sin infracciones y hook pre-commit); PR #2 y PR #3 (integrados el 16 sep).

## Daily 0.4 — Jueves 17 de septiembre de 2026

| Integrante | Ayer | Hoy | Impedimentos |
|---|---|---|---|
| Nicolle | Historias de usuario y Definition of Done publicados en el repositorio. | El commit `ac90680` ajustó la condición *When* de HU-01 y HU-11. | El historial no documenta el motivo más allá del ajuste de precisión de los escenarios. |

**Evidencia:** commit `ac906806eac5be0ca5ab42e3043cb281c70b28b7`, incluido después en el PR #6.

## Daily 0.5 — Viernes 18 de septiembre de 2026

| Integrante | Ayer | Hoy | Impedimentos |
|---|---|---|---|
| Nicolle | Correcciones a historias y al DoD. | PR #6 actualizó el DoD, incorporó cuatro historias adicionales al backlog y reunió las correcciones BDD de HU-01 y HU-11. | No se reportaron impedimentos en la descripción del PR. |

**Evidencia:** PR #6 integrado en `develop` el 18 sep. El backlog quedó con 19 historias.

**Resultado del Sprint 0:** quedó publicada la base Maven/Spring Boot con Java 17, la estrategia Git Flow, las comprobaciones de calidad y el pre-commit, además del backlog y el Definition of Done. Commitlint se incorporó el 23 de septiembre, ya en Sprint 1, por lo que no se presenta como entregable del Sprint 0.

---

# Sprint 1 — Registro de usuarios (23–30 de septiembre de 2026)

**Sprint Goal:** habilitar el registro de Agricultores y Compradores, garantizando la integridad de los datos en PostgreSQL.

---

## Daily 1.1 — Miércoles 23 de septiembre de 2026

| Integrante | Ayer (Sprint 0 / trabajo previo) | Hoy | Impedimentos |
|---|---|---|---|
| Nicolle | Backlog, DoD y criterios BDD documentados. | T-01.1 a T-01.4: dependencias y conexión a PostgreSQL, entidad `Usuario`, `schema.sql`, `UsuarioRepository` con su prueba, clase principal de Spring Boot. | La entidad y el esquema necesitaron varias correcciones hasta quedar alineados. |
| Ethan | Configuración de Husky, Checkstyle y Maven. | Configurar Commitlint y depurar los hooks de Husky (PR #31). | Ninguno. |
| Julián | Revisión del repositorio y de la HU-11. | Sincronizar su rama de HU-11 con `develop` y actualizar `package-lock.json`. | Ninguno. |
| Bairon | Sin registro verificable en la evidencia disponible. | Sin registro verificable en la evidencia disponible. | Sin registro verificable en la evidencia disponible. |

**Evidencia:** PR #29, #30, #31 y #32 integrados en `develop`.

---

## Daily 1.2 — Jueves 24 de septiembre de 2026

| Integrante | Ayer | Hoy | Impedimentos |
|---|---|---|---|
| Nicolle | Esquema, repositorio, controlador y DTO base. | Agregar getters/setters a las clases de usuario, ajustar el endpoint de registro, documentar las variables de entorno de la base de datos en el README y sincronizar su rama con `develop`. | Ninguno. |
| Ethan, Julián, Bairon | Sin registro verificable en la evidencia disponible. | Sin registro verificable en la evidencia disponible. | Sin registro verificable en la evidencia disponible. |

**Evidencia:** commits `refactor: update registration endpoint`, `docs: add database environment variables`. PR #33 pendiente de revisión.

---

## Daily 1.3 — Lunes 28 de septiembre de 2026

| Integrante | Ayer | Hoy | Impedimentos |
|---|---|---|---|
| Ethan | Configuración de herramientas de calidad. | Revisar y fusionar el PR #33; alinear el esquema con el nombre de columnas de Hibernate; implementar el servicio de registro (T-01.6); crear pruebas del servicio e incorporar H2 como base de datos de pruebas. | Las columnas del esquema no coincidían con el mapeo de Hibernate, lo que impedía persistir usuarios. Se corrigió con `fix(db)`. |
| Nicolle, Julián, Bairon | Sin registro verificable en la evidencia disponible. | Sin registro verificable en la evidencia disponible. | Sin registro verificable en la evidencia disponible. |

**Evidencia:** commits `fix(db)`, `feat(hu-01)`, `test(hu-01)`, `build(test)`.

---

## Daily 1.4 — Martes 29 de septiembre de 2026

| Integrante | Ayer | Hoy | Impedimentos |
|---|---|---|---|
| Julián | Sincronización de su rama de HU-11. | Implementar el registro de compradores (T-11.1 y T-11.2): rol `COMPRADOR` sobre el endpoint `/api/v1/auth/register`. Fusionar el PR #75 (HU-01). | Conflictos al integrar con `develop`, porque HU-01 y HU-11 modifican el mismo servicio y controlador. |
| Ethan | Servicio de registro de HU-01 y pruebas. | Revisar y fusionar el PR #76 (HU-11) en `develop`. | Ninguno. |
| Nicolle, Bairon | Sin registro verificable en la evidencia disponible. | Sin registro verificable en la evidencia disponible. | Sin registro verificable en la evidencia disponible. |

**Evidencia:** PR #75 (HU-01) y PR #76 (HU-11) integrados en `develop`.

---

## Daily 1.5 — Miércoles 30 de septiembre de 2026

| Integrante | Ayer | Hoy | Impedimentos |
|---|---|---|---|
| Nicolle | Revisión de integración. | Documentar el *Sprint Goal* y el desglose técnico de las tareas de HU-01 y HU-11 (`docs/sprint1-planning.md`, PR #77). Fusionar el PR #78. | La planeación escrita quedó documentada al final del Sprint, después del desarrollo. |
| Ethan | Revisión del PR #76. | Mejorar validación y manejo de errores (T-01.8), ampliar la cobertura de pruebas, eliminar la prueba por defecto y mover las credenciales de la base de datos a variables de entorno (PR #78). | Ninguno. |
| Julián, Bairon | Sin registro verificable en la evidencia disponible. | Sin registro verificable en la evidencia disponible. | Sin registro verificable en la evidencia disponible. |

**Evidencia:** PR #77 y #78 integrados en `develop`.

---

## Resumen de impedimentos del Sprint 1

| # | Impedimento | Cómo se resolvió |
|---|---|---|
| 1 | Entidad y esquema SQL desalineados. | Correcciones sucesivas de `Usuario` y `schema.sql`. |
| 2 | Nombres de columnas distintos entre el esquema y Hibernate. | Commit `fix(db): align schema columns with hibernate naming`. |
| 3 | Conflictos entre ramas que modifican `UsuarioService` y `UsuarioController`. | Se integró `develop` en cada rama antes del PR. |
| 4 | Credenciales de PostgreSQL escritas en `application.yml`. | Se leen de `DB_USERNAME` y `DB_PASSWORD` (variables de entorno). |


---

# Sprint de Diseño y seguimiento del Sprint 2 (16 de octubre–16 de noviembre de 2026)

**Contexto:** desde el inicio del Sprint de Diseño y del Sprint 2, el equipo ha trabajado en cerrar tareas pendientes del Sprint 1 y completar los artefactos de diseño, en paralelo con la preparación del siguiente incremento. Según el equipo, el documento de planificación del Sprint 2 y el tablero GitHub Projects **SPRINTS** ya contienen el Sprint Goal y las tareas con prioridad **Must/Should**.

## Daily 2.1 — 16 de octubre de 2026

| Pregunta | Resumen |
|---|---|
| ¿Qué se reportó? | Se revisaron avances de HU-01 y HU-11, las pruebas existentes y el tablero Kanban. El equipo indicó límites WIP de hasta tres tareas en **In Progress** y dos en **Code Review**. |
| ¿Qué sigue? | Preparar el checklist y los artefactos de diseño; completar wireframes para agricultor y comprador; aclarar permisos por rol; documentar CI, JaCoCo y TDD; elaborar el diagrama de despliegue y la comparación IEEE 29148 frente a BDD. |
| ¿Qué impedimentos hubo? | HU-11 tenía dificultades de integración en el Pull Request. También había dudas sobre cómo evidenciar TDD y documentar las pruebas, y faltaba información de planificación para cerrar los mockups. |

**Evidencia:** transcripción de la reunión de Teams del 16 de octubre.

## Daily 2.2 — 19 de octubre de 2026

| Pregunta | Resumen |
|---|---|
| ¿Qué se reportó? | El equipo informó avances importantes en tareas del Sprint 1 y del Sprint de Diseño. Se indicó que las tareas de planificación del Sprint 2 estaban listas para iniciar. |
| ¿Qué sigue? | Compartir el estado de las tareas, resolver la carga de cambios y continuar la planificación y el trabajo de diseño. |
| ¿Qué impedimentos hubo? | Se mencionó un problema al subir cambios para corregir y disponibilidad desigual para asistir o reportar el avance de algunas tareas. |

**Evidencia:** notas de la reunión del 19 de octubre.

## Daily 2.3 — 20 de octubre de 2026

| Pregunta | Resumen |
|---|---|
| ¿Qué se reportó? | Se reorganizaron ramas y commits para corregir problemas de integración. Se informó la creación de espacios de documentación para BDD, diseño, sprints y la bitácora. También se reportaron pruebas, controlador y servicio de HU-11 listos para subir a un Pull Request. |
| ¿Qué sigue? | Integrar el Pull Request de refactorización, completar documentación de diseño y de pruebas TDD, y publicar los cambios pendientes en `develop`. |
| ¿Qué impedimentos hubo? | Persistían tareas documentales y de diseño sin cerrar; la documentación TDD aún no estaba preparada según el reporte de la reunión. |

**Evidencia:** transcripción y notas de la reunión del 20 de octubre.

## Daily 2.4 — 22 de octubre de 2026

| Pregunta | Resumen |
|---|---|
| ¿Qué se reportó? | Se actualizaron responsables y estado: CI y su documentación; políticas Kanban; corrección de diagramas de secuencia y UML; JaCoCo; comparación IEEE para HU-01/HU-11 y matriz de trazabilidad. |
| ¿Qué sigue? | Completar correcciones de diagramas y documentación, y subir a `develop` los Pull Requests que aún estaban pendientes. |
| ¿Qué impedimentos hubo? | Faltaban correcciones de diagramas y completar algunos documentos; la integración de cambios todavía dependía de Pull Requests. |

**Evidencia:** notas de la reunión del 22 de octubre.

## Actualización técnica posterior — 4 y 5 de noviembre de 2026

El `pom.xml` y el workflow de CI ya incluyen el gate global de JaCoCo para instrucciones y ramas, con mínimo de 60 %, además de la ejecución de Maven, pruebas y Checkstyle. En la ejecución local compartida, Maven terminó con `BUILD SUCCESS` y el informe mostró 95 % de instrucciones y 100 % de ramas. La prueba intencional de fallo de CI quedó como siguiente actividad y no se registra aquí como ejecutada.

## Seguimiento técnico posterior — 6 al 16 de noviembre de 2026

> **Reconstrucción documental:** no hay transcripciones ni notas de Daily para estas fechas. Las filas se basan en el historial de `develop` (commits y Pull Requests, con autor y fecha) y, para el 16 de noviembre, en la ejecución local de Maven compartida por el integrante. No se atribuyen intervenciones ni se confirma asistencia.

| Fecha | Actividad verificable | Evidencia |
|---|---|---|
| 6–8 nov | Nicolle corrigió archivos y el contexto de pruebas, alineó los nombres de columnas con PostgreSQL, agregó manejo de excepciones por clave incorrecta y pruebas de la clase `Producto` y de login/JWT. | Commits `c1663e9`, `641836b`, `8b51df5`, `e1a281e`, `6560f73`. |
| 9–10 nov | Se integró el PR #122 (HU-02). Nicolle agregó la validación de cantidades y actualizó los diagramas ER y MER. | PR #122; commits `c06a87a`, `b110b8b`. |
| 11 nov | Se integraron los PR #125, #126 y #127 (HU-02 y documentación). Nicolle desarrolló la lógica y el control para actualizar productos y lotes, sus excepciones con códigos HTTP, una consulta del estado más reciente del lote y pruebas unitarias de la actualización. | PR #125, #126, #127; commits `a3fefb5`, `d52cca6`, `ce5d2a8`, `b3c81b5`, `b7ea787`, `98c9adb`. |
| 12 nov | Se integró el PR #128 con las pruebas BDD de HU-02 (pasos, escenarios, fábrica de categorías y documentación; commits de Ethan) y el PR #129 (HU-13). El PR #131 se integró y fue revertido mediante el PR #132; después el PR #133 integró HU-13 en `develop`, con ajustes de Nicolle al YAML (variables de entorno), al mapeo `unique` y al SQL. | PR #128, #129, #131, #132, #133. El historial no documenta el motivo de la reversión. |
| 16 nov | En la rama `feature/HU-13-test-BDD` se escribieron las pruebas BDD de HU-13 (control de inventario): 22 casos ejecutables más 1 escenario `@pendiente`, y se actualizó `docs/bdd/bdd-doc.md`. La ejecución local de `RunCucumberTest` terminó con 41 escenarios y 276 pasos aprobados, 1 escenario omitido (`@pendiente`) y `BUILD SUCCESS`. | `controlInventarioBDD.feature`, `ControlInventarioSteps.java`, `bdd-doc.md`; salida de Maven compartida. El commit y el Pull Request quedan pendientes de registrar. |

**Alcance de los escenarios de HU-13:** reducir, agotar y reabastecer un lote; cantidades en los límites permitidos; rechazos por cantidad mayor que la producida, cantidad negativa, campos no editables, solicitud vacía y fecha de cosecha futura; y control de acceso (401 sin sesión o con token inválido, 403 para otro agricultor o un comprador, 404 para producto o lote inexistente o de otro producto). Cada escenario verifica el código HTTP, el estado del lote y su trazabilidad.

### Decisiones y pendientes

| # | Tema | Estado |
|---|---|---|
| 1 | El criterio de aceptación de HU-13 pide que el cliente vea la nueva cantidad, pero no existe un endpoint `GET` para consultar productos y lotes (HU-04 y HU-15 solo definen filtros sobre un listado que ninguna historia crea). | El escenario queda con el tag `@pendiente`, excluido de la ejecución. Se evaluó crear un `GET /api/v1/productos/{idProducto}` mínimo y se decidió no hacerlo por ahora; falta confirmarlo con el equipo. |
| 2 | El conflicto de versiones (`CONFLICTO_CONCURRENCIA`) no está cubierto en los escenarios BDD porque es difícil de reproducir de forma estable con `MockMvc`. | Queda fuera del BDD. `LoteProduccionConcurrenciaTest` solo comprueba que el lote tenga campo de versión; el rechazo por conflicto no se ejercita de extremo a extremo. |
| 3 | Commit y Pull Request de `feature/HU-13-test-BDD` hacia `develop`. | Pendiente. |

### Impedimentos del 16 de noviembre

| # | Impedimento | Cómo se resolvió |
|---|---|---|
| 1 | La rama `feature/HU-13-test-BDD` estaba desactualizada: no tenía los pasos de HU-02 que HU-13 reutiliza (`que existe la categoría de producto`), los 22 escenarios fallaron como no definidos, el escenario `@pendiente` se ejecutó y el pre-commit de Husky bloqueó el commit. | Se integró `develop` en la rama (`git pull origin develop`). |
| 2 | Conflicto en `docs/bdd/bdd-doc.md` al recuperar los cambios guardados con `git stash pop`; la versión resultante había perdido la introducción y la sección «Referencias del repositorio». | Se restauró la versión de `develop` y se le aplicó encima el parche de HU-13; el diff contra `origin/develop` quedó con solo dos líneas reemplazadas. |

### Seguimiento diario (17 al 30 de noviembre)

| Fecha | Avances y temas tratados | Próximos pasos / acuerdos | Impedimentos |
|---|---|---|---|
| **17 nov** | Inicio del bloque de las HU 18–20 (compras, carrito y catálogo) según 17 de noviembre de 2026.docx. | Continuar con el desarrollo y seguimiento de las historias de usuario asignadas. | — |
| **18 nov** | No hay transcripción de reunión registrada. | — | — |
| **19 nov** | No hay transcripción de reunión registrada. | — | — |
| **20 nov** | Sesión de seguimiento del equipo con debate sobre la numeración del sprint (si el cierre corresponde al sprint 4, 5 o 7). | Alinear la numeración de sprints y continuar con el avance de las tareas del equipo. | Falta claridad/consenso sobre la numeración exacta del sprint en curso. |
| **21 nov** | No hay transcripción de reunión registrada. | — | — |
| **22 nov** | No hay transcripción de reunión registrada. | — | — |
| **23 nov** | Revisión de avances y discusiones sobre reutilización y trazabilidad del trabajo. | Dar seguimiento a las tareas asignadas y resolver puntos de reutilización/trazabilidad. | Entrada con encabezado «incorrecto» al inicio, fragmentos sin contexto completo, sin fechas formales de entrega ni decisiones cerradas sobre reutilización/trazabilidad. |
| **24 nov** | No hubo reunión. | — | — |
| **25 nov** | No hubo reunión. | — | — |
| **26 nov** | No hubo reunión. | — | — |
| **27 nov** | Ethan reportó inicio del frontend, dependencias instaladas, imágenes listas, trabajo en autenticaciones y configuración de la página main de React. | Pendiente que Julián confirme por WhatsApp sus tareas y pruebas para que Ethan continúe con las suyas; evaluar más adelante separar/clarificar visualmente la estructura entre backend y frontend. | Dependencia de confirmación de avance de Julián para continuar el flujo de trabajo. |
| **28 nov** | No hubo reunión (fin de semana; no se realizan daily scrum los fines de semana). | — | — |
| **29 nov** | No hubo reunión (fin de semana; no se realizan daily scrum los fines de semana). | — | — |
| **30 nov** | Sí hubo reunión. Lo único que se habló y revisó fueron los avances en el frontend (interfaz de inicio/catálogo de AgroValle Connect, categorías de productos, precios de referencia en el Valle del Cauca, filtros de cosecha, tarjetas de oferta/producto y banners). | Continuar con los ajustes y vistas pendientes del frontend. | — |

#### Observaciones sobre información incompleta o contradictoria
- **Numeración de sprints y fechas:** el archivo 17 de noviembre de 2026.docx denomina «Sprint 3» al bloque de las HU 18–20 (compras, carrito y catálogo) a partir del 17 de noviembre, mientras que en la bitácora del repositorio los artefactos sprint3-review.md y sprint3-retrospective.md se integraron a develop mediante el PR #208 el 30 de noviembre. Asimismo, el 20 de noviembre los participantes debaten si el cierre corresponde al sprint 4, 5 o 7.
- **Registro y trazabilidad incompletos:** los días 18, 19, 21, 22, 24, 25 y 26 de noviembre no tienen transcripción de reunión registrada, y los días 28 y 29 corresponden a fin de semana sin daily scrum. Además, la entrada del 23 de noviembre de 2026 incluye el encabezado «incorrecto» al inicio y fragmentos sin contexto completo; tampoco se especifican fechas formales de entrega para las tareas asignadas ni se registran decisiones cerradas sobre la reutilización/trazabilidad discutida el 23 de noviembre.

---

# Sprint 4 — Funcionalidad pendiente del catálogo y del inventario, release 1.3.0 (desde el 30 de noviembre de 2026)

**Sprint Goal:** completar la funcionalidad pendiente de los sprints 2 y 3: la interfaz de los filtros del catálogo (HU-04 y HU-15), el detalle de producto (complemento de HU-20) y el inventario del agricultor (complemento de HU-13). Sale como release 1.3.0. Ver `docs/sprints/4/sprint4-planning.md`.

> **Historial del objetivo:** el planning del 29 de noviembre incluía HU-07 (Pagos) y HU-16 (Cancelar pedido cliente). El 30 de noviembre HU-16 salió del sprint y el 1 de diciembre HU-07 pasó al Sprint 5 (ver el último acuerdo de la tabla).
>
> **Fuente:** los cambios de alcance de este sprint se acordaron en los daily scrums y en los mensajes del grupo del equipo. Cada acuerdo quedó reflejado en el planning del Sprint 4 (o del Sprint 5, en el caso de HU-07), que indica la tarea o la observación correspondiente.

## Acuerdos del equipo durante el Sprint 4

| Fecha | Acuerdo | Motivo | Dónde quedó en el planning |
|---|---|---|---|
| 30 nov | Quitar HU-16 (Cancelar pedido cliente) del sprint y agregar HU-04 (Filtro de categoría) y HU-15 (Filtro por municipio). | El filtro por categoría, y también el de municipio, depende de HU-20: `GET /api/v1/catalogo` ya recibe esos filtros y faltaba la interfaz. HU-16 iba a pasar al Sprint 5 porque depende del refactor por pedido de HU-07 (T-07.6); el 1 de diciembre se decidió dejarla en el backlog. | Nota de modificación del alcance, HU-04, HU-15 y O-7 (hoy en el planning del Sprint 5). |
| 30 nov | HU-04 y HU-15 no tienen tareas de backend nuevas. | Los filtros y sus pruebas ya existen desde HU-20 (T-20.4, V-20.10 y el escenario BDD «Filtrar el catálogo»). | «Tareas de backend» de HU-04 y HU-15. |
| 30 nov | En el registro, el municipio se escoge de una lista cerrada de los 42 municipios del Valle, y el filtro del inicio usa la misma lista. | El catálogo compara el municipio por nombre exacto: «Jamundi» no coincide con «Jamundí». Los registros actuales son de prueba y se van a eliminar, así que no se corrige el backend. | T-15.1 a T-15.3. |
| 30 nov | El filtro «Fechas de cosecha» del diseño se muestra deshabilitado con el aviso «Próximamente». | El catálogo no recibe ni devuelve la fecha de cosecha, y el sprint de backend de ese filtro todavía no se ha hecho. | T-15.5 y O-8. |
| 30 nov | La paginación del inicio se muestra solo cuando hay más de una página. | Con una sola página, las flechas no tienen ninguna función. | T-04.8. |
| 30 nov | La barra «Filtros:» se despliega con un clic y muestra cuántos filtros están en uso cuando está cerrada. | Pedido del equipo para que el inicio quede más limpio. | T-15.4. |
| 1 dic | En el menú lateral del agricultor, «Transporte» pasa a llamarse «Pedidos». | Ajuste de nombre pedido por el equipo; todavía no lleva a ninguna página. | O-11. |
| 1 dic | Crear `GET /api/v1/catalogo/{idProducto}` y la página de detalle de producto del diseño de Canva, como complemento de HU-20. | Al hacer clic en una tarjeta del inicio debe abrirse el detalle, y no existía un endpoint para consultar un solo producto. No requiere cambios en la base de datos. | Sección «Detalle de producto» (T-20.12 a T-20.21, V-20.14 a V-20.20) y O-10. |
| 1 dic | Crear `GET /api/v1/productos/mios` y la página «Inventario» del diseño, donde el agricultor ve solo los productos que publicó, como complemento de HU-13. | No existía un endpoint para listar los productos del agricultor: el catálogo muestra los de todos y oculta los agotados. No requiere cambios en la base de datos. | Sección «Inventario del agricultor» (T-13.11 a T-13.23, V-13.1 a V-13.9) y O-12. |
| 1 dic | En el inventario, el backend incluye los productos agotados con cantidad 0 y el frontend les pone la etiqueta «Agotado» en lugar del stock. | El agricultor debe ver todo lo que publicó para saber qué reabastecer. | V-13.4 y T-13.21. |
| 1 dic | El botón «Editar» del inventario queda deshabilitado con «Próximamente», y el filtro «Fechas de cosecha» igual que en el inicio. | Falta el diseño de la pantalla de edición y un endpoint que liste los lotes de un producto; el filtro de fechas sigue pendiente de backend. | T-13.21, O-8 y O-12. |
| 1 dic | **Reorganizar el sprint:** el Sprint 4 se dedica solo a la funcionalidad pendiente de los sprints 2 y 3 (HU-04, HU-15, detalle de producto e inventario del agricultor), que sale como **release 1.3.0**. HU-07 (Pagos) pasa al Sprint 5, junto con sus tareas que corrigen HU-19 (T-07.1, T-07.2, T-07.9 y T-07.14), marcadas como «Pendiente de HU-19». HU-16 vuelve al backlog. | El sprint no debía quedar lleno de trabajo de sprints anteriores por encima de la velocidad (15 puntos). Lo pendiente ya está hecho y se publica primero; las historias nuevas empiezan limpias en el Sprint 5. La versión es 1.3.0 y no 1.2.1 porque, según el versionado semántico, la entrega agrega funcionalidad nueva y no solo corrige errores. | Nota «Reorganización del sprint» y sección «Release 1.3.0» del planning del Sprint 4; planning del Sprint 5 (HU-07, O-1 a O-7). |
| 1 dic | Crear un **entorno de producción** separado de staging (proyecto propio de Supabase, backend y frontend en Render) y gestionar el esquema con **Flyway**: `schema.sql` pasa a ser la migración V1 y las 7 categorías la V2. | La entrega del tercer corte exige Flyway, `cd.yml`, el tag `v3.0.0-final` y producción respondiendo `200`. La base de Supabase actual es solo de pruebas, y una base de producción nueva habría arrancado vacía porque `schema.sql` no lo ejecutaba nadie. No cambia ninguna tabla. | Sección «Entorno de producción y Flyway» (T-INF.1 a T-INF.7, V-INF.1 a V-INF.4) y O-13 del planning del Sprint 4; nota en los supuestos del planning del Sprint 5. |

### Decisiones y pendientes

| # | Tema | Estado |
|---|---|---|
| 1 | El detalle de producto y el inventario del agricultor entraron después del planning y no tienen estimación. | Pendiente: estimarlos en la revisión del sprint (O-10 y O-12). |
| 2 | El diseño del detalle muestra la foto del agricultor, pero la base de datos no guarda foto de perfil. | Se usa la imagen por defecto. Una foto real necesita una columna nueva en `usuario`; queda para otro sprint (O-10). |
| 3 | El logo del diseño no tiene fondo, y el disponible en el proyecto (`logo-verde.webp`) tiene fondo verde. | Resuelto el 1 de diciembre: primero se probó el imagotipo en SVG (`logo-imagotipo.svg`), pero traía solo la canasta, sin el texto. El equipo compartió después `logo-agrovalle.png`, con la canasta y el texto «AgroValle Connect» y fondo transparente, que es el que quedó en el detalle. |
| 4 | Revisión visual del detalle de producto: las letras se veían demasiado grandes. | Acordado por mensajes el 1 de diciembre: se redujeron las letras (precio, stock, títulos, información y agricultor) y se ajustaron las tarjetas de información y del agricultor (ancho, márgenes y foto) (T-20.19). |
| 5 | En la misma revisión, «Información general» y la tarjeta del agricultor quedaban muy abajo: el logo, más alto que el precio y el stock, las empujaba. | Acordado por mensajes el 1 de diciembre: se redujo el espacio antes de la sección y el logo ocupa el espacio libre a su derecha, sin taparla (T-20.19). |

### Impedimentos del 1 de diciembre

| # | Impedimento | Cómo se resolvió |
|---|---|---|
| 1 | Al probar el detalle de producto en local, todos los productos mostraban «Este producto ya no está disponible». El backend que estaba corriendo se había iniciado antes de agregar `GET /api/v1/catalogo/{idProducto}`, así que respondía `404` porque la ruta no existía, y la página tomaba cualquier `404` como producto agotado. | Se acordó por mensajes reiniciar el backend después de cada cambio en el servidor. Además, la página ahora muestra «no disponible» solo con el código `PRODUCTO_NO_ENCONTRADO`; cualquier otro `404` se muestra como error de carga con «Reintentar» (T-20.20). |
| 2 | Al pasar de «Inicio» a «Inventario», el ícono de la casa seguía verde y el de la caja seguía blanco. Los íconos del menú eran imágenes con el color fijo en el archivo: `home.svg` se exportó en verde (con el aspecto de activo) y los demás en blanco. | Se acordó por mensajes pintar los íconos con el color del texto del enlace (el SVG se usa como máscara CSS): quedan blancos si la opción está inactiva y verdes si está activa, sin cambiar los archivos SVG (T-13.18). |

---

# Sprint 5 — Pagos contraentrega y frontend pendiente (desde el 2 de diciembre de 2026)

**Sprint Goal:** registrar el pago de los pedidos con pago contraentrega (HU-07) y completar la interfaz de las historias cuyo backend ya existe (HU-02, HU-13, HU-18, HU-19 y HU-20). Ver `docs/sprints/5/sprint5-planning.md`.

## Acuerdos del equipo durante el Sprint 5

| Fecha | Acuerdo | Motivo | Dónde quedó en el planning |
|---|---|---|---|
| 2 dic | Completar en este sprint el frontend pendiente cuyo backend ya existe, en tres fases: (1) agricultor, publicar producto y luego editar producto y lotes; (2) comprador, inicio con filtros, carrito y datos y confirmación del pedido; (3) agricultor, pedidos recibidos. | Al comparar el documento de diseño con la release 1.3.1, siete pantallas del diseño no existían en el frontend aunque sus endpoints ya estaban hechos. | Nota «Modificación del alcance», sección 3 (T-02.11 a T-02.16, T-13.24 a T-13.29, T-20.22 a T-20.24, T-18.14 a T-18.17, T-19.19 a T-19.25) y O-14. |
| 2 dic | Cada funcionalidad se trabaja en su propia rama, se prueba primero contra la base de datos de staging y después pasa a producción. Las fases avanzan solo con la aprobación del equipo. Las tareas se publican en el GitHub Project como sub-issues de su HU. | Evitar acumular todo en una rama y no llevar a producción algo que no se probó. | Sección 3, «Forma de trabajo». |
| 2 dic | Los ajustes de backend que necesiten las pantallas se hacen dentro de la HU correspondiente: listar los lotes de un producto (T-13.24) y agregar los datos del comprador y el detalle a los pedidos recibidos (T-19.22). Ninguno cambia tablas. | Sin el listado de lotes no se puede construir la edición del diseño, y la pantalla de pedidos del diseño muestra datos del comprador que la respuesta actual no trae. | T-13.24, T-19.22. |
| 2 dic | Quedan por decidir la carga de la imagen del producto y los datos de facturación del pedido. Los elementos del diseño sin backend (calificaciones, cupón, ofertas, estadísticas y configuraciones) no se construyen en este sprint. | El backend recibe la imagen como texto, sin endpoint para subir archivos, y el pedido solo guarda la dirección de entrega. | O-15, O-16 y O-17. |
| 2 dic | El aviso de «Datos y pago» usa el plazo de cancelación configurado en el backend (7 días con HU-07) y no los 3 días del diseño. | El diseño y el planning de HU-07 no coincidían. | O-18. |
| 2 dic | **Imagen del producto (O-15): opción (b).** El archivo se sube a Supabase Storage y la base de datos guarda su URL. Se consultó la alternativa de guardar las imágenes con Docker y se descartó: en Render el disco del contenedor es temporal y se borra en cada despliegue o reinicio, así que las URL quedarían rotas. | Para no afectar producción, el cambio es aditivo: un endpoint nuevo, sin migración. Las credenciales están solo en Render, el backend arranca aunque falten y se prueba primero en staging con su propio bucket. | T-02.15, T-02.16 y O-15. |
| 2 dic | **Datos de facturación (O-16): opción (a).** Nombre, documento, correo y teléfono se toman de la cuenta del comprador; la dirección, el código postal y las indicaciones se envían en `direccionEntrega`. | No cambia la base de datos, y esos datos ya existen desde el registro. | T-19.19 y O-16. |
| 2 dic | **Funcionalidades sin backend (O-17):** sí aparecen en la pantalla, deshabilitadas y con «Próximamente» al pasar el mouse, igual que el filtro de fechas de cosecha. La calificación se muestra con estrellas grises, y las opciones del menú sin página no llevan a ningún lado. | Que la interfaz se parezca al diseño sin prometer funciones que todavía no existen. | Sección 3 («Forma de trabajo»), T-20.22, T-20.23, T-18.16 y O-17. |
| 2 dic | **Plazo de cancelación (O-18): 3 días** en lugar de 7. Reemplaza el acuerdo anterior de usar 7 días. | Los envíos en el Valle del Cauca no suelen tardar más de 2 días; el tercer día es margen para retrasos. | Supuestos de HU-07, T-07.9, V-07.11, T-19.19 y O-18. |
| 2 dic | Crear `GET /api/v1/productos/mios/{idProducto}` (lotes del producto) y, en los pedidos recibidos, agregar los datos del comprador y `GET /api/v1/pedidos/recibidos/{idPedido}`. | Aprobados por el equipo: sin ellos no se pueden hacer la edición de lotes ni el detalle de pedidos del diseño. | T-13.24 y T-19.22. |
| 2 dic | Las tarjetas del catálogo y del inventario muestran el nombre y el tipo del producto juntos («Maíz dulce»), como en el diseño; antes solo mostraban el nombre. El aviso «producto publicado» del inventario se cierra solo a los 2,5 segundos. La ubicación de la tarjeta sigue siendo el municipio del agricultor, no la ubicación del lote. | Revisión del formulario de publicación en local: un producto con tipo «dulce» y lote en Palmira se veía en la tarjeta como «maiz» y «Cali». El municipio es el del registro del agricultor y es el mismo que usa el filtro por municipio (HU-15). | T-02.11 y T-02.13. |
| 3 dic | El inicio del comprador sigue el diseño de Canva: saludo «Hey …!» en la barra superior, franja de ofertas, banners, categorías, filtros sin fechas de cosecha y tarjetas con precio, nombre, calificación y botón del carrito. El botón del carrito de la tarjeta se conecta en T-18.14 (agrega 1 unidad); mientras tanto, igual que la calificación y la franja de ofertas, muestra «Próximamente». | Revisión del inicio del comprador contra el diseño. La franja de ofertas no promete un descuento concreto porque todavía no existen ofertas (O-17). Los banners propios del comprador se agregan cuando estén las imágenes del diseño; mientras tanto se usan dos banners existentes que sirven para los dos roles. | T-20.22, T-20.23 y T-18.14. |
| 3 dic | El carrito del comprador (HU-18): el botón del carrito de la tarjeta agrega 1 unidad, el detalle del producto permite elegir la cantidad y «Mi carrito» muestra los productos con su cantidad editable, «Limpiar carrito» y el resumen con los totales del backend. El menú muestra cuántos productos hay en el carrito. Cada producto del carrito trae ahora `tipoProducto` desde el backend. | El diseño muestra «Maíz dulce» en el carrito igual que en las tarjetas, y la respuesta del carrito solo traía el nombre. Es un campo nuevo en la respuesta, sin cambios en la base de datos. «Continuar pedido» muestra «Próximamente» hasta que exista la página de datos y confirmación (T-19.19). | T-18.14, T-18.15 y T-18.16. |
| 3 dic | Publicar la **release 1.4.0** con lo terminado (publicar y editar producto, inicio del comprador y carrito) en lugar de esperar al final del sprint. La confirmación del pedido y los pedidos del agricultor quedan para la siguiente release. | Llevar a producción las funciones ya probadas en staging. En producción el comprador puede armar su carrito, pero «Continuar pedido» muestra «Próximamente» hasta T-19.19. | Nota «Release 1.4.0» en el orden de ejecución del planning del Sprint 5. |
