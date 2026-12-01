# Sprint 3 Retrospective – AgroValle Connect

**Proyecto:** AgroValle Connect  
**Sprint:** Sprint 3  
**Fecha de cierre:** 29 de noviembre de 2026  
**Equipo:** Ethan Alejandro Mezu Quizaboni, Julián David Peña Chocue, Bairon Palacios Urrutia, Nicolle Mera Gomez  

---

## 1. Resumen general del Sprint

El equipo completó las tres historias de usuario comprometidas (**HU-18**, **HU-19** y **HU-20**), cerrando todo el flujo transaccional de compra en el backend y resolviendo los escenarios críticos de concurrencia y trazabilidad de inventario.

---

## 2. ¿Qué salió bien? (Keep)

- **Diseño técnico previo detallado:** contar con los supuestos, validaciones y reglas de concurrencia definidos en `sprint3-planning.md` evitó retrabajos en el esquema de base de datos y en los códigos de error HTTP.
- **Reutilización de consultas y componentes:** la consulta compartida de stock disponible (`HU-18`) y la extracción de `registrarTrazabilidad` facilitaron la implementación limpia de `HU-19` y `HU-20` sin problemas de consultas N+1.
- **Cobertura BDD completa de extremo a extremo:** los escenarios Gherkin permitieron validar reglas complejas como pedidos divididos por agricultor, doble clic, agotamiento automático de lotes y actualización inmediata del catálogo.
- **Control estricto de calidad:** los hooks de Husky (`commitlint` y `pre-commit`), Checkstyle y JaCoCo mantuvieron la consistencia del código y los mensajes de commit antes de integrar a `develop`.

---

## 3. ¿Qué se puede mejorar? (Problem)

- **Sincronización de ramas y documentación durante el cierre:** en la recta final del sprint se acumularon entregables documentales (Sprint de Diseño, Sprint Review, Retrospective y actualización de bitácora) en paralelo con el cierre de código y pruebas BDD.
- **Registro continuo de Daily Scrums:** algunos avances técnicos y ejecuciones locales de pruebas se registraron de forma retrospectiva a partir de commits y logs en lugar de documentarse diariamente.
- **Codificación de caracteres en consola Windows/PowerShell:** al ejecutar las pruebas BDD en PowerShell, los acentos en la salida de consola muestran caracteres extendidos (`UTF-8` vs `CP1252`), dificultando ligeramente la lectura rápida de los logs.

---

## 4. Acciones de mejora para el siguiente Sprint (Try)

| # | Acción concreta | Responsable | Criterio de seguimiento |
| :--- | :--- | :--- | :--- |
| **1** | Crear los archivos de documentación del sprint (`review` y `retrospective`) y actualizar `bitacora-daily-scrum.md` conforme se fusiona cada PR de historia de usuario, sin esperar al último día. | Todo el equipo | Cada PR de cierre de HU incluye o actualiza su evidencia en la bitácora antes de pasar a `Done`. |
| **2** | Configurar la salida UTF-8 en Maven/Surefire (`-Dfile.encoding=UTF-8`) en `pom.xml` para que los escenarios Gherkin en español se lean sin caracteres corruptos en Windows. | Equipo Backend | Ejecución de `mvn test` muestra tildes y `ñ` correctamente en PowerShell. |
| **3** | Mantener ramas pequeñas y enfocadas por entregable (`docs/...` separadas de `feature/...`) para agilizar revisiones de Pull Request y evitar conflictos en `develop`. | Todo el equipo | Todos los PRs se revisan y fusionan contra `develop` en menos de 24 horas. |