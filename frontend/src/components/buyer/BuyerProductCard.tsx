import { useState } from "react";
import { Link } from "react-router-dom";
import { ShoppingCart, Sprout, Star } from "lucide-react";

import type { ProductoCatalogo } from "../../types/catalogo";
import { formatearPrecio, nombreConTipo, simboloUnidad } from "../../utils/formato";

/**
 * Tarjeta de un producto en el inicio del comprador, según el diseño: imagen, precio por unidad y
 * nombre; debajo, la calificación y el botón para agregar al carrito.
 *
 * - La tarjeta abre el detalle del producto: el enlace está en el nombre y se extiende a toda la
 *   tarjeta (CSS), así el botón del carrito puede ir encima sin anidar un botón dentro de un enlace.
 * - Sin backend todavía (O-17): la calificación son 5 estrellas grises con «Próximamente».
 * - El botón del carrito se conecta con POST /api/v1/carrito/items en HU-18 (T-18.14); mientras
 *   tanto se muestra con «Próximamente».
 */
function BuyerProductCard({ producto }: { producto: ProductoCatalogo }) {
    const [imagenRota, setImagenRota] = useState(false);
    const unidad = simboloUnidad(producto.unidadMedida);
    const nombre = nombreConTipo(producto.nombre, producto.tipoProducto);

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
                        className="fh-buy__cart is-soon"
                        aria-disabled="true"
                        data-proximamente="arriba"
                        aria-label={`Agregar ${nombre} al carrito (próximamente)`}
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
