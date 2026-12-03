import { useState } from "react";
import { Link } from "react-router-dom";
import { MapPin, Package, Sprout, UserRound } from "lucide-react";

import type { ProductoCatalogo } from "../../types/catalogo";
import { formatearCantidad, formatearPrecio, nombreConTipo, simboloUnidad } from "../../utils/formato";

/**
 * Tarjeta de un producto del catálogo.
 * El agricultor solo consulta: el backend envía `puedeComprar: false` y por eso aquí
 * no hay botón de compra (ese botón es de la vista del comprador).
 * Toda la tarjeta lleva al detalle del producto; le pasa el producto para mostrarlo de una vez
 * mientras el detalle consulta el stock actualizado.
 */
function ProductCard({ producto }: { producto: ProductoCatalogo }) {
    const [imagenRota, setImagenRota] = useState(false);
    const unidad = simboloUnidad(producto.unidadMedida);
    const nombre = nombreConTipo(producto.nombre, producto.tipoProducto);

    return (
        <Link
            to={`/productos/${producto.idProducto}`}
            state={{ producto }}
            className="fh-card-link"
        >
            <article className="fh-card">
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
    
                <div className="fh-card__body">
                    <div className="fh-card__top">
                        <span className="fh-card__price">{formatearPrecio(producto.precio)}</span>
                        <span className="fh-card__unit">c/{unidad}</span>
                        <h3 className="fh-card__name" title={nombre}>{nombre}</h3>
                    </div>
    
                    <p className="fh-card__meta" title={producto.nombreAgricultor}>
                        <UserRound size={15} aria-hidden="true" />
                        <span className="visually-hidden">Agricultor: </span>
                        {producto.nombreAgricultor}
                    </p>
                    <div className="fh-card__bottom">
                        <p className="fh-card__meta" title={producto.municipio}>
                            <MapPin size={15} aria-hidden="true" />
                            <span className="visually-hidden">Municipio: </span>
                            {producto.municipio}
                        </p>
                        <span className="fh-card__stock">
                            <Package size={15} aria-hidden="true" />
                            <span className="visually-hidden">Disponible: </span>
                            {formatearCantidad(producto.cantidadDisponible)} {unidad}
                        </span>
                    </div>
                </div>
            </article>
        </Link>
    );
}

export default ProductCard;
