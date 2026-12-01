import type { MouseEvent } from "react";
import { CalendarDays, SlidersHorizontal } from "lucide-react";

interface HarvestFiltersProps {
    desde: string;
    hasta: string;
    onDesde: (valor: string) => void;
    onHasta: (valor: string) => void;
    onLimpiar: () => void;
    rangoInvalido: boolean;
}

/** Abre el selector de fecha al hacer clic en cualquier parte del campo. */
function abrirSelector(event: MouseEvent<HTMLInputElement>) {
    try {
        event.currentTarget.showPicker?.();
    } catch {
        /* el navegador no permite abrirlo desde aquí: queda el comportamiento nativo */
    }
}

function HarvestFilters({ desde, hasta, onDesde, onHasta, onLimpiar, rangoInvalido }: HarvestFiltersProps) {
    return (
        <div className="fh-filters">
            <div className="fh-filters__group" role="group" aria-labelledby="fh-fechas-label">
                <span id="fh-fechas-label" className="fh-filters__label">Fechas de cosecha:</span>

                <div className={`fh-daterange${rangoInvalido ? " is-invalid" : ""}`}>
                    <label className="fh-date">
                        <CalendarDays size={22} aria-hidden="true" />
                        <input
                            type="date"
                            value={desde}
                            max={hasta || undefined}
                            onChange={(e) => onDesde(e.target.value)}
                            onClick={abrirSelector}
                            aria-label="Cosecha desde"
                            aria-invalid={rangoInvalido || undefined}
                        />
                    </label>
                    <span className="fh-daterange__sep" aria-hidden="true">a</span>
                    <label className="fh-date">
                        <CalendarDays size={22} aria-hidden="true" />
                        <input
                            type="date"
                            value={hasta}
                            min={desde || undefined}
                            onChange={(e) => onHasta(e.target.value)}
                            onClick={abrirSelector}
                            aria-label="Cosecha hasta"
                            aria-invalid={rangoInvalido || undefined}
                        />
                    </label>
                </div>

                {(desde || hasta) && (
                    <button type="button" className="fh-link-btn" onClick={onLimpiar}>
                        Limpiar fechas
                    </button>
                )}
            </div>

            {/* Etiqueta del mockup: todavía no hay más filtros disponibles */}
            <span className="fh-filters__label fh-filters__more">
                <SlidersHorizontal size={24} aria-hidden="true" />
                Filtros:
            </span>

            {rangoInvalido && (
                <p className="fh-filters__error" role="alert">
                    La fecha inicial no puede ser posterior a la fecha final.
                </p>
            )}
        </div>
    );
}

export default HarvestFilters;
