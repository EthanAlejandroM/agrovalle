import type { UnidadMedida } from "../types/catalogo";

/** Unidades de medida del backend (enum UnidadMedida), en el orden en que se ofrecen al publicar. */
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
