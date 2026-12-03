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
    /** Sube la imagen a Supabase Storage y devuelve su URL pública. */
    async subirImagen(archivo: File): Promise<string> {
        const datos = new FormData();
        datos.append("imagen", archivo);
        // Sin forzar el tipo, axios enviaría el FormData como JSON.
        const response = await apiV1.post<ImagenSubida>("/productos/imagenes", datos, {
            headers: { "Content-Type": "multipart/form-data" },
        });
        return response.data.url;
    },

    async publicar(producto: RegistroProducto): Promise<ProductoRegistrado> {
        const response = await apiV1.post<ProductoRegistrado>("/productos", producto);
        return response.data;
    },

    async actualizar(idProducto: number, cambios: ActualizacionProducto): Promise<void> {
        await apiV1.patch(`/productos/${idProducto}`, cambios);
    },

    /** Lo que se puede cambiar depende del estado del lote. */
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
