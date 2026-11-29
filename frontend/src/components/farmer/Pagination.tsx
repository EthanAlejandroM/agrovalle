import { ChevronLeft, ChevronRight } from "lucide-react";

interface PaginationProps {
    pagina: number;
    totalPaginas: number;
    onCambiar: (pagina: number) => void;
}

/** Páginas a mostrar: todas si son pocas; si no, las cercanas a la actual con "…". */
function paginasVisibles(actual: number, total: number): (number | "…")[] {
    if (total <= 7) return Array.from({ length: total }, (_, i) => i + 1);

    const paginas: (number | "…")[] = [1];
    const inicio = Math.max(2, actual - 1);
    const fin = Math.min(total - 1, actual + 1);

    if (inicio > 2) paginas.push("…");
    for (let p = inicio; p <= fin; p++) paginas.push(p);
    if (fin < total - 1) paginas.push("…");
    paginas.push(total);
    return paginas;
}

function Pagination({ pagina, totalPaginas, onCambiar }: PaginationProps) {
    return (
        <nav className="fh-pager" aria-label="Paginación de productos">
            <button
                type="button"
                className="fh-pager__btn"
                onClick={() => onCambiar(pagina - 1)}
                disabled={pagina <= 1}
                aria-label="Página anterior"
            >
                <ChevronLeft size={18} strokeWidth={3} aria-hidden="true" />
            </button>

            {paginasVisibles(pagina, totalPaginas).map((p, i) =>
                p === "…" ? (
                    <span key={`gap-${i}`} className="fh-pager__gap" aria-hidden="true">…</span>
                ) : (
                    <button
                        key={p}
                        type="button"
                        className={`fh-pager__btn${p === pagina ? " is-current" : ""}`}
                        onClick={() => onCambiar(p)}
                        aria-label={`Página ${p}`}
                        aria-current={p === pagina ? "page" : undefined}
                    >
                        {p}
                    </button>
                )
            )}

            <button
                type="button"
                className="fh-pager__btn"
                onClick={() => onCambiar(pagina + 1)}
                disabled={pagina >= totalPaginas}
                aria-label="Página siguiente"
            >
                <ChevronRight size={18} strokeWidth={3} aria-hidden="true" />
            </button>
        </nav>
    );
}

export default Pagination;
