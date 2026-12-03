# ADR-0004: Mostrar las funcionalidades sin backend con «Próximamente»

**Estado:** Aceptada
**Fecha:** 2 de diciembre de 2026
**Relacionado con:** O-17 del planning del Sprint 5, T-20.22, T-20.23, T-18.16

## Contexto

Los diseños incluyen elementos que todavía no tienen backend: calificación de productos, cupón de descuento, franja de ofertas y las opciones «Ofertas», «Estadísticas», «Configuraciones» y «Mis pedidos». El equipo quiere que la interfaz se parezca al diseño sin prometer funciones que no existen.

## Opciones consideradas

1. **Ocultar esos elementos** hasta que tengan backend.
2. **Mostrarlos deshabilitados con el aviso «Próximamente»**, como ya se hacía con el filtro de fechas de cosecha.

## Decisión

Opción 2, con un solo estilo para toda la aplicación:

- El elemento se ve atenuado y no hace nada al hacer clic.
- Al pasar el mouse, o al llegar con el teclado, muestra «Próximamente». En el frontend se marca con `data-proximamente="arriba"` (globo encima) o `data-proximamente="dentro"` (aviso dentro del elemento, para el menú lateral, cuyo scroll recortaría un globo).
- Los lectores de pantalla leen «(próximamente)».
- Las calificaciones se muestran como estrellas grises, sin número.
- Los textos no prometen datos concretos. Por ejemplo, la franja de ofertas no anuncia un porcentaje de descuento que no existe.

## Consecuencias

- La interfaz coincide con el diseño y el usuario sabe qué viene.
- Cuando una función tenga backend, basta con quitar la marca y conectar la acción. Así pasó con el botón del carrito de la tarjeta en HU-18.
- Cada elemento deshabilitado necesita su propia HU en el backlog, para que no quede olvidado.
