# ADR-0002: Subir la imagen al publicar o guardar, no al elegirla

**Estado:** Aceptada
**Fecha:** 2 de diciembre de 2026
**Relacionado con:** HU-02 (T-02.11 a T-02.13), HU-13 (T-13.26), ADR-0001

## Contexto

Con las imágenes en Supabase Storage (ADR-0001), los formularios de publicar y de editar producto tienen que decidir en qué momento suben el archivo.

## Opciones consideradas

1. **Subir apenas el agricultor elige la imagen.** Publicar se siente más rápido, pero cada imagen elegida y luego descartada, o un formulario cancelado, deja un archivo huérfano en el bucket.
2. **Subir al presionar «Publicar» o «Guardar cambios».** Primero se sube la imagen y después se registra el producto con su URL.

## Decisión

Opción 2. El selector de imagen solo muestra una vista previa local. El archivo se sube al confirmar el formulario. Si la imagen se subió pero falla el registro del producto, al reintentar se reutiliza la URL ya subida y no se sube otra vez.

## Consecuencias

- No quedan imágenes huérfanas por formularios cancelados.
- El botón tarda un poco más y muestra el paso en curso («Subiendo imagen…», luego «Publicando…»).
- Si el registro del producto falla definitivamente después de subir la imagen, esa imagen queda en el bucket sin usarse. Es un caso raro y se acepta.
