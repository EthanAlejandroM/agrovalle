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

/**
 * Nombre y tipo juntos, como en el diseño: "Maíz" + "dulce" => "Maíz dulce".
 * Si el nombre ya incluye el tipo ("Tomate chonto" + "chonto"), no se repite.
 */
export function nombreConTipo(nombre: string, tipoProducto?: string): string {
    const tipo = tipoProducto?.trim();
    if (!tipo || nombre.toLocaleLowerCase("es").includes(tipo.toLocaleLowerCase("es"))) return nombre;
    return `${nombre} ${tipo}`;
}

const MESES = [
    "enero", "febrero", "marzo", "abril", "mayo", "junio",
    "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre",
];

/**
 * "2026-11-15" => "15 de noviembre del 2026" (como en el diseño). Se arma a mano para no pasar
 * por Date, que movería el día según la zona horaria.
 */
export function formatearFechaLarga(fecha: string): string {
    const [anio, mes, dia] = fecha.split("-").map(Number);
    if (!anio || !mes || !dia || mes > 12) return fecha;
    return `${dia} de ${MESES[mes - 1]} del ${anio}`;
}

/** 4500 => "$4.500" (pesos colombianos). */
export function formatearPrecio(valor: number): string {
    return `$${valor.toLocaleString("es-CO", { maximumFractionDigits: 2 })}`;
}

/** 120.5 => "120,5". */
export function formatearCantidad(valor: number): string {
    return valor.toLocaleString("es-CO", { maximumFractionDigits: 2 });
}
