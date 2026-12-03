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

/** Cuerpo de PATCH /api/v1/productos/{idProducto}: solo se envía lo que cambia. */
export interface ActualizacionProducto {
    precio?: number;
    /** URL pública devuelta por POST /api/v1/productos/imagenes. */
    imagen?: string;
}

/**
 * Cuerpo de PATCH /api/v1/productos/{idProducto}/lotes/{idLote}.
 * - Lote DISPONIBLE: solo `cantidadDisponible` (0 lo deja AGOTADO).
 * - Lote AGOTADO: `cantidadDisponible` (obligatoria, mayor que 0) y, si cambian,
 *   `cantidadProducida` y `fechaCosecha`; el lote vuelve a DISPONIBLE.
 */
export interface ActualizacionLote {
    cantidadDisponible?: number;
    cantidadProducida?: number;
    fechaCosecha?: string;
}

/** Respuesta 200 de PATCH /api/v1/productos/{idProducto}/lotes/{idLote}. */
export interface LoteActualizado {
    mensaje: string;
    idLote: number;
    estadoLote: "DISPONIBLE" | "AGOTADO";
}
