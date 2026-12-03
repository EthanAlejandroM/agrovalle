import { useState } from "react";
import { Sprout } from "lucide-react";

import type { ProductoInventario } from "../../types/inventario";
import { formatearCantidad, formatearPrecio, nombreConTipo, simboloUnidad } from "../../utils/formato";

/**
 * Tarjeta de un producto del inventario del agricultor, según el diseño de Canva:
 * nombre y precio, stock y unidad, y botón "Editar".
 *
 * - Un producto sin stock (cantidad 0) muestra la etiqueta "Agotado" en lugar del stock.
 * - "Editar" queda deshabilitado con el aviso "Próximamente" hasta tener el diseño de la
 *   pantalla de edición (el backend ya permite editar con los PATCH de producto y lote).
 */
function InventoryCard({ producto }: { producto: ProductoInventario }) {
    const [imagenRota, setImagenRota] = useState(false);
    const unidad = simboloUnidad(producto.unidadMedida);
    const nombre = nombreConTipo(producto.nombre, producto.tipoProducto);
    const agotado = producto.cantidadDisponible <= 0;

    return (
        <article className={`fh-card fh-inv${agotado ? " is-agotado" : ""}`}>
            {producto.imagen && !imagenRota ? (
                <img
                    src={producto.imagen}
                    alt={nombre}
                    className="fh-card__img"
                    loading="lazy"
                    onError={() => setImagenRota(true)}
                />
            ) : (
                <div className="fh-card__img fh-card__img--vacia" role="img" aria-label={nombre}>
                    <Sprout size={44} aria-hidden="true" />
                </div>
            )}

            <div className="fh-inv__body">
                <div className="fh-inv__row">
                    <h3 className="fh-inv__name" title={nombre}>{nombre}</h3>
                    <span className="fh-inv__price">{formatearPrecio(producto.precio)}</span>
                </div>
                <div className="fh-inv__row">
                    {agotado ? (
                        <span className="fh-inv__agotado">Agotado</span>
                    ) : (
                        <span className="fh-inv__stock">
                            Stock: {formatearCantidad(producto.cantidadDisponible)}
                        </span>
                    )}
                    <span className="fh-inv__unit">c/{unidad}</span>
                </div>

                <button
                    type="button"
                    className="fh-inv__edit"
                    disabled
                    title="Próximamente: editar el producto"
                    aria-label={`Editar ${nombre} (próximamente)`}
                >
                    Editar
                </button>
            </div>
        </article>
    );
}

export default InventoryCard;
