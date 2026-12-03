import { useState } from "react";
import { useNavigate } from "react-router-dom";

import { parseApiError } from "../services/api";
import { avisosStore } from "../store/avisosStore";
import { carritoStore } from "../store/carritoStore";
import { mensajeErrorCarrito } from "../utils/erroresCarrito";
import { clearToken } from "../utils/session";

/** Agrega un producto al carrito y muestra el aviso de éxito o de error. */
export function useAgregarAlCarrito() {
    const navigate = useNavigate();
    const [agregando, setAgregando] = useState(false);

    const agregar = async (idProducto: number, cantidad: number, nombre: string): Promise<boolean> => {
        if (agregando) return false;
        setAgregando(true);
        try {
            await carritoStore.agregar(idProducto, cantidad);
            avisosStore.mostrar("exito", `«${nombre}» se agregó al carrito.`);
            return true;
        } catch (error) {
            const apiError = parseApiError(error);
            if (apiError.status === 401) {
                clearToken();
                carritoStore.limpiar();
                navigate("/login", { replace: true });
                return false;
            }
            avisosStore.mostrar("error", mensajeErrorCarrito(apiError));
            return false;
        } finally {
            setAgregando(false);
        }
    };

    return { agregar, agregando };
}
