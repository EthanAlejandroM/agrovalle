import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import { CATEGORIAS } from "../constants/categorias";
import type { ApiErrorInfo } from "../services/api";
import type { OrdenCatalogo } from "../types/catalogo";
import { clearToken } from "../utils/session";
import { useCatalogo } from "./useCatalogo";
import { useValorDiferido } from "./useValorDiferido";

// 12 llena filas completas con 4, 3 o 2 columnas.
const PRODUCTOS_POR_PAGINA = 12;
const ORDEN_POR_DEFECTO: OrdenCatalogo = "nombre_asc";

/** Mensaje para la persona según el error del catálogo. */
export function mensajeDeErrorCatalogo(error: ApiErrorInfo, idCategoria?: number): string {
    if (error.codigo === "CATEGORIA_NO_ENCONTRADA") {
        const nombre = CATEGORIAS.find((c) => c.idCategoria === idCategoria)?.texto;
        return `La categoría ${nombre ? `"${nombre}" ` : ""}todavía no está disponible.`;
    }
    if (error.status === 403) return "Tu cuenta no tiene permiso para ver el catálogo.";
    if (error.status === 400) return error.errores[0]?.mensaje ?? error.mensaje;
    if (error.status === 0) return error.mensaje;
    return "No pudimos cargar los productos. Inténtalo de nuevo.";
}

/**
 * Estado del catálogo del inicio (GET /api/v1/catalogo), común al agricultor y al comprador:
 * búsqueda, categoría (HU-04), municipio (HU-15), orden y página. Cada filtro nuevo vuelve a la
 * primera página, y un 401 lleva al login.
 */
export function useFiltrosCatalogo() {
    const navigate = useNavigate();

    // La página de la interfaz empieza en 1.
    const [busqueda, setBusqueda] = useState("");
    const [municipio, setMunicipio] = useState("");
    const [idCategoria, setIdCategoria] = useState<number | undefined>();
    const [orden, setOrden] = useState<OrdenCatalogo>(ORDEN_POR_DEFECTO);
    const [pagina, setPagina] = useState(1);

    // Lo que se escribe se consulta cuando la persona deja de teclear.
    // El municipio se escoge de una lista, así que se consulta de una vez.
    const texto = useValorDiferido(busqueda.trim());

    const { datos, error, cargando, recargar } = useCatalogo({
        pagina: pagina - 1,
        tamano: PRODUCTOS_POR_PAGINA,
        idCategoria,
        municipio,
        texto,
        orden,
    });

    // Si el token venció o ya no es válido, el backend responde 401: se vuelve al login.
    useEffect(() => {
        if (error?.status === 401) {
            clearToken();
            navigate("/login", { replace: true });
        }
    }, [error, navigate]);

    // Si la página actual dejó de existir (p. ej. se agotó el stock de varios productos),
    // se pasa a la última. Se ajusta durante el render, como recomienda React.
    const totalPaginas = datos?.totalPaginas ?? 0;
    if (!cargando && totalPaginas > 0 && pagina > totalPaginas) setPagina(totalPaginas);

    const hayFiltros = Boolean(busqueda.trim() || municipio || idCategoria);

    return {
        busqueda,
        municipio,
        idCategoria,
        orden,
        pagina: totalPaginas > 0 ? Math.min(pagina, totalPaginas) : pagina,
        totalPaginas,
        productos: datos?.contenido ?? null,
        cargando,
        recargar,
        mensajeError: error && error.status !== 401 ? mensajeDeErrorCatalogo(error, idCategoria) : null,
        hayFiltros,
        filtrosModificados: hayFiltros || orden !== ORDEN_POR_DEFECTO,
        cambiarBusqueda: (valor: string) => { setBusqueda(valor); setPagina(1); },
        cambiarMunicipio: (valor: string) => { setMunicipio(valor); setPagina(1); },
        cambiarCategoria: (id: number | undefined) => { setIdCategoria(id); setPagina(1); },
        cambiarOrden: (valor: OrdenCatalogo) => { setOrden(valor); setPagina(1); },
        cambiarPagina: setPagina,
        limpiarFiltros: () => {
            setBusqueda("");
            setMunicipio("");
            setIdCategoria(undefined);
            setOrden(ORDEN_POR_DEFECTO);
            setPagina(1);
        },
    };
}
