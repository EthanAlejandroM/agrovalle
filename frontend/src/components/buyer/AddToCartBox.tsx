import { useState } from "react";
import { Minus, Plus, ShoppingCart } from "lucide-react";

import { useAgregarAlCarrito } from "../../hooks/useAgregarAlCarrito";
import type { ProductoCatalogo } from "../../types/catalogo";
import { formatearCantidad, nombreConTipo, simboloUnidad } from "../../utils/formato";

const UNIDADES_ENTERAS = ["UNIDAD", "BULTO"];

function leerCantidad(texto: string, soloEnteros: boolean): number | null {
    const patron = soloEnteros ? /^\d+$/ : /^\d+([.,]\d{1,2})?$/;
    return patron.test(texto.trim()) ? Number(texto.trim().replace(",", ".")) : null;
}

/** Agregar al carrito desde el detalle del producto, con la cantidad elegida. */
function AddToCartBox({ producto }: { producto: ProductoCatalogo }) {
    const soloEnteros = UNIDADES_ENTERAS.includes(producto.unidadMedida);
    const unidad = simboloUnidad(producto.unidadMedida);
    const [texto, setTexto] = useState("1");
    const [error, setError] = useState<string | null>(null);
    const { agregar, agregando } = useAgregarAlCarrito();

    const cantidad = leerCantidad(texto, soloEnteros);

    const cambiar = (delta: number) => {
        const base = cantidad ?? 0;
        const siguiente = Math.min(Math.max(1, Math.floor(base) + delta), Math.floor(producto.cantidadDisponible));
        setTexto(String(Math.max(1, siguiente)));
        setError(null);
    };

    const enviar = async () => {
        if (cantidad === null || cantidad <= 0) {
            setError(soloEnteros
                ? "Ingresa una cantidad entera mayor que cero."
                : "Ingresa una cantidad mayor que cero, con máximo 2 decimales.");
            return;
        }
        if (cantidad > producto.cantidadDisponible) {
            setError(`Solo hay ${formatearCantidad(producto.cantidadDisponible)} ${unidad} disponibles.`);
            return;
        }
        setError(null);
        if (await agregar(producto.idProducto, cantidad, nombreConTipo(producto.nombre, producto.tipoProducto))) {
            setTexto("1");
        }
    };

    return (
        <div className="pd-buy">
            <label htmlFor="pd-cantidad" className="pd-buy__label">Cantidad ({unidad}):</label>
            <div className="pd-buy__row">
                <div className="pd-qty">
                    <button type="button" onClick={() => cambiar(-1)} disabled={agregando || (cantidad ?? 0) <= 1}
                        aria-label="Quitar uno">
                        <Minus size={18} aria-hidden="true" />
                    </button>
                    <input
                        id="pd-cantidad"
                        type="text"
                        inputMode={soloEnteros ? "numeric" : "decimal"}
                        value={texto}
                        onChange={(e) => { setTexto(e.target.value); setError(null); }}
                        aria-invalid={error ? true : undefined}
                        aria-describedby={error ? "pd-cantidad-error" : undefined}
                    />
                    <button type="button" onClick={() => cambiar(1)}
                        disabled={agregando || (cantidad ?? 0) + 1 > producto.cantidadDisponible}
                        aria-label="Agregar uno">
                        <Plus size={18} aria-hidden="true" />
                    </button>
                </div>

                <button type="button" className="pd-btn pd-buy__add" onClick={enviar} disabled={agregando}>
                    <ShoppingCart size={20} aria-hidden="true" />
                    {agregando ? "Agregando…" : "Agregar al carrito"}
                </button>
            </div>
            {error && <p id="pd-cantidad-error" className="pd-buy__error" role="alert">{error}</p>}
        </div>
    );
}

export default AddToCartBox;
