import type { UnidadMedida } from "./catalogo";

export interface ItemCarrito {
    idProducto: number;
    nombre: string;
    tipoProducto: string;
    imagen: string;
    unidad: UnidadMedida;
    precioUnitario: number;
    cantidad: number;
    subtotal: number;
    iva: number;
    cantidadDisponible: number;
    /** false si el stock ya no alcanza para la cantidad del carrito. */
    stockSuficiente: boolean;
}

/** Los totales los calcula el backend. */
export interface Carrito {
    items: ItemCarrito[];
    subtotal: number;
    iva: number;
    total: number;
}
