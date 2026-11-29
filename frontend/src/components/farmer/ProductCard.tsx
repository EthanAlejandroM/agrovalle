import { Sprout, Star } from "lucide-react";

import type { Producto } from "../../types/producto";
import { formatearPrecio } from "../../utils/productFilters";

function ProductCard({ producto }: { producto: Producto }) {
    const estrellas = Math.max(0, Math.min(5, Math.round(producto.calificacion)));

    return (
        <article className="fh-card">
            {producto.imagenUrl ? (
                <img
                    src={producto.imagenUrl}
                    alt={producto.nombre}
                    className="fh-card__img"
                    loading="lazy"
                />
            ) : (
                <div className="fh-card__img fh-card__img--vacia" aria-hidden="true">
                    <Sprout size={44} />
                </div>
            )}

            <div className="fh-card__body">
                <div className="fh-card__top">
                    <span className="fh-card__price">{formatearPrecio(producto.precio)}</span>
                    <span className="fh-card__unit">c/{producto.unidadMedida}</span>
                    <h3 className="fh-card__name" title={producto.nombre}>{producto.nombre}</h3>
                </div>

                <p className="fh-card__meta">{producto.nombreEmpresa}</p>
                <div className="fh-card__bottom">
                    <p className="fh-card__meta">{producto.municipio}</p>
                    <span
                        className="fh-stars"
                        role="img"
                        aria-label={`Calificación: ${estrellas} de 5`}
                    >
                        {[1, 2, 3, 4, 5].map((n) => (
                            <Star
                                key={n}
                                size={17}
                                className={n <= estrellas ? "is-on" : "is-off"}
                                aria-hidden="true"
                            />
                        ))}
                    </span>
                </div>
            </div>
        </article>
    );
}

export default ProductCard;
