import { SearchX, Sprout } from "lucide-react";

import type { Producto } from "../../types/producto";
import ProductCard from "./ProductCard";

interface ProductGridProps {
    /** Productos de la página actual (ya filtrados). */
    productos: Producto[];
    /** Cuántos productos hay publicados en total, sin filtros. */
    totalPublicados: number;
    onLimpiarFiltros: () => void;
}

function ProductGrid({ productos, totalPublicados, onLimpiarFiltros }: ProductGridProps) {
    if (totalPublicados === 0) {
        return (
            <div className="fh-empty" role="status">
                <Sprout size={44} aria-hidden="true" />
                <p>No hay productos publicados</p>
            </div>
        );
    }

    if (productos.length === 0) {
        return (
            <div className="fh-empty" role="status">
                <SearchX size={44} aria-hidden="true" />
                <p>No hay productos con cosecha en ese rango de fechas</p>
                <button type="button" className="fh-link-btn" onClick={onLimpiarFiltros}>
                    Limpiar fechas
                </button>
            </div>
        );
    }

    return (
        <ul className="fh-grid">
            {productos.map((producto) => (
                <li key={producto.id}>
                    <ProductCard producto={producto} />
                </li>
            ))}
        </ul>
    );
}

export default ProductGrid;
