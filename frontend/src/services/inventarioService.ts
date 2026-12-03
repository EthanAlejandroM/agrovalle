import { apiV1 } from "./api";

import type { PaginaRespuesta } from "../types/catalogo";
import type {
    ConsultaInventario,
    ProductoInventario,
    ProductoInventarioDetalle,
} from "../types/inventario";

export const inventarioService = {
    async listar(
        consulta: ConsultaInventario,
        signal?: AbortSignal
    ): Promise<PaginaRespuesta<ProductoInventario>> {
        const params = Object.fromEntries(
            Object.entries(consulta).filter(([, valor]) => valor !== undefined && valor !== "")
        );
        const response = await apiV1.get<PaginaRespuesta<ProductoInventario>>("/productos/mios", {
            params,
            signal,
        });
        return response.data;
    },

    async detalle(idProducto: number, signal?: AbortSignal): Promise<ProductoInventarioDetalle> {
        const response = await apiV1.get<ProductoInventarioDetalle>(`/productos/mios/${idProducto}`, {
            signal,
        });
        return response.data;
    },
};
