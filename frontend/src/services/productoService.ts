import { apiV1 } from "./api";

import type {
    ActualizacionLote,
    ActualizacionProducto,
    ImagenSubida,
    LoteActualizado,
    ProductoRegistrado,
    RegistroProducto,
} from "../types/producto";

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

    /** PATCH /api/v1/productos/{idProducto} (HU-13): cambia el precio y/o la imagen. */
    async actualizar(idProducto: number, cambios: ActualizacionProducto): Promise<void> {
        await apiV1.patch(`/productos/${idProducto}`, cambios);
    },

    /**
     * PATCH /api/v1/productos/{idProducto}/lotes/{idLote} (HU-13). Lo que se puede cambiar depende
     * del estado del lote; la respuesta trae el estado en que queda.
     */
    async actualizarLote(
        idProducto: number,
        idLote: number,
        cambios: ActualizacionLote
    ): Promise<LoteActualizado> {
        const response = await apiV1.patch<LoteActualizado>(
            `/productos/${idProducto}/lotes/${idLote}`,
            cambios
        );
        return response.data;
    },
};
