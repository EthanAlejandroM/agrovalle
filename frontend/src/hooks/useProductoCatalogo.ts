import { useCallback, useEffect, useState } from "react";
import axios from "axios";

import { parseApiError, type ApiErrorInfo } from "../services/api";
import { catalogoService } from "../services/catalogoService";
import type { ProductoCatalogo } from "../types/catalogo";

interface Resultado {
    /** Consulta a la que corresponde este resultado. */
    clave: string;
    producto: ProductoCatalogo | null;
    error: ApiErrorInfo | null;
}

interface DetalleProducto {
    producto: ProductoCatalogo | null;
    error: ApiErrorInfo | null;
    cargando: boolean;
    recargar: () => void;
}

/**
 * Consulta GET /api/v1/catalogo/{idProducto}.
 *
 * `inicial` es el producto de la tarjeta en la que se hizo clic: se muestra de una vez mientras
 * llega la respuesta, que siempre se pide para tener el stock actualizado. Si se abre el enlace
 * directamente (sin pasar por el inicio) no hay `inicial` y se muestra la carga.
 */
export function useProductoCatalogo(
    idProducto: number,
    inicial?: ProductoCatalogo | null
): DetalleProducto {
    const [intento, setIntento] = useState(0);
    const [resultado, setResultado] = useState<Resultado | null>(null);

    const clave = `${idProducto}-${intento}`;
    const idValido = Number.isInteger(idProducto) && idProducto > 0;

    useEffect(() => {
        if (!idValido) return;
        const controlador = new AbortController();

        catalogoService
            .obtener(idProducto, controlador.signal)
            .then((producto) => setResultado({ clave, producto, error: null }))
            .catch((error: unknown) => {
                if (axios.isCancel(error)) return;
                setResultado({ clave, producto: null, error: parseApiError(error) });
            });

        return () => controlador.abort();
    }, [clave, idProducto, idValido]);

    const recargar = useCallback(() => setIntento((n) => n + 1), []);

    // Un id que no es un número positivo no se consulta: es lo mismo que un producto inexistente.
    if (!idValido) {
        return {
            producto: null,
            error: { status: 404, codigo: "PRODUCTO_NO_ENCONTRADO", mensaje: "", errores: [] },
            cargando: false,
            recargar,
        };
    }

    const vigente = resultado?.clave === clave ? resultado : null;
    const inicialValido = inicial?.idProducto === idProducto ? inicial : null;

    return {
        producto: vigente ? vigente.producto : inicialValido,
        error: vigente?.error ?? null,
        cargando: vigente === null,
        recargar,
    };
}
