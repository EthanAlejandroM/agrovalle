# ADR-0003: Tomar los datos de facturación de la cuenta del comprador

**Estado:** Aceptada
**Fecha:** 2 de diciembre de 2026
**Relacionado con:** HU-19 (T-19.19, T-19.22), O-16 del planning del Sprint 5

## Contexto

El diseño de «Datos y confirmación de pedido» pide nombre, tipo y número de identificación, correo, teléfono, dirección, código postal y datos adicionales del lugar de envío. El backend (`POST /api/v1/pedidos`) solo recibe `direccionEntrega`. Los demás datos ya existen en la cuenta del comprador desde que se registró.

## Opciones consideradas

1. **Tomar nombre, documento, correo y teléfono de la cuenta** y enviar la dirección, el código postal y los datos adicionales juntos en `direccionEntrega`.
2. **Guardar los datos de facturación en el pedido**, con columnas o tabla nuevas y una migración de Flyway.

## Decisión

Opción 1. El comprador escribe la dirección (obligatoria), el código postal y los datos adicionales, que se envían en `direccionEntrega` con el formato `Dirección · CP: … · Indicaciones: …`, sin superar 255 caracteres. El agricultor ve los datos del comprador en su pantalla de pedidos, leídos de su cuenta (T-19.22).

## Consecuencias

- **No cambia la base de datos.**
- El comprador no tiene que volver a escribir datos que ya dio al registrarse.
- Si el comprador cambia sus datos en el futuro, los pedidos anteriores mostrarán los datos nuevos, porque no se guarda una copia por pedido.
- Para mostrar esos datos en la pantalla de confirmación hace falta un endpoint con los datos de la cuenta (por ejemplo, `GET /api/v1/usuarios/me`) o agregarlos al token. Queda pendiente de decidir al hacer T-19.19.
