import type { Producto } from "../types/producto";

/**
 * Devuelve los productos cuya fecha de cosecha cae dentro del rango (ambos extremos incluidos).
 * Cualquiera de los dos límites puede estar vacío. Las fechas ISO (YYYY-MM-DD) se comparan como texto.
 */
export function filtrarPorFechaCosecha(
    productos: Producto[],
    desde: string,
    hasta: string
): Producto[] {
    return productos.filter(
        (p) => (!desde || p.fechaCosecha >= desde) && (!hasta || p.fechaCosecha <= hasta)
    );
}

export function formatearPrecio(valor: number): string {
    return `$${valor.toLocaleString("es-CO")}`;
}
