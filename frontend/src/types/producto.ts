/** Producto publicado por un agricultor, tal como lo muestra el inicio. */
export interface Producto {
    id: number;
    nombre: string;
    /** Precio por unidad de medida, en COP. */
    precio: number;
    /** Ej: "Kg", "Lb", "Ton". */
    unidadMedida: string;
    imagenUrl?: string;
    nombreEmpresa: string;
    municipio: string;
    /** Calificación promedio de 0 a 5. */
    calificacion: number;
    /** Fecha de cosecha del lote en formato ISO (YYYY-MM-DD). */
    fechaCosecha: string;
}
