# Registro de decisiones de arquitectura (ADR)

Cada archivo documenta una decisión técnica importante: el contexto, las opciones que se evaluaron, la decisión y sus consecuencias. Una decisión aceptada no se edita: si cambia, se escribe un ADR nuevo que la reemplaza y el anterior pasa a estado «Reemplazada».

| ADR | Decisión | Estado | Fecha |
| :--- | :--- | :--- | :--- |
| [0001](0001-imagenes-en-supabase-storage.md) | Guardar las imágenes de los productos en Supabase Storage | Aceptada | 2 dic 2026 |
| [0002](0002-subir-imagen-al-publicar.md) | Subir la imagen al publicar o guardar, no al elegirla | Aceptada | 2 dic 2026 |
| [0003](0003-datos-de-facturacion-desde-la-cuenta.md) | Tomar los datos de facturación de la cuenta del comprador | Aceptada | 2 dic 2026 |
| [0004](0004-funcionalidades-sin-backend-proximamente.md) | Mostrar las funcionalidades sin backend con «Próximamente» | Aceptada | 2 dic 2026 |
| [0005](0005-plazo-de-cancelacion-3-dias.md) | Plazo de 3 días para cancelar pedidos contraentrega sin pago | Aceptada | 2 dic 2026 |
| [0006](0006-estado-compartido-del-carrito.md) | Estado compartido del carrito en el frontend | Aceptada | 3 dic 2026 |

## Plantilla

```markdown
# ADR-XXXX: Título

**Estado:** Propuesta | Aceptada | Reemplazada por ADR-YYYY
**Fecha:** DD de mes de AAAA
**Relacionado con:** HU, tareas u observaciones del planning

## Contexto
## Opciones consideradas
## Decisión
## Consecuencias
```
