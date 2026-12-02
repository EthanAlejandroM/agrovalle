import type { ReactNode } from "react";
import { CloudOff, SearchX, Sprout } from "lucide-react";

const TARJETAS_DE_CARGA = 8;

interface ProductGridProps<T extends { idProducto: number }> {
    /** Productos de la página actual; `null` mientras llega la primera respuesta. */
    productos: T[] | null;
    /** Tarjeta de cada producto (catálogo, inventario...). */
    renderizar: (producto: T) => ReactNode;
    /** true mientras se espera una respuesta que reemplazará a la actual. */
    actualizando: boolean;
    /** Mensaje si la última consulta falló. */
    error: string | null;
    onReintentar: () => void;
    /** Hay búsqueda, categoría o municipio activos. */
    hayFiltros: boolean;
    onLimpiarFiltros: () => void;
    /** Mensaje cuando no hay productos y no hay filtros. */
    mensajeVacio?: string;
}

/** Cuadrícula de productos con sus estados: carga, error, vacío y resultados. */
function ProductGrid<T extends { idProducto: number }>({
    productos,
    renderizar,
    actualizando,
    error,
    onReintentar,
    hayFiltros,
    onLimpiarFiltros,
    mensajeVacio = "No hay productos publicados",
}: ProductGridProps<T>) {
    if (error) {
        return (
            <div className="fh-empty" role="alert">
                <CloudOff size={44} aria-hidden="true" />
                <p>{error}</p>
                <button type="button" className="fh-link-btn" onClick={onReintentar}>
                    Reintentar
                </button>
            </div>
        );
    }

    if (productos === null) {
        return (
            <ul className="fh-grid" aria-busy="true" aria-label="Cargando productos">
                {Array.from({ length: TARJETAS_DE_CARGA }, (_, i) => (
                    <li key={i} className="fh-card fh-card--skeleton" aria-hidden="true">
                        <div className="fh-card__img" />
                        <div className="fh-card__body">
                            <span />
                            <span />
                            <span />
                        </div>
                    </li>
                ))}
            </ul>
        );
    }

    if (productos.length === 0) {
        return hayFiltros ? (
            <div className="fh-empty" role="status">
                <SearchX size={44} aria-hidden="true" />
                <p>No hay productos que coincidan con los filtros</p>
                <button type="button" className="fh-link-btn" onClick={onLimpiarFiltros}>
                    Limpiar filtros
                </button>
            </div>
        ) : (
            <div className="fh-empty" role="status">
                <Sprout size={44} aria-hidden="true" />
                <p>{mensajeVacio}</p>
            </div>
        );
    }

    return (
        <ul className={`fh-grid${actualizando ? " is-updating" : ""}`} aria-busy={actualizando}>
            {productos.map((producto) => (
                <li key={producto.idProducto}>{renderizar(producto)}</li>
            ))}
        </ul>
    );
}

export default ProductGrid;
