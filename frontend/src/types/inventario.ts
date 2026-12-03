import type { OrdenCatalogo, UnidadMedida } from "./catalogo";

export interface ProductoInventario {
    idProducto: number;
    nombre: string;
    tipoProducto: string;
    idCategoria: number;
    categoria: string;
    precio: number;
    unidadMedida: UnidadMedida;
    cantidadDisponible: number;
    imagen: string;
}

/** Los filtros vacíos no se envían. */
export interface ConsultaInventario {
    /** Desde 0. */
    pagina: number;
    tamano: number;
    idCategoria?: number;
    texto?: string;
    orden?: OrdenCatalogo;
}

export type EstadoLote = "DISPONIBLE" | "AGOTADO";

export interface LoteInventario {
    idLote: number;
    codigoLote: string;
    fechaCosecha: string;
    cantidadProducida: number;
    cantidadDisponible: number;
    ubicacionLote: string;
    /** Decide qué campos del lote se pueden editar. */
    estado: EstadoLote;
}

export interface ProductoInventarioDetalle extends ProductoInventario {
    lotes: LoteInventario[];
}
