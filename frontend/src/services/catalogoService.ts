import { apiV1 } from "./api";

import type { ConsultaCatalogo, PaginaRespuesta, ProductoCatalogo } from "../types/catalogo";

export const catalogoService = {
    /** GET /api/v1/catalogo (HU-20): productos con stock de todos los agricultores. */
    async listar(
        consulta: ConsultaCatalogo,
        signal?: AbortSignal
    ): Promise<PaginaRespuesta<ProductoCatalogo>> {
        // Los filtros vacíos no se envían: el backend los toma como "sin filtro".
        const params = Object.fromEntries(
            Object.entries(consulta).filter(([, valor]) => valor !== undefined && valor !== "")
        );
        const response = await apiV1.get<PaginaRespuesta<ProductoCatalogo>>("/catalogo", {
            params,
            signal,
        });
        return response.data;
    },

    /**
     * GET /api/v1/catalogo/{idProducto}: detalle de un producto, con los mismos datos de la tarjeta.
     * Responde 404 PRODUCTO_NO_ENCONTRADO si no existe o ya no tiene stock.
     */
    async obtener(idProducto: number, signal?: AbortSignal): Promise<ProductoCatalogo> {
        const response = await apiV1.get<ProductoCatalogo>(`/catalogo/${idProducto}`, { signal });
        return response.data;
    },
};
