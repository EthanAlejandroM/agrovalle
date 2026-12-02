import { useEffect, useState } from "react";
import { useLocation, useNavigate, useParams } from "react-router-dom";
import { ChevronLeft, Sprout } from "lucide-react";

import { useProductoCatalogo } from "../../hooks/useProductoCatalogo";
import type { ApiErrorInfo } from "../../services/api";
import type { ProductoCatalogo } from "../../types/catalogo";
import { formatearCantidad, formatearPrecio, nombreUnidad, simboloUnidad } from "../../utils/formato";
import { clearToken } from "../../utils/session";
import "../../styles/product-detail.css";

/** Lo que la tarjeta del inicio le pasa a esta página al hacer clic. */
interface EstadoNavegacion {
    producto?: ProductoCatalogo;
}

/**
 * Solo el código del backend indica que el producto no existe o se agotó. Un 404 sin ese código
 * (por ejemplo, un backend desactualizado que no tiene la ruta del detalle) es un error de carga.
 */
function esNoDisponible(error: ApiErrorInfo): boolean {
    return error.codigo === "PRODUCTO_NO_ENCONTRADO";
}

function mensajeDeError(error: ApiErrorInfo): string {
    if (esNoDisponible(error)) {
        return "Este producto ya no está disponible. Es posible que se haya agotado.";
    }
    if (error.status === 403) return "Tu cuenta no tiene permiso para ver este producto.";
    if (error.status === 0) return error.mensaje;
    return "No pudimos cargar el producto. Inténtalo de nuevo.";
}

/**
 * Detalle de un producto del catálogo (GET /api/v1/catalogo/{idProducto}), según el diseño de Canva:
 * imagen, precio por unidad, stock, información general y agricultor.
 * Como en el inicio, el agricultor solo consulta: no hay botón de compra.
 */
function ProductDetailPage() {
    const navigate = useNavigate();
    const location = useLocation();
    const { idProducto } = useParams();
    const inicial = (location.state as EstadoNavegacion | null)?.producto;

    const { producto, error, cargando, recargar } = useProductoCatalogo(Number(idProducto), inicial);
    const [imagenRota, setImagenRota] = useState(false);

    // Si el token venció o ya no es válido, el backend responde 401: se vuelve al login.
    useEffect(() => {
        if (error?.status === 401) {
            clearToken();
            navigate("/login", { replace: true });
        }
    }, [error, navigate]);

    // Si se llegó desde el inicio, "volver" regresa a esa página; si se abrió el enlace directo, va al inicio.
    const volver = () => {
        const indice = (window.history.state as { idx?: number } | null)?.idx ?? 0;
        if (indice > 0) navigate(-1);
        else navigate("/inicio");
    };

    let contenido;
    if (producto) {
        const unidad = simboloUnidad(producto.unidadMedida);
        contenido = (
            <article className="pd-product" aria-labelledby="pd-nombre">
                <h1 id="pd-nombre" className="visually-hidden">{producto.nombre}</h1>

                {producto.imagen && !imagenRota ? (
                    <img
                        src={producto.imagen}
                        alt={producto.nombre}
                        className="pd-hero"
                        onError={() => setImagenRota(true)}
                    />
                ) : (
                    <div className="pd-hero pd-hero--vacia" role="img" aria-label={producto.nombre}>
                        <Sprout size={72} aria-hidden="true" />
                    </div>
                )}

                <div className="pd-summary">
                    <div>
                        <p className="pd-price">
                            <span className="pd-price__value">{formatearPrecio(producto.precio)}</span>
                            <span className="pd-price__unit">c/{unidad}</span>
                        </p>
                        <p className="pd-stock">Stock: {formatearCantidad(producto.cantidadDisponible)}</p>
                    </div>
                    <img
                        src="/assets/logo-agrovalle.png"
                        alt="AgroValle Connect"
                        className="pd-logo"
                        width={153}
                        height={203}
                    />
                </div>

                <section className="pd-section" aria-labelledby="pd-info-titulo">
                    <h2 id="pd-info-titulo" className="pd-section__title">
                        <span className="pd-info-icon" aria-hidden="true">i</span>
                        Información general:
                    </h2>
                    <dl className="pd-card pd-info">
                        <div>
                            <dt>Nombre del producto :</dt>
                            <dd>{producto.nombre}</dd>
                        </div>
                        <div>
                            <dt>Tipo del producto:</dt>
                            <dd>{producto.tipoProducto}</dd>
                        </div>
                        <div>
                            <dt>Categoría del producto:</dt>
                            <dd>{producto.categoria}</dd>
                        </div>
                        <div>
                            <dt>Unidad de medida:</dt>
                            <dd>{nombreUnidad(producto.unidadMedida)}</dd>
                        </div>
                        <div>
                            <dt>Ubicación:</dt>
                            <dd>{producto.municipio}</dd>
                        </div>
                    </dl>
                </section>

                <section className="pd-card pd-farmer" aria-label="Agricultor que publica el producto">
                    {/* El backend no guarda foto de perfil: se usa la misma imagen por defecto del menú. */}
                    <img
                        src="/assets/profile/agricultor-default.webp"
                        alt=""
                        className="pd-farmer__photo"
                        width={256}
                        height={256}
                    />
                    <div>
                        <p className="pd-farmer__name">{producto.nombreAgricultor}</p>
                        <p className="pd-farmer__role">Agricultor</p>
                    </div>
                </section>
            </article>
        );
    } else if (error && error.status !== 401) {
        const noDisponible = esNoDisponible(error);
        contenido = (
            <div className="pd-state" role="alert">
                <p>{mensajeDeError(error)}</p>
                {noDisponible ? (
                    <button type="button" className="pd-btn" onClick={() => navigate("/inicio")}>
                        Ir al inicio
                    </button>
                ) : (
                    <button type="button" className="pd-btn" onClick={recargar}>
                        Reintentar
                    </button>
                )}
            </div>
        );
    } else if (cargando) {
        contenido = (
            <div className="pd-product pd-product--skeleton" aria-busy="true" aria-label="Cargando producto">
                <div className="pd-hero" />
                <span />
                <span />
                <div className="pd-card" />
            </div>
        );
    }

    return (
        <div className="pd">
            <main className="pd-main">
                <button type="button" className="pd-back" onClick={volver}>
                    <ChevronLeft size={34} strokeWidth={2} aria-hidden="true" />
                    volver
                </button>
                {contenido}
            </main>
        </div>
    );
}

export default ProductDetailPage;
