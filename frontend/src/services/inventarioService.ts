import { apiV1 } from "./api";

import type { PaginaRespuesta } from "../types/catalogo";
import type {
    ConsultaInventario,
    ProductoInventario,
    ProductoInventarioDetalle,
} from "../types/inventario";

export const inventarioService = {
    /**
     * GET /api/v1/productos/mios: todos los productos del agricultor de la sesión, con o sin stock.
     * El agricultor sale del token; un comprador recibe 403 ROL_AGRICULTOR_INVALIDO.
     */
    async listar(
        consulta: ConsultaInventario,
        signal?: AbortSignal
    ): Promise<PaginaRespuesta<ProductoInventario>> {
        // Los filtros vacíos no se envían: el backend los toma como "sin filtro".
        const params = Object.fromEntries(
            Object.entries(consulta).filter(([, valor]) => valor !== undefined && valor !== "")
        );
        const response = await apiV1.get<PaginaRespuesta<ProductoInventario>>("/productos/mios", {
            params,
            signal,
        });
        return response.data;
    },

    /**
     * GET /api/v1/productos/mios/{idProducto} (T-13.24): uno de los productos del agricultor con
     * todos sus lotes y el estado de cada uno. Otro agricultor recibe 403 y un id inexistente 404.
     */
    async detalle(idProducto: number, signal?: AbortSignal): Promise<ProductoInventarioDetalle> {
        const response = await apiV1.get<ProductoInventarioDetalle>(`/productos/mios/${idProducto}`, {
            signal,
        });
        return response.data;
    },
};
