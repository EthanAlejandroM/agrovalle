import { catalogoService } from "../services/catalogoService";
import type { ConsultaCatalogo, ProductoCatalogo } from "../types/catalogo";
import { useConsultaPaginada, type ConsultaPaginada } from "./useConsultaPaginada";

/**
 * Consulta GET /api/v1/catalogo cada vez que cambian los filtros.
 * Si los filtros cambian antes de que llegue la respuesta, la petición anterior se cancela,
 * así una respuesta vieja nunca reemplaza a una más nueva.
 */
export function useCatalogo(consulta: ConsultaCatalogo): ConsultaPaginada<ProductoCatalogo> {
    const { pagina, tamano, idCategoria, municipio, texto, orden } = consulta;
    return useConsultaPaginada(
        { pagina, tamano, idCategoria, municipio, texto, orden },
        catalogoService.listar
    );
}
