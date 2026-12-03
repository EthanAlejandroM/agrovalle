import { apiV1 } from "./api";

import type { ImagenSubida, ProductoRegistrado, RegistroProducto } from "../types/producto";

export const productoService = {
    /**
     * POST /api/v1/productos/imagenes (T-02.15): sube la imagen a Supabase Storage y devuelve su URL.
     * Solo agricultores; JPG, PNG o WEBP de máximo 5 MB.
     */
    async subirImagen(archivo: File): Promise<string> {
        const datos = new FormData();
        datos.append("imagen", archivo);
        // apiV1 envía JSON por defecto; con multipart el navegador agrega el "boundary" solo.
        const response = await apiV1.post<ImagenSubida>("/productos/imagenes", datos, {
            headers: { "Content-Type": "multipart/form-data" },
        });
        return response.data.url;
    },

    /** POST /api/v1/productos (HU-02): registra el producto con su primer lote, que nace DISPONIBLE. */
    async publicar(producto: RegistroProducto): Promise<ProductoRegistrado> {
        const response = await apiV1.post<ProductoRegistrado>("/productos", producto);
        return response.data;
    },
};
