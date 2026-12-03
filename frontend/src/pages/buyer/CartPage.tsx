import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Minus, Plus, ShoppingCart, Sprout, Trash2 } from "lucide-react";

import FarmerLayout from "../../components/farmer/FarmerLayout";
import { parseApiError } from "../../services/api";
import { avisosStore } from "../../store/avisosStore";
import { carritoStore, useCarrito } from "../../store/carritoStore";
import type { Carrito, ItemCarrito } from "../../types/carrito";
import { mensajeErrorCarrito } from "../../utils/erroresCarrito";
import { formatearPrecio, nombreConTipo, nombreUnidadSingular, simboloUnidad, formatearCantidad } from "../../utils/formato";
import { clearToken } from "../../utils/session";
import "../../styles/cart.css";

const UNIDADES_ENTERAS = ["UNIDAD", "BULTO"];

const precio = (valor: number) => formatearPrecio(valor).replace("$", "$ ");

function leerCantidad(texto: string, soloEnteros: boolean): number | null {
    const patron = soloEnteros ? /^\d+$/ : /^\d+([.,]\d{1,2})?$/;
    return patron.test(texto.trim()) ? Number(texto.trim().replace(",", ".")) : null;
}

interface FilaProps {
    item: ItemCarrito;
    ocupado: boolean;
    onCantidad: (cantidad: number) => void;
    onQuitar: () => void;
}

function FilaCarrito({ item, ocupado, onCantidad, onQuitar }: FilaProps) {
    const soloEnteros = UNIDADES_ENTERAS.includes(item.unidad);
    const nombre = nombreConTipo(item.nombre, item.tipoProducto);
    const [texto, setTexto] = useState(String(item.cantidad));
    const [cantidadServidor, setCantidadServidor] = useState(item.cantidad);
    const [imagenRota, setImagenRota] = useState(false);

    // Si el servidor cambia o rechaza la cantidad, el campo vuelve al valor real.
    if (cantidadServidor !== item.cantidad) {
        setCantidadServidor(item.cantidad);
        setTexto(String(item.cantidad));
    }

    const confirmar = () => {
        const cantidad = leerCantidad(texto, soloEnteros);
        if (cantidad === null || cantidad <= 0) {
            avisosStore.mostrar("error", soloEnteros
                ? "Ingresa una cantidad entera mayor que cero."
                : "Ingresa una cantidad mayor que cero, con máximo 2 decimales.");
            setTexto(String(item.cantidad));
            return;
        }
        if (cantidad !== item.cantidad) onCantidad(cantidad);
    };

    const paso = (delta: number) => onCantidad(Math.max(1, Math.floor(item.cantidad) + delta));

    return (
        <li className={`ct-row${item.stockSuficiente ? "" : " ct-row--sin-stock"}`}>
            <div className="ct-product">
                {item.imagen && !imagenRota ? (
                    <img src={item.imagen} alt="" className="ct-product__img" loading="lazy"
                        onError={() => setImagenRota(true)} />
                ) : (
                    <div className="ct-product__img ct-product__img--vacia" aria-hidden="true"><Sprout size={28} /></div>
                )}
                <div>
                    <p className="ct-product__name">{nombre}</p>
                    <p className="ct-product__unit">1 {nombreUnidadSingular(item.unidad)}</p>
                    {!item.stockSuficiente && (
                        <p className="ct-product__warning" role="status">
                            Solo quedan {formatearCantidad(item.cantidadDisponible)} {simboloUnidad(item.unidad)}
                        </p>
                    )}
                </div>
            </div>

            <p className="ct-cell" data-etiqueta="Precio unit.">{precio(item.precioUnitario)}</p>

            <div className="ct-cell" data-etiqueta="Cant.">
                <div className="ct-qty">
                    <button type="button" onClick={() => paso(-1)} disabled={ocupado || item.cantidad <= 1}
                        aria-label={`Quitar uno de ${nombre}`}>
                        <Minus size={16} aria-hidden="true" />
                    </button>
                    <input
                        type="text"
                        inputMode={soloEnteros ? "numeric" : "decimal"}
                        value={texto}
                        disabled={ocupado}
                        aria-label={`Cantidad de ${nombre}`}
                        onChange={(e) => setTexto(e.target.value)}
                        onBlur={confirmar}
                        onKeyDown={(e) => { if (e.key === "Enter") e.currentTarget.blur(); }}
                    />
                    <button type="button" onClick={() => paso(1)}
                        disabled={ocupado || item.cantidad + 1 > item.cantidadDisponible}
                        aria-label={`Agregar uno de ${nombre}`}>
                        <Plus size={16} aria-hidden="true" />
                    </button>
                </div>
            </div>

            <p className="ct-cell" data-etiqueta="Subtotal">{precio(item.subtotal)}</p>

            <button type="button" className="ct-remove" onClick={onQuitar} disabled={ocupado}
                aria-label={`Quitar ${nombre} del carrito`}>
                <Trash2 size={30} aria-hidden="true" />
            </button>
        </li>
    );
}

function ResumenOrden({ carrito }: { carrito: Carrito }) {
    return (
        <section className="ct-card ct-summary" aria-labelledby="ct-resumen">
            <h2 id="ct-resumen" className="ct-summary__title">Resumen de orden</h2>
            <dl className="ct-summary__list">
                <div><dt>Items</dt><dd>{carrito.items.length}</dd></div>
                <div><dt>SubTotal</dt><dd>{precio(carrito.subtotal)}</dd></div>
                <div><dt>IVA</dt><dd>{carrito.iva > 0 ? precio(carrito.iva) : "SIN TARIFA"}</dd></div>
                <div data-proximamente="arriba"><dt>Cupón de descuento</dt><dd>0%</dd></div>
            </dl>
            <p className="ct-summary__total">
                <span>TOTAL</span>
                <span>{precio(carrito.total)}</span>
            </p>
        </section>
    );
}

/** «Mi carrito» (HU-18). Los totales los calcula el backend. */
function CartPage() {
    const navigate = useNavigate();
    const { carrito, error, cargando } = useCarrito();
    const [ocupado, setOcupado] = useState(false);

    useEffect(() => {
        carritoStore.cargar();
    }, []);

    useEffect(() => {
        if (error?.status === 401) {
            clearToken();
            carritoStore.limpiar();
            navigate("/login", { replace: true });
        }
    }, [error, navigate]);

    const operar = async (operacion: () => Promise<unknown>, exito?: string) => {
        setOcupado(true);
        try {
            await operacion();
            if (exito) avisosStore.mostrar("exito", exito);
        } catch (excepcion) {
            const apiError = parseApiError(excepcion);
            if (apiError.status === 401) {
                clearToken();
                carritoStore.limpiar();
                navigate("/login", { replace: true });
                return;
            }
            avisosStore.mostrar("error", mensajeErrorCarrito(apiError));
            if (apiError.codigo === "CONFLICTO_CONCURRENCIA" || apiError.codigo === "ITEM_CARRITO_NO_ENCONTRADO") {
                carritoStore.cargar();
            }
        } finally {
            setOcupado(false);
        }
    };

    const limpiar = () => {
        if (window.confirm("¿Quieres quitar todos los productos del carrito?")) {
            operar(() => carritoStore.vaciar(), "Tu carrito quedó vacío.");
        }
    };

    const items = carrito?.items ?? [];
    const puedeContinuar = items.length > 0 && items.every((i) => i.stockSuficiente);

    let contenido;
    if (carrito && items.length === 0) {
        contenido = (
            <div className="ct-card ct-empty">
                <ShoppingCart size={48} aria-hidden="true" />
                <p>Tu carrito está vacío.</p>
                <Link to="/inicio" className="ct-btn">Ver productos</Link>
            </div>
        );
    } else if (carrito) {
        contenido = (
            <>
                <div className="ct-card ct-table">
                    <div className="ct-head" aria-hidden="true">
                        <span>Producto</span><span>Precio unit.</span><span>Cant.</span><span>Subtotal</span>
                    </div>
                    <ul className="ct-list" aria-label="Productos del carrito">
                        {items.map((item) => (
                            <FilaCarrito
                                key={item.idProducto}
                                item={item}
                                ocupado={ocupado}
                                onCantidad={(cantidad) => operar(() => carritoStore.modificar(item.idProducto, cantidad))}
                                onQuitar={() => operar(
                                    () => carritoStore.eliminar(item.idProducto),
                                    `«${nombreConTipo(item.nombre, item.tipoProducto)}» se quitó del carrito.`
                                )}
                            />
                        ))}
                    </ul>
                    <button type="button" className="ct-clear" onClick={limpiar} disabled={ocupado}>
                        Limpiar carrito
                    </button>
                </div>

                <div className="ct-coupon" data-proximamente="arriba">
                    <label htmlFor="ct-cupon">¿Tienes un código de descuento? Canjéalo aquí</label>
                    <div className="ct-coupon__row">
                        <input id="ct-cupon" type="text" disabled />
                        <button type="button" className="ct-btn" disabled>Aplicar</button>
                    </div>
                </div>

                <ResumenOrden carrito={carrito} />

                <div className="ct-continue">
                    {!puedeContinuar && (
                        <p className="ct-continue__hint">Ajusta los productos sin stock suficiente para continuar.</p>
                    )}
                    {/* La página de datos y confirmación llega en T-19.19. */}
                    <button type="button" className="ct-btn ct-btn--grande" disabled={!puedeContinuar}
                        aria-disabled="true" data-proximamente="arriba">
                        Continuar pedido
                    </button>
                </div>
            </>
        );
    } else if (error && error.status !== 401) {
        contenido = (
            <div className="ct-card ct-empty" role="alert">
                <p>{mensajeErrorCarrito(error)}</p>
                <button type="button" className="ct-btn" onClick={() => carritoStore.cargar()}>Reintentar</button>
            </div>
        );
    } else if (cargando) {
        contenido = <p className="ct-loading">Cargando tu carrito…</p>;
    }

    return (
        <FarmerLayout seccion="carrito" saludo="Mi carrito">
            <div className="ct">{contenido}</div>
        </FarmerLayout>
    );
}

export default CartPage;
