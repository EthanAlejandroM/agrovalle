import type { Producto } from "../types/producto";

interface ProductosPublicados {
    productos: Producto[];
    cargando: boolean;
}

/**
 * Productos publicados por los agricultores.
 *
 * TODO (HU20): reemplazar por la llamada real al backend cuando exista el endpoint de listado.
 * Por ahora no hay productos publicados, así que el inicio muestra el mensaje de estado vacío.
 */
export function useProductosPublicados(): ProductosPublicados {
    return { productos: [], cargando: false };
}
