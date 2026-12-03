import { useState } from "react";
import { ArrowDownUp, CalendarDays, ChevronDown, MapPin, SlidersHorizontal } from "lucide-react";

import { MUNICIPIOS_VALLE } from "../../constants/municipios";
import type { OrdenCatalogo } from "../../types/catalogo";

const ORDENES: { valor: OrdenCatalogo; texto: string }[] = [
    { valor: "nombre_asc", texto: "Nombre (A-Z)" },
    { valor: "nombre_desc", texto: "Nombre (Z-A)" },
    { valor: "precio_asc", texto: "Menor precio" },
    { valor: "precio_desc", texto: "Mayor precio" },
];

interface CatalogFiltersProps {
    /** Sin municipio (por ejemplo, en el inventario, donde todos los productos son del agricultor). */
    municipio?: string;
    onMunicipio?: (valor: string) => void;
    orden: OrdenCatalogo;
    onOrden: (valor: OrdenCatalogo) => void;
    hayFiltros: boolean;
    onLimpiar: () => void;
    /** El filtro «Fechas de cosecha» es del diseño del agricultor; el comprador no lo tiene. */
    conFechasCosecha?: boolean;
}

/**
 * Filtros que soportan el catálogo y el inventario además de categoría y texto: municipio
 * (solo si se recibe `onMunicipio`) y orden.
 *
 * "Fechas de cosecha" está en el diseño, pero el backend todavía no filtra por fecha de cosecha
 * (queda para un sprint de backend). Por eso se muestra deshabilitado con el aviso "Próximamente".
 */
function CatalogFilters({
    municipio = "", onMunicipio, orden, onOrden, hayFiltros, onLimpiar, conFechasCosecha = true,
}: CatalogFiltersProps) {
    const conMunicipio = onMunicipio !== undefined;
    // Municipio y orden se despliegan al pulsar "Filtros:"; empiezan ocultos.
    const [abierto, setAbierto] = useState(false);
    // Con el recuadro cerrado, el botón indica cuántos de estos filtros están en uso.
    const activos = (municipio ? 1 : 0) + (orden !== ORDENES[0].valor ? 1 : 0);

    return (
        <div className="fh-filters">
            {conFechasCosecha && (
                <div className="fh-filters__group" role="group" aria-labelledby="fh-fechas-label"
                    aria-describedby="fh-fechas-aviso">
                    <span id="fh-fechas-label" className="fh-filters__label">Fechas de cosecha:</span>
                    <div className="fh-daterange is-disabled" title="Próximamente: filtro por fecha de cosecha">
                        <label className="fh-date">
                            <CalendarDays size={22} aria-hidden="true" />
                            <input type="date" disabled aria-label="Cosecha desde" />
                        </label>
                        <span className="fh-daterange__sep" aria-hidden="true">a</span>
                        <label className="fh-date">
                            <CalendarDays size={22} aria-hidden="true" />
                            <input type="date" disabled aria-label="Cosecha hasta" />
                        </label>
                    </div>
                    <span id="fh-fechas-aviso" className="fh-soon">Próximamente</span>
                </div>
            )}

            <div className="fh-filters__group">
                <button
                    type="button"
                    className={`fh-filters__label fh-filters__toggle${abierto ? " is-open" : ""}`}
                    onClick={() => setAbierto((v) => !v)}
                    aria-expanded={abierto}
                    aria-controls="fh-filterbox"
                >
                    <SlidersHorizontal size={24} aria-hidden="true" />
                    Filtros:
                    {!abierto && activos > 0 && (
                        <span className="fh-filters__count" aria-label={`${activos} en uso`}>{activos}</span>
                    )}
                    <ChevronDown size={20} className="fh-filters__chevron" aria-hidden="true" />
                </button>

                <div id="fh-filterbox" className="fh-filterbox" role="group"
                    aria-label={conMunicipio ? "Municipio y orden" : "Orden"} hidden={!abierto}>
                    {conMunicipio && (
                        <>
                            <label className="fh-field">
                                <MapPin size={20} aria-hidden="true" />
                                <span className="visually-hidden">Municipio</span>
                                {/* Lista cerrada: el backend compara el nombre exacto y el registro guarda estos mismos nombres. */}
                                <select value={municipio} onChange={(e) => onMunicipio(e.target.value)}>
                                    <option value="">Todos los municipios</option>
                                    {MUNICIPIOS_VALLE.map((m) => <option key={m} value={m}>{m}</option>)}
                                </select>
                            </label>

                            <span className="fh-filterbox__sep" aria-hidden="true" />
                        </>
                    )}

                    <label className="fh-field">
                        <ArrowDownUp size={20} aria-hidden="true" />
                        <span className="visually-hidden">Ordenar por</span>
                        <select value={orden} onChange={(e) => onOrden(e.target.value as OrdenCatalogo)}>
                            {ORDENES.map((o) => <option key={o.valor} value={o.valor}>{o.texto}</option>)}
                        </select>
                    </label>
                </div>

                {hayFiltros && (
                    <button type="button" className="fh-link-btn" onClick={onLimpiar}>
                        Limpiar filtros
                    </button>
                )}
            </div>
        </div>
    );
}

export default CatalogFilters;
