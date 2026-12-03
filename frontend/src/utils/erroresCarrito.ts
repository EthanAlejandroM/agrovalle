import type { ApiErrorInfo } from "../services/api";

export function mensajeErrorCarrito(error: ApiErrorInfo): string {
    switch (error.codigo) {
        case "STOCK_INSUFICIENTE":
            return `${error.mensaje}. Revisa la cantidad que ya tienes en el carrito.`;
        case "PRODUCTO_SIN_STOCK":
            return "Este producto se agotó.";
        case "PRODUCTO_NO_ENCONTRADO":
            return "Este producto ya no existe.";
        case "ITEM_CARRITO_NO_ENCONTRADO":
            return "Este producto ya no está en tu carrito.";
        case "CANTIDAD_CARRITO_INVALIDA":
            return error.mensaje.includes("enteras")
                ? "Este producto solo se vende en cantidades enteras."
                : error.mensaje;
        case "CONFLICTO_CONCURRENCIA":
            return "Tu carrito cambió en otra pestaña o dispositivo. Revisa los datos e inténtalo de nuevo.";
        case "ROL_COMPRADOR_INVALIDO":
            return "Solo los compradores pueden usar el carrito.";
        case "VALIDACION_FALLIDA":
            return error.errores[0]?.mensaje ?? error.mensaje;
    }
    if (error.status === 0) return error.mensaje;
    return "No pudimos actualizar el carrito. Inténtalo de nuevo.";
}
