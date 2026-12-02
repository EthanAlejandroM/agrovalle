import { inventarioService } from "../services/inventarioService";
import type { ConsultaInventario, ProductoInventario } from "../types/inventario";
import { useConsultaPaginada, type ConsultaPaginada } from "./useConsultaPaginada";

/** Consulta GET /api/v1/productos/mios cada vez que cambian los filtros (cancela la petición anterior). */
export function useInventario(consulta: ConsultaInventario): ConsultaPaginada<ProductoInventario> {
    const { pagina, tamano, idCategoria, texto, orden } = consulta;
    return useConsultaPaginada({ pagina, tamano, idCategoria, texto, orden }, inventarioService.listar);
}
