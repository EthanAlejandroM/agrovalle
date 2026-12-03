# ADR-0006: Estado compartido del carrito en el frontend

**Estado:** Aceptada
**Fecha:** 3 de diciembre de 2026
**Relacionado con:** HU-18 (T-18.14 a T-18.16)

## Contexto

El carrito aparece en varios lugares a la vez: el botón de cada tarjeta del inicio, el detalle del producto, el número de productos sobre «Mi carrito» en el menú y la página «Mi carrito». Todos deben mostrar lo mismo. Todos los endpoints del carrito (`GET`, `POST`, `PUT` y `DELETE`) devuelven el carrito completo, con los totales que calcula el backend.

## Opciones consideradas

1. **Que cada pantalla consulte el carrito por su cuenta.** Más consultas, y el número del menú no cambiaría al agregar desde una tarjeta.
2. **Un Context de React** en la raíz de la aplicación.
3. **Un estado pequeño fuera de React** (`store/carritoStore.ts`), que los componentes leen con `useSyncExternalStore`.
4. **Una librería de estado** (Redux, Zustand o React Query).

## Decisión

Opción 3. El estado guarda el último carrito que devolvió el backend. Cada operación (agregar, modificar, quitar, vaciar) llama al endpoint y reemplaza el estado con la respuesta, así que todas las pantallas se actualizan sin otra consulta. El estado recuerda el token de la sesión que lo cargó: si la sesión cambia, descarta el carrito de la persona anterior. Al cerrar sesión se limpia.

Los avisos breves («Agregado al carrito») usan el mismo patrón (`store/avisosStore.ts`).

## Consecuencias

- Sin dependencias nuevas y sin envolver toda la aplicación en un proveedor.
- Los totales siempre son los del backend: el frontend no recalcula IVA ni subtotales.
- «Mi carrito» vuelve a consultar al entrar, porque el stock pudo cambiar desde la última vez.
- Si más adelante se necesita caché y sincronización para muchos recursos, conviene evaluar una librería (opción 4) y escribir un ADR que reemplace este.
