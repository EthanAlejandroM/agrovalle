import type { OrdenCatalogo, UnidadMedida } from "./catalogo";

/** Producto del inventario del agricultor (GET /api/v1/productos/mios, ProductoInventarioRespuesta). */
export interface ProductoInventario {
    idProducto: number;
    nombre: string;
    tipoProducto: string;
    idCategoria: number;
    categoria: string;
    /** Precio por unidad de medida, en COP. */
    precio: number;
    unidadMedida: UnidadMedida;
    /** Suma de los lotes con existencias; 0 si el producto está agotado. */
    cantidadDisponible: number;
    imagen: string;
}

/** Parámetros de consulta del inventario. Los vacíos no se envían. No hay municipio: todos son del agricultor. */
export interface ConsultaInventario {
    /** Página desde 0. */
    pagina: number;
    /** De 1 a 50. */
    tamano: number;
    idCategoria?: number;
    texto?: string;
    orden?: OrdenCatalogo;
}

/** Estado de un lote según su último registro de trazabilidad. */
export type EstadoLote = "DISPONIBLE" | "AGOTADO";

/** Un lote del producto (GET /api/v1/productos/mios/{idProducto}, T-13.24). */
export interface LoteInventario {
    idLote: number;
    codigoLote: string;
    /** "AAAA-MM-DD". */
    fechaCosecha: string;
    cantidadProducida: number;
    cantidadDisponible: number;
    ubicacionLote: string;
    /** Decide qué campos del lote se pueden editar. */
    estado: EstadoLote;
}

/** Un producto del inventario con todos sus lotes (ProductoInventarioDetalleRespuesta, T-13.24). */
export interface ProductoInventarioDetalle extends ProductoInventario {
    /** Del más antiguo al más reciente. */
    lotes: LoteInventario[];
}
