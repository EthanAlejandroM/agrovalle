import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { CheckCircle2, X } from "lucide-react";

import CatalogFilters from "../../components/farmer/CatalogFilters";
import CategoryCards from "../../components/farmer/CategoryCards";
import FarmerLayout from "../../components/farmer/FarmerLayout";
import InventoryCard from "../../components/farmer/InventoryCard";
import Pagination from "../../components/farmer/Pagination";
import ProductGrid from "../../components/farmer/ProductGrid";
import { CATEGORIAS } from "../../constants/categorias";
import { useInventario } from "../../hooks/useInventario";
import { useValorDiferido } from "../../hooks/useValorDiferido";
import type { ApiErrorInfo } from "../../services/api";
import type { OrdenCatalogo } from "../../types/catalogo";
import { clearToken } from "../../utils/session";

// 12 llena filas completas con 4, 3 o 2 columnas.
const PRODUCTOS_POR_PAGINA = 12;
const ORDEN_POR_DEFECTO: OrdenCatalogo = "nombre_asc";
const DURACION_AVISO_MS = 2500;

function mensajeDeError(error: ApiErrorInfo, idCategoria?: number): string {
    if (error.codigo === "CATEGORIA_NO_ENCONTRADA") {
        const nombre = CATEGORIAS.find((c) => c.idCategoria === idCategoria)?.texto;
        return `La categoría ${nombre ? `"${nombre}" ` : ""}todavía no está disponible.`;
    }
    if (error.codigo === "ROL_AGRICULTOR_INVALIDO" || error.status === 403) {
        return "Solo los agricultores tienen inventario.";
    }
    if (error.status === 400) return error.errores[0]?.mensaje ?? error.mensaje;
    if (error.status === 0) return error.mensaje;
    return "No pudimos cargar tus productos. Inténtalo de nuevo.";
}

/** Inventario del agricultor: todos sus productos, con o sin stock. */
function FarmerInventoryPage() {
    const navigate = useNavigate();
    const location = useLocation();

    // Lo envía el formulario de publicación.
    const [publicado, setPublicado] = useState(
        () => (location.state as { publicado?: string } | null)?.publicado
    );

    // Se borra del historial para que no vuelva a aparecer al recargar.
    useEffect(() => {
        if ((location.state as { publicado?: string } | null)?.publicado) {
            navigate(location.pathname, { replace: true, state: null });
        }
    }, [location, navigate]);

    useEffect(() => {
        if (!publicado) return;
        const temporizador = window.setTimeout(() => setPublicado(undefined), DURACION_AVISO_MS);
        return () => window.clearTimeout(temporizador);
    }, [publicado]);

    const [busqueda, setBusqueda] = useState("");
    const [idCategoria, setIdCategoria] = useState<number | undefined>();
    const [orden, setOrden] = useState<OrdenCatalogo>(ORDEN_POR_DEFECTO);
    const [pagina, setPagina] = useState(1);

    const texto = useValorDiferido(busqueda.trim());

    const { datos, error, cargando, recargar } = useInventario({
        pagina: pagina - 1,
        tamano: PRODUCTOS_POR_PAGINA,
        idCategoria,
        texto,
        orden,
    });

    useEffect(() => {
        if (error?.status === 401) {
            clearToken();
            navigate("/login", { replace: true });
        }
    }, [error, navigate]);

    const totalPaginas = datos?.totalPaginas ?? 0;
    if (!cargando && totalPaginas > 0 && pagina > totalPaginas) setPagina(totalPaginas);

    const hayFiltros = Boolean(busqueda.trim() || idCategoria);
    const filtrosModificados = hayFiltros || orden !== ORDEN_POR_DEFECTO;

    const cambiarBusqueda = (valor: string) => { setBusqueda(valor); setPagina(1); };
    const cambiarCategoria = (id: number | undefined) => { setIdCategoria(id); setPagina(1); };
    const cambiarOrden = (valor: OrdenCatalogo) => { setOrden(valor); setPagina(1); };
    const limpiarFiltros = () => {
        setBusqueda("");
        setIdCategoria(undefined);
        setOrden(ORDEN_POR_DEFECTO);
        setPagina(1);
    };

    return (
        <FarmerLayout seccion="inventario" busqueda={busqueda} onBuscar={cambiarBusqueda}>
            {publicado && (
                <div className="fh-notice" role="status">
                    <CheckCircle2 size={22} aria-hidden="true" />
                    <p>
                        <strong>«{publicado}»</strong> se publicó correctamente. Ya aparece en tu inventario y
                        en el catálogo.
                    </p>
                    <button type="button" onClick={() => setPublicado(undefined)} aria-label="Cerrar aviso">
                        <X size={20} aria-hidden="true" />
                    </button>
                </div>
            )}

            <h2 className="fh-subtitle">Categorias</h2>
            <CategoryCards seleccionada={idCategoria} onSeleccionar={cambiarCategoria} />

            <h1 className="fh-title">Mis productos</h1>

            <div className="fh-toolbar">
                <CatalogFilters
                    orden={orden}
                    onOrden={cambiarOrden}
                    hayFiltros={filtrosModificados}
                    onLimpiar={limpiarFiltros}
                />
                {totalPaginas > 1 && (
                    <Pagination
                        pagina={Math.min(pagina, totalPaginas)}
                        totalPaginas={totalPaginas}
                        onCambiar={setPagina}
                    />
                )}
            </div>

            <ProductGrid
                productos={datos?.contenido ?? null}
                renderizar={(producto) => <InventoryCard producto={producto} />}
                actualizando={cargando}
                error={error && error.status !== 401 ? mensajeDeError(error, idCategoria) : null}
                onReintentar={recargar}
                hayFiltros={hayFiltros}
                onLimpiarFiltros={limpiarFiltros}
                mensajeVacio="Todavía no has publicado productos"
            />
        </FarmerLayout>
    );
}

export default FarmerInventoryPage;
