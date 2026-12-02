# Sprint 4 Retrospective – AgroValle Connect

**Proyecto:** AgroValle Connect  
**Sprint:** Sprint 4  
**Fecha de cierre:** 1 de diciembre de 2026  
**Equipo:** Ethan Alejandro Mezu Quizaboni, Julián David Peña Chocue, Bairon Palacios Urrutia, Nicolle Mera Gomez  

---

## 1. Resumen general del Sprint

El equipo completó la funcionalidad pendiente del catálogo y del inventario (**HU-04**, **HU-15** y los complementos de **HU-20** y **HU-13**), que sale como **release 1.3.0**. El backend que ya existía desde el Sprint 3 llegó por fin a la interfaz, y el sprint cerró preparando el entorno de producción con Flyway para la entrega del tercer corte.

---

## 2. ¿Qué salió bien? (Keep)

- **Aprovechar el backend existente:** como los filtros de categoría y municipio ya estaban implementados y probados en HU-20, HU-04 y HU-15 fueron solo de frontend y avanzaron rápido.
- **Reutilización de código:** el detalle de producto reutiliza la consulta del catálogo, y el inventario reutiliza la cuadrícula (`ProductGrid`), los filtros (`CatalogFilters`) y el hook genérico `useConsultaPaginada`. Así se mantuvo la misma regla de stock y el mismo comportamiento en todas las pantallas.
- **Acuerdos ágiles del equipo:** los cambios de alcance (HU-16 al backlog, HU-07 al Sprint 5, detalle e inventario como complementos) se conversaron en los daily scrums y por mensajes, y quedaron registrados en el planning y en la bitácora el mismo día.
- **Alcance ajustado a la velocidad:** dedicar el sprint a terminar lo pendiente permitió cerrar historias completas en lugar de dejar varias a medias.
- **Calidad sostenida:** los 506 tests, Checkstyle, JaCoCo y los hooks de Husky se mantuvieron en verde durante todo el sprint, también al agregar Flyway.

---

## 3. ¿Qué se puede mejorar? (Problem)

- **Trabajo agregado sin estimación:** el detalle de producto, el inventario y el entorno de producción entraron después del planning y quedaron sin estimar (O-10, O-12 y O-13).
- **Reinicio del backend durante las pruebas locales:** al probar el detalle de producto, el backend en ejecución no tenía el endpoint nuevo. El equipo lo identificó rápido y acordó reiniciar el backend después de cada cambio en el servidor.
- **Cambios del esquema aplicados a mano:** hasta este sprint, `schema.sql` y las categorías se aplicaban manualmente en Supabase. Se resolvió con Flyway, que deja cada cambio versionado en el repositorio.
- **Numeración de tareas:** las tareas del inventario empezaron con números que HU-13 ya usaba. Se ajustaron a T-13.11 a T-13.23 antes de integrar la documentación.

---

## 4. Acciones de mejora para el siguiente Sprint (Try)

| # | Acción concreta | Responsable | Criterio de seguimiento |
| :--- | :--- | :--- | :--- |
| **1** | Estimar en el daily siguiente cualquier trabajo que entre después del planning, y registrarlo en el planning con sus puntos. | Todo el equipo | Ninguna tarea del Sprint 5 queda «sin estimar» al cierre. |
| **2** | Escribir todo cambio de base de datos como una migración nueva de Flyway (`V3__...`, `V4__...`), empezando por T-07.1 y T-07.2. | Equipo Backend | Ningún cambio del esquema se aplica a mano en Supabase; staging y producción se actualizan al desplegar. |
| **3** | Antes de asignar identificadores de tareas, revisar los que ya usa la historia en los plannings anteriores. | Todo el equipo | Ningún identificador repetido en los plannings. |
| **4** | Mantener un PR por historia o complemento, como se hizo al integrar este sprint. | Todo el equipo | Cada PR del Sprint 5 contiene solo los cambios de una historia. |
