import type { UnidadMedida } from "../types/catalogo";

/** Valores del enum UnidadMedida del backend. */
export const UNIDADES_MEDIDA = [
    "KILOGRAMO",
    "GRAMO",
    "TONELADA",
    "ARROBA",
    "BULTO",
    "LITRO",
    "MILILITRO",
    "GALON",
    "UNIDAD",
] as const satisfies readonly UnidadMedida[];
