# Diseño y estado de las pruebas TDD
 
## Propósito
 
Se describen los comportamientos que están comprobados en el código y cómo está configurada su ejecución.
 
En TDD se escribe una prueba que expresa un comportamiento esperado, se implementa lo necesario para hacerla pasar y luego se mejora el código manteniendo las pruebas verdes.
 
## Alcance
 
Se crearon **70 métodos anotados con `@Test` y 3 con `@ParameterizedTest`, distribuidos en diez clases Java**. Los tres parametrizados se ejecutan 7 veces en total (una por cada valor de entrada), todos en `CarritoServiceTest`.
 
| Área | Clases | Métodos `@Test` | Métodos `@ParameterizedTest` |
|---|---:|---:|---:|
| Registro de usuarios (HU-01 / HU-11) | 9 | 35 | 0 |
| Carrito de compras (T-18.11) | 1 | 35 | 3 |
| **Total** | **10** | **70** | **3** |
 
### Pruebas de integración del registro
 
Las clases `RegistroAgricultorTDDTest` y `RegistroCompradorTDDTest` prueban el endpoint `POST /api/v1/auth/register` con Spring Boot, `MockMvc` y H2. Recorren el flujo de controlador, servicio y repositorio; usan `@Transactional` para revertir los datos de cada prueba.
 
| Clase | Métodos | Comportamientos cubiertos |
|---|---:|---|
| `RegistroAgricultorTDDTest` | 3 | Registro exitoso con persistencia y rol `AGRICULTOR`; documento duplicado con respuesta 409 sin crear otro registro; documento con guion rechazado con 400 sin persistencia. |
| `RegistroCompradorTDDTest` | 5 | Registro exitoso con persistencia y rol `COMPRADOR`; documento duplicado; documento inválido; registro de agricultor y comprador por el mismo endpoint; rechazo del uso como comprador de un documento ya registrado por agricultor. |
 
### Pruebas del servicio de usuarios
 
`UsuarioServiceAgricultorTest`, `UsuarioServiceCompradorTest` y `UsuarioServiceTest` usan Mockito para aislar `UsuarioService` de la base de datos. En cada clase se comprueban dos casos: guardar un usuario cuando el documento no existe —con los datos, rol y fecha de registro esperados— y lanzar `DocumentoDuplicadoException` sin guardar cuando ya existe.
 
`UsuarioServiceTest` y `UsuarioServiceAgricultorTest` prueban el mismo flujo de registro de agricultor con datos y aserciones equivalentes. Por eso, sus cuatro métodos representan dos casos repetidos entre ambas clases.
 
### Pruebas del controlador de usuarios
 
Las clases usan `@WebMvcTest`, `MockMvc` y un `UsuarioService` simulado. Comprueban la respuesta HTTP y el JSON sin iniciar el repositorio real.
 
| Clase | Métodos | Comportamientos cubiertos |
|---|---:|---|
| `UsuarioControllerTest` | 8 | Solicitud válida (201); alias JSON `ubicacion_valle`; cuerpo ausente; JSON vacío con los ocho campos obligatorios faltantes; documento inválido; nombre vacío; rol desconocido; documento duplicado (409). |
| `UsuarioControllerAgricultorTest` | 8 | Comprueba los mismos ocho casos de `UsuarioControllerTest` para el registro de agricultor. Los casos son equivalentes y están duplicados en las dos clases. |
| `UsuarioControllerCompradorTest` | 4 | Registro válido como comprador (201) y rol enviado al servicio; documento duplicado (409); documento inválido; rol ausente. |
 
### Prueba del repositorio
 
`UsuarioRepositoryTest` contiene un método de contexto: comprueba que `UsuarioRepository` se cree y esté disponible en el contexto de Spring.
 
### Pruebas del servicio de carrito (T-18.11)
 
`CarritoServiceTest` prueba `CarritoService` de forma unitaria: usa `@ExtendWith(MockitoExtension.class)` con cuatro repositorios simulados (`CarritoRepository`, `ProductoRepository`, `LoteProduccionRepository` y `UsuarioRepository`) inyectados con `@InjectMocks`. **No levanta el contexto de Spring ni usa H2.** Los casos están agrupados en clases `@Nested`, una por operación, y las aserciones sobre dinero comparan con `compareTo` para no depender de la escala del `BigDecimal`.
 
| Grupo (`@Nested`) | `@Test` | `@ParameterizedTest` | Comportamientos cubiertos |
|---|---:|---:|---|
| `Agregar` | 10 | 2 | Crea el carrito si el comprador no tiene uno y agrega una línea nueva a un carrito existente sin tocar las demás. Unidades continuas (`KILOGRAMO`, `LITRO`) aceptan decimales; unidades discretas (`UNIDAD`, `BULTO`) aceptan enteros y rechazan decimales con `CantidadCarritoInvalidaException`. Producto inexistente (`ProductoNoEncontradoException`), sin stock (`ProductoSinStockException`) o con cantidad mayor al stock (`StockInsuficienteException` con lo disponible). Usuario con rol `AGRICULTOR` (`RolCompradorInvalidoException`) y usuario inexistente (`CompradorNoEncontradoException`). Los choques de unicidad (`DataIntegrityViolationException`) y de `@Version` terminan en `CarritoConcurrenteException`. |
| `Sumar` | 3 | 0 | Agregar un producto que ya está en el carrito suma la cantidad y no duplica la línea; una suma igual al stock es válida (límite); una suma que lo supera lanza `StockInsuficienteException`, no guarda y deja la cantidad original. |
| `Modificar` | 6 | 1 | Reemplaza la cantidad (no la suma) y actualiza la fecha del carrito; cantidad igual al stock válida (límite). Rechaza cantidad 0 o negativa (el mensaje indica usar `DELETE`), decimales en unidad discreta y cantidad mayor al stock. Carrito o producto inexistente lanzan `ItemCarritoNoEncontradoException`. |
| `Eliminar` | 7 | 0 | Elimina solo el producto indicado y conserva los demás; al eliminar el último el carrito queda con subtotal, IVA y total en 0.00. Producto o carrito inexistente lanzan `ItemCarritoNoEncontradoException` sin guardar. `vaciar` elimina todos los ítems y es idempotente: con carrito inexistente o ya vacío devuelve el carrito vacío sin guardar. |
| `Subtotal` | 9 | 0 | Carrito inexistente devuelve lista vacía y 0.00 con escala 2. Subtotal de cada línea = precio × cantidad, y el del carrito es la suma; el subtotal de línea se redondea a 2 decimales con `HALF_UP`; se usa el precio vigente del producto. IVA del 5 % solo para la categoría 7, con total = subtotal + IVA; el IVA del carrito es la suma de los IVA ya redondeados de cada línea. Informa `cantidadDisponible` y `stockSuficiente` por línea (incluido el límite pedido = disponible y el producto sin información de stock). El rol `AGRICULTOR` no puede consultar el carrito. |
 
Los parametrizados son: unidades continuas con decimales (2 valores), unidades discretas con decimales (2 valores) y cantidad de modificación no positiva (3 valores).
 
Las pruebas verifican también los efectos secundarios: en los casos de error se comprueba con `never()` o `verifyNoInteractions` que no se llamó a `saveAndFlush` ni a repositorios posteriores a la validación que falló. El método `mapaStock` de `LoteProduccionRepository` es un método `default` de la interfaz; en las pruebas se simula con `when(...)` o, si no se necesita, el mock devuelve un `Map` vacío.
 
## Ejecución
 
El workflow de GitHub Actions configura Temurin Java 17 y ejecuta el ciclo Maven completo:
 
```bash
mvn --batch-mode --no-transfer-progress verify
```
 
Para ejecutar solo las clases TDD/JUnit de esta ruta, sin seleccionar `RunCucumberTest`, se puede usar desde la carpeta `backend/`:
 
```bash
mvn "-Dtest=Registro*Test,UsuarioRepositoryTest,UsuarioService*Test,UsuarioController*Test,CarritoServiceTest" test
```
 
Las pruebas de integración necesitan las variables referenciadas por `backend/src/test/resources/application.yml`. En PowerShell:
 
```powershell
$env:DB_USERNAME = 'ci_user'
$env:DB_PASSWORD = 'ci_password'
mvn "-Dtest=Registro*Test,UsuarioRepositoryTest,UsuarioService*Test,UsuarioController*Test,CarritoServiceTest" test
```
 
Para ejecutar únicamente las pruebas del carrito (no requieren las variables de base de datos, porque no cargan el contexto de Spring):
 
```bash
mvn "-Dtest=CarritoServiceTest" test
```
 
El proyecto usa Surefire 3.5.4. Los resultados se generan en `backend/target/surefire-reports/`; las clases `@Nested` de `CarritoServiceTest` aparecen con nombres como `CarritoServiceTest$Agregar`. JaCoCo genera su reporte durante `verify` y el `backend/pom.xml` exige un mínimo de 60 % tanto en instrucciones como en ramas para el bundle completo. El control se ejecuta durante `verify`; `mvn test` por sí solo corre las pruebas pero no llega a ese gate. GitHub Actions publica los reportes Surefire y JaCoCo en el artefacto `ci-reports`.
 
## Archivos
 
- [pom.xml](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/pom.xml)
- [Workflow de CI](https://github.com/EthanAlejandroM/agrovalle/blob/develop/.github/workflows/ci.yml)
- [Configuración de pruebas](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/resources/application.yml)
- [CarritoServiceTest](https://github.com/EthanAlejandroM/agrovalle/blob/develop/backend/src/test/java/com/agrovalle/service/CarritoServiceTest.java)
 