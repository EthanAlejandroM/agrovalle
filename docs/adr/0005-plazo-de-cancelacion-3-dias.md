# ADR-0005: Plazo de 3 días para cancelar pedidos contraentrega sin pago

**Estado:** Aceptada
**Fecha:** 2 de diciembre de 2026
**Relacionado con:** HU-07 (T-07.9, V-07.11), HU-19, O-18 del planning del Sprint 5

## Contexto

Con pago contraentrega, el pedido queda `PENDIENTE` con el stock reservado hasta que el agricultor entrega y cobra. Un job cancela los pedidos que superan el plazo y devuelve su stock. Hoy el plazo es de 30 minutos (`agrovalle.pedidos.plazo-pago-minutos`), pensado para un pago en línea; con entregas físicas, todo pedido se cancelaría antes de llegar. El planning de HU-07 proponía 7 días, y el diseño de «Datos y pago» dice 3 días.

## Opciones consideradas

1. **7 días** (propuesta inicial de HU-07).
2. **3 días**, como dice el diseño.

## Decisión

3 días (72 horas). Los envíos en el Valle del Cauca no suelen tardar más de 2 días, y el tercer día queda como margen para retrasos. Se aplicará con T-07.9 (`agrovalle.pedidos.plazo-entrega-horas`, con 72 por defecto) y es el plazo que se muestra en la pantalla de confirmación del pedido.

## Consecuencias

- El stock de un pedido no pagado vuelve al catálogo a los 3 días.
- **Pendiente:** mientras T-07.9 no esté desplegada, el backend sigue cancelando a los 30 minutos. Antes de habilitar la confirmación de pedidos en producción hay que aplicar este plazo.
- Si los tiempos de entrega cambian, basta con ajustar la propiedad; no hace falta cambiar el código.
