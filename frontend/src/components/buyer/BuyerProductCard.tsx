import { useState } from "react";
import { Link } from "react-router-dom";
import { ShoppingCart, Sprout, Star } from "lucide-react";

import { useAgregarAlCarrito } from "../../hooks/useAgregarAlCarrito";
import type { ProductoCatalogo } from "../../types/catalogo";
import { formatearPrecio, nombreConTipo, simboloUnidad } from "../../utils/formato";

/**
 * Tarjeta del inicio del comprador. El enlace del nombre cubre toda la tarjeta (CSS) para que
 * el botón del carrito no quede anidado dentro de un enlace.
 */
function BuyerProductCard({ producto }: { producto: ProductoCatalogo }) {
    const [imagenRota, setImagenRota] = useState(false);
    const unidad = simboloUnidad(producto.unidadMedida);
    const nombre = nombreConTipo(producto.nombre, producto.tipoProducto);
    const { agregar, agregando } = useAgregarAlCarrito();

    return (
        <article className="fh-card fh-buy">
            {producto.imagen && !imagenRota ? (
                <img
                    src={producto.imagen}
                    alt=""
                    className="fh-card__img"
                    loading="lazy"
                    onError={() => setImagenRota(true)}
                />
            ) : (
                <div className="fh-card__img fh-card__img--vacia" aria-hidden="true">
                    <Sprout size={44} />
                </div>
            )}

            <div className="fh-card__body">
                <div className="fh-card__top">
                    <span className="fh-card__price">{formatearPrecio(producto.precio)}</span>
                    <span className="fh-card__unit">c/{unidad}</span>
                    <h3 className="fh-card__name" title={nombre}>
                        <Link
                            to={`/productos/${producto.idProducto}`}
                            state={{ producto }}
                            className="fh-buy__link"
                        >
                            {nombre}
                        </Link>
                    </h3>
                </div>

                <div className="fh-buy__bottom">
                    <p className="fh-card__rating" data-proximamente="arriba">
                        {[1, 2, 3, 4, 5].map((n) => (
                            <Star key={n} size={17} aria-hidden="true" />
                        ))}
                        <span className="visually-hidden">Calificación: próximamente</span>
                    </p>

                    <button
                        type="button"
                        className="fh-buy__cart"
                        onClick={() => agregar(producto.idProducto, 1, nombre)}
                        disabled={agregando}
                        aria-label={`Agregar ${nombre} al carrito`}
                        title="Agregar al carrito"
                    >
                        <ShoppingCart size={26} aria-hidden="true" />
                        <span className="fh-buy__plus" aria-hidden="true">+</span>
                    </button>
                </div>
            </div>
        </article>
    );
}

export default BuyerProductCard;
