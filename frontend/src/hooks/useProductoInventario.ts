import { useCallback, useEffect, useState } from "react";
import axios from "axios";

import { parseApiError, type ApiErrorInfo } from "../services/api";
import { inventarioService } from "../services/inventarioService";
import type { ProductoInventarioDetalle } from "../types/inventario";

interface Resultado {
    /** Consulta a la que corresponde este resultado. */
    clave: string;
    producto: ProductoInventarioDetalle | null;
    error: ApiErrorInfo | null;
}

interface DetalleInventario {
    producto: ProductoInventarioDetalle | null;
    error: ApiErrorInfo | null;
    cargando: boolean;
    recargar: () => void;
}

/**
 * Consulta GET /api/v1/productos/mios/{idProducto} (T-13.24): el producto del agricultor con sus
 * lotes. `recargar` vuelve a pedirlo, por ejemplo después de guardar cambios.
 */
export function useProductoInventario(idProducto: number): DetalleInventario {
    const [intento, setIntento] = useState(0);
    const [resultado, setResultado] = useState<Resultado | null>(null);

    const clave = `${idProducto}-${intento}`;
    const idValido = Number.isInteger(idProducto) && idProducto > 0;

    useEffect(() => {
        if (!idValido) return;
        const controlador = new AbortController();

        inventarioService
            .detalle(idProducto, controlador.signal)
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
    // Mientras se recarga se sigue mostrando el producto anterior, para no vaciar la página.
    const anterior = resultado?.clave.startsWith(`${idProducto}-`) ? resultado.producto : null;

    return {
        producto: vigente ? vigente.producto : anterior,
        error: vigente?.error ?? null,
        cargando: vigente === null,
        recargar,
    };
}
