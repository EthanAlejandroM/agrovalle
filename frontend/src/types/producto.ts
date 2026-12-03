import type { UnidadMedida } from "./catalogo";

/** Cuerpo de POST /api/v1/productos: el producto y su primer lote. */
export interface RegistroProducto {
    categoriaId: number;
    agricultorId: number;
    nombre: string;
    tipoProducto: string;
    unidadMedida: UnidadMedida;
    precio: number;
    imagen: string;
    fechaCosecha: string;
    cantidadProducida: number;
    cantidadDisponible: number;
    ubicacionLote: string;
}

export interface ProductoRegistrado {
    mensaje: string;
    idProducto: number;
}

export interface ImagenSubida {
    mensaje: string;
    url: string;
}

export interface ActualizacionProducto {
    precio?: number;
    imagen?: string;
}

/** DISPONIBLE: solo `cantidadDisponible`. AGOTADO: `cantidadDisponible` y, si cambian, producida y fecha. */
export interface ActualizacionLote {
    cantidadDisponible?: number;
    cantidadProducida?: number;
    fechaCosecha?: string;
}

export interface LoteActualizado {
    mensaje: string;
    idLote: number;
    estadoLote: "DISPONIBLE" | "AGOTADO";
}
