import { apiV1 } from "./api";

import type { Carrito } from "../types/carrito";

/** Todos los endpoints devuelven el carrito completo, con los totales del backend. */
export const carritoService = {
    async obtener(): Promise<Carrito> {
        return (await apiV1.get<Carrito>("/carrito")).data;
    },

    /** Suma a la cantidad que ya hay; el total no puede superar el stock. */
    async agregar(idProducto: number, cantidad: number): Promise<Carrito> {
        return (await apiV1.post<Carrito>("/carrito/items", { idProducto, cantidad })).data;
    },

    async modificar(idProducto: number, cantidad: number): Promise<Carrito> {
        return (await apiV1.put<Carrito>(`/carrito/items/${idProducto}`, { cantidad })).data;
    },

    async eliminar(idProducto: number): Promise<Carrito> {
        return (await apiV1.delete<Carrito>(`/carrito/items/${idProducto}`)).data;
    },

    async vaciar(): Promise<Carrito> {
        return (await apiV1.delete<Carrito>("/carrito")).data;
    },
};
