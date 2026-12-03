# ADR-0001: Guardar las imágenes de los productos en Supabase Storage

**Estado:** Aceptada
**Fecha:** 2 de diciembre de 2026
**Relacionado con:** HU-02, T-02.15, T-02.16, O-15 del planning del Sprint 5

## Contexto

El diseño de «Publicar nuevo producto» pide subir una imagen, pero el backend recibía `imagen` como texto y no tenía forma de recibir archivos. El backend corre en Render (Docker) y la base de datos es PostgreSQL en Supabase, con un proyecto para staging y otro para producción. Había dudas sobre si el cambio podía afectar producción.

## Opciones consideradas

1. **Pedir una URL de imagen escrita a mano.** No cambia el backend, pero el agricultor tendría que subir la foto a otro sitio y copiar el enlace.
2. **Guardar el archivo dentro del contenedor Docker del backend** y guardar su ruta en la base de datos. En Render el disco del contenedor es temporal: se borra en cada despliegue o reinicio, así que las imágenes se perderían y las URL quedarían rotas. Los discos persistentes de Render son de pago.
3. **Subir el archivo a Supabase Storage** y guardar su URL pública en `producto.imagen`.

## Decisión

Opción 3. El endpoint `POST /api/v1/productos/imagenes` (solo agricultores, `multipart/form-data`) valida el archivo y lo sube a un bucket público llamado `productos`, con el nombre `{idAgricultor}/{uuid}.{ext}`. Responde con la URL pública, que luego se envía al publicar o editar el producto.

- Formatos JPG, PNG y WEBP, de máximo 5 MB. El formato se detecta por la firma del archivo, no por el nombre ni por el `Content-Type`.
- Se usa la API REST de Storage con `RestClient`, sin dependencias nuevas.
- La configuración va en las variables `SUPABASE_URL`, `SUPABASE_SERVICE_KEY` y `SUPABASE_BUCKET`, solo en Render. Cada entorno tiene su propio proyecto y bucket.

## Consecuencias

- **No cambia la base de datos:** la columna `imagen` ya existía.
- **No afecta producción si falta la configuración:** el backend arranca igual y solo la subida responde `503 ALMACENAMIENTO_NO_DISPONIBLE`. Al arrancar, el log indica si Storage quedó configurado o qué variable falta. Además, la URL se reduce a la raíz del proyecto si se pega con una ruta de más, por ejemplo `/rest/v1/`.
- Hay que crear el bucket y cargar las variables en cada entorno antes de desplegar el formulario de publicación.
- La clave de servicio da acceso total al proyecto: nunca va en el repositorio ni en GitHub.
- El plan gratuito de Supabase tiene un límite de almacenamiento, así que conviene vigilar su uso.
