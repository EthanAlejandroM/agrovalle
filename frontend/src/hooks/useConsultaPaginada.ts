import { useCallback, useEffect, useState } from "react";
import axios from "axios";

import { parseApiError, type ApiErrorInfo } from "../services/api";
import type { PaginaRespuesta } from "../types/catalogo";

interface Resultado<T> {
    /** Consulta a la que corresponde este resultado. */
    clave: string;
    datos: PaginaRespuesta<T> | null;
    error: ApiErrorInfo | null;
}

export interface ConsultaPaginada<T> {
    /** Última página recibida; mientras llega la siguiente se sigue mostrando esta. */
    datos: PaginaRespuesta<T> | null;
    error: ApiErrorInfo | null;
    cargando: boolean;
    recargar: () => void;
}

/**
 * Consulta un endpoint paginado cada vez que cambian los parámetros (catálogo, inventario...).
 * Si los parámetros cambian antes de que llegue la respuesta, la petición anterior se cancela,
 * así una respuesta vieja nunca reemplaza a una más nueva.
 *
 * @param consulta parámetros de la consulta; se comparan por valor
 * @param consultar función del servicio; debe ser estable (por ejemplo, un método de un servicio)
 */
export function useConsultaPaginada<C extends object, T>(
    consulta: C,
    consultar: (consulta: C, signal: AbortSignal) => Promise<PaginaRespuesta<T>>
): ConsultaPaginada<T> {
    const [intento, setIntento] = useState(0);
    const [resultado, setResultado] = useState<Resultado<T> | null>(null);

    const parametros = JSON.stringify(consulta);
    const clave = `${parametros}#${intento}`;

    useEffect(() => {
        const controlador = new AbortController();

        consultar(JSON.parse(parametros) as C, controlador.signal)
            .then((datos) => setResultado({ clave, datos, error: null }))
            .catch((error: unknown) => {
                if (axios.isCancel(error)) return;
                setResultado((anterior) => ({
                    clave,
                    datos: anterior?.datos ?? null,
                    error: parseApiError(error),
                }));
            });

        return () => controlador.abort();
    }, [clave, parametros, consultar]);

    const recargar = useCallback(() => setIntento((n) => n + 1), []);

    return {
        datos: resultado?.datos ?? null,
        error: resultado?.clave === clave ? resultado.error : null,
        cargando: resultado?.clave !== clave,
        recargar,
    };
}
