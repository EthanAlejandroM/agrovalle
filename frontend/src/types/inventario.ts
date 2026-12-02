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
