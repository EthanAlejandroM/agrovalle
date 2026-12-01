# Bitácora de Daily Scrums — AgroValle Connect

**Equipo:** Ethan Alejandro Mezu Quizaboni, Julián David Peña Chocue, Bairon Palacios Urrutia, Nicolle Mera Gomez
**Periodo cubierto:** Sprint 0 (7–18 de septiembre), Sprint 1 (23–30 de septiembre) y seguimiento del Sprint de Diseño/Sprint 2 (16 de octubre–16 de noviembre de 2026)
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
### Seguimiento de reuniones — 17 al 30 de noviembre de 2026

* **Contexto:** consolidado elaborado a partir de las transcripciones del 17, 20, 23 y 27 de noviembre de 2026 y la nota del 30 de noviembre, marcando como «No hubo reunión» los días sin transcripción ni registro de reunión en el periodo. En la transcripción del 17 de noviembre se menciona el cierre de Sprint 2 y la organización/planeación del «Sprint 3» (compras/catálogo/carrito, HU 18–20), mientras que en el repositorio el cierre documental de Sprint 3 se gestionó mediante el PR #208; el documento no conserva minutas formales adicionales en algunos tramos y presenta inconsistencias en la numeración de sprints y fechas que se detallan al final.

#### Resumen día por día (17 al 30 de noviembre de 2026)

| Fecha | Avances y temas tratados | Tareas pendientes y acuerdos | Impedimentos y dificultades |
| :--- | :--- | :--- | :--- |
| **17 nov** | Se reportó el merge a `main` de trabajo pendiente del Sprint 2 y ajustes en pruebas. Se definieron las HU 18, 19 y 20 (compras, carrito de compras y visualización de catálogo/suma de lotes de productos), se ajustó el esquema/SQL y se abrió/aceptó el PR de diagramas y la rama de HU 18. Se asignaron frentes: Julián en HU 18, Nicolle en HU 19 y Ethan en HU 20, además de explicar cómo registrar tareas en GitHub Projects (`SPRINTS`). | Pendiente la configuración de CD antes de iniciar el desarrollo de las HU; Nicolle enviaría las especificaciones y cada integrante subiría sus tareas al tablero; Ethan realizaría un refactor de carpetas (`repository`, `service`, `cucumber`, `test`) y subiría su PR. | Faltaban tablas en los diagramas para persistir el carrito al cerrar sesión (se crearon 2 nuevas y se actualizó el SQL); existía duda sobre cómo se comportaría la base de datos/configuración al usar Supabase frente a `pgAdmin` y cómo mostrar/actualizar stock frente a múltiples lotes y concurrencia. |
| **18 nov** | No hubo reunión. | — | — |
| **19 nov** | No hubo reunión. | — | — |
| **20 nov** | Nicolle reportó avance en las 2 primeras tareas (bases, entidades y repositorios) y explicó el ajuste en el SQL (`detalle_compra`, campo numérico `10,2` para total) para reflejar en Supabase. Julián reportó avance en sus tareas (pendientes las tareas 5, 6 y 7 con ajustes). Se planteó asignar a Bairon la documentación (`sprint review` y `sprint retrospective`). | Completar tareas pendientes de Julián (5, 6 y 7), subir PRs y continuar con las tareas de Nicolle y Ethan (dependientes del avance de Julián); guiar a Bairon en la elaboración del review y retrospective. | Bairon reportó no haber tenido computador durante unas dos semanas (traslado a su pueblo y uso compartido con su hermana) ni haber asistido a la planeación previa; Julián tuvo inconvenientes con commits/código al subir cambios. |
| **21 nov** | No hubo reunión. | — | — |
| **22 nov** | No hubo reunión. | — | — |
| **23 nov** | Se conversó sobre cambios de trazabilidad y pruebas, y sobre la posibilidad de descomponer/reutilizar una parte en producto y en las pruebas asociadas. | Evaluar y decidir el jueves sobre los cambios de trazabilidad/descomposición en producto y pruebas; avanzar con las tareas pendientes. | Preocupación por el tiempo del sprint y el impacto de modificar producto y pruebas existentes. |
| **24 nov** | No hubo reunión. | — | — |
| **25 nov** | No hubo reunión. | — | — |
| **26 nov** | No hubo reunión. | — | — |
| **27 nov** | Ethan reportó inicio del frontend, dependencias instaladas, imágenes listas, trabajo en autenticaciones y configuración de la página `main` de React. | Pendiente que Julián confirme por WhatsApp sus tareas y pruebas para que Ethan continúe con las suyas; evaluar más adelante separar/clarificar visualmente la estructura entre backend y frontend. | Dependencia de confirmación de avance de Julián para continuar el flujo de trabajo. |
| **28 nov** | No hubo reunión. | — | — |
| **29 nov** | No hubo reunión. | — | — |
| **30 nov** | No hubo reunión. Nota breve registrada: «Avances en el fronted». | Sin detalle adicional registrado en la nota. | No consta en la nota. |

#### Observaciones sobre información incompleta o contradictoria
* **Numeración de sprints y fechas:** el archivo `17 de noviembre de 2026.docx` denomina «Sprint 3» al bloque de las HU 18–20 (compras, carrito y catálogo) a partir del 17 de noviembre, mientras que en la bitácora del repositorio los artefactos `sprint3-review.md` y `sprint3-retrospective.md` se integraron a `develop` mediante el PR #208 el 30 de noviembre. Asimismo, el 20 de noviembre los participantes debaten si el cierre corresponde al sprint 4, 5 o 7.
* **Registro y trazabilidad incompletos:** los días 18, 19, 21, 22, 24, 25, 26, 28, 29 y 30 de noviembre no tienen transcripción de reunión registrada (el 30 de noviembre solo figura una nota breve sobre el frontend); la entrada del `23 de noviembre de 2026` incluye el encabezado «incorrecto» al inicio y fragmentos sin contexto completo; no se especifican fechas formales de entrega para las tareas asignadas ni se registran decisiones cerradas sobre la reutilización/trazabilidad discutida el 23 de noviembre.