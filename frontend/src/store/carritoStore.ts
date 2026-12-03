import { useSyncExternalStore } from "react";

import { parseApiError, type ApiErrorInfo } from "../services/api";
import { carritoService } from "../services/carritoService";
import type { Carrito } from "../types/carrito";
import { getToken } from "../utils/session";

interface EstadoCarrito {
    carrito: Carrito | null;
    error: ApiErrorInfo | null;
    cargando: boolean;
}

const INICIAL: EstadoCarrito = { carrito: null, error: null, cargando: false };

let estado: EstadoCarrito = INICIAL;
/** Token de la sesión dueña del carrito; si cambia, el carrito se descarta. */
let dueno: string | null = null;
const suscriptores = new Set<() => void>();

function actualizar(cambios: Partial<EstadoCarrito>) {
    estado = { ...estado, ...cambios };
    suscriptores.forEach((avisar) => avisar());
}

function sesionVigente() {
    const token = getToken();
    if (token !== dueno) {
        dueno = token;
        estado = INICIAL;
    }
}

/** Carrito compartido por la tarjeta, el detalle, el menú y «Mi carrito». */
export const carritoStore = {
    async cargar({ siHaceFalta = false } = {}) {
        sesionVigente();
        if (siHaceFalta && (estado.carrito || estado.cargando)) return;
        actualizar({ cargando: true, error: null });
        try {
            actualizar({ carrito: await carritoService.obtener(), cargando: false });
        } catch (error) {
            actualizar({ error: parseApiError(error), cargando: false });
        }
    },

    async ejecutar(operacion: () => Promise<Carrito>): Promise<Carrito> {
        sesionVigente();
        const carrito = await operacion();
        actualizar({ carrito, error: null });
        return carrito;
    },

    agregar: (idProducto: number, cantidad: number) =>
        carritoStore.ejecutar(() => carritoService.agregar(idProducto, cantidad)),
    modificar: (idProducto: number, cantidad: number) =>
        carritoStore.ejecutar(() => carritoService.modificar(idProducto, cantidad)),
    eliminar: (idProducto: number) => carritoStore.ejecutar(() => carritoService.eliminar(idProducto)),
    vaciar: () => carritoStore.ejecutar(() => carritoService.vaciar()),

    limpiar() {
        dueno = null;
        actualizar(INICIAL);
    },
};

function suscribir(avisar: () => void) {
    suscriptores.add(avisar);
    return () => suscriptores.delete(avisar);
}

export function useCarrito(): EstadoCarrito {
    return useSyncExternalStore(suscribir, () => estado);
}
