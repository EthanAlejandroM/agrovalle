import type { UnidadMedida } from "./catalogo";

/** Cuerpo de POST /api/v1/productos (RegistroProductoSolicitud, HU-02): el producto y su primer lote. */
export interface RegistroProducto {
    categoriaId: number;
    /** Debe ser el id del agricultor de la sesión; si no, el backend responde 403. */
    agricultorId: number;
    nombre: string;
    tipoProducto: string;
    unidadMedida: UnidadMedida;
    precio: number;
    /** URL pública devuelta por POST /api/v1/productos/imagenes. */
    imagen: string;
    /** "AAAA-MM-DD"; no puede ser posterior a hoy. */
    fechaCosecha: string;
    cantidadProducida: number;
    cantidadDisponible: number;
    ubicacionLote: string;
}

/** Respuesta 201 de POST /api/v1/productos. */
export interface ProductoRegistrado {
    mensaje: string;
    idProducto: number;
}

/** Respuesta 201 de POST /api/v1/productos/imagenes (T-02.15). */
export interface ImagenSubida {
    mensaje: string;
    url: string;
}
