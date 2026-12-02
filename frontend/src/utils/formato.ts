import type { UnidadMedida } from "../types/catalogo";

const SIMBOLOS: Record<UnidadMedida, string> = {
    KILOGRAMO: "Kg",
    GRAMO: "g",
    TONELADA: "Ton",
    ARROBA: "@",
    BULTO: "Bulto",
    LITRO: "L",
    MILILITRO: "ml",
    GALON: "Gal",
    UNIDAD: "Und",
};

/** "KILOGRAMO" => "Kg". Si llega una unidad nueva, se muestra tal cual. */
export function simboloUnidad(unidad: string): string {
    return SIMBOLOS[unidad as UnidadMedida] ?? unidad;
}

const NOMBRES: Record<UnidadMedida, string> = {
    KILOGRAMO: "Kilogramos",
    GRAMO: "Gramos",
    TONELADA: "Toneladas",
    ARROBA: "Arrobas",
    BULTO: "Bultos",
    LITRO: "Litros",
    MILILITRO: "Mililitros",
    GALON: "Galones",
    UNIDAD: "Unidades",
};

/** "KILOGRAMO" => "Kilogramos" (como en el diseño del detalle). Si llega una unidad nueva, se muestra tal cual. */
export function nombreUnidad(unidad: string): string {
    return NOMBRES[unidad as UnidadMedida] ?? unidad;
}

/** 4500 => "$4.500" (pesos colombianos). */
export function formatearPrecio(valor: number): string {
    return `$${valor.toLocaleString("es-CO", { maximumFractionDigits: 2 })}`;
}

/** 120.5 => "120,5". */
export function formatearCantidad(valor: number): string {
    return valor.toLocaleString("es-CO", { maximumFractionDigits: 2 });
}
