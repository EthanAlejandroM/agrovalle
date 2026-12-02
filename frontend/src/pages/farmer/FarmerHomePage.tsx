import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import BannerCarousel from "../../components/farmer/BannerCarousel";
import CategoryCards from "../../components/farmer/CategoryCards";
import CatalogFilters from "../../components/farmer/CatalogFilters";
import FarmerLayout from "../../components/farmer/FarmerLayout";
import Pagination from "../../components/farmer/Pagination";
import ProductCard from "../../components/farmer/ProductCard";
import ProductGrid from "../../components/farmer/ProductGrid";
import { CATEGORIAS } from "../../constants/categorias";
import { useCatalogo } from "../../hooks/useCatalogo";
import { useValorDiferido } from "../../hooks/useValorDiferido";
import type { ApiErrorInfo } from "../../services/api";
import type { OrdenCatalogo } from "../../types/catalogo";
import { clearToken } from "../../utils/session";

// 12 llena filas completas con 4, 3 o 2 columnas.
const PRODUCTOS_POR_PAGINA = 12;
const ORDEN_POR_DEFECTO: OrdenCatalogo = "nombre_asc";

/** Mensaje para la persona según el error del catálogo. */
function mensajeDeError(error: ApiErrorInfo, idCategoria?: number): string {
    if (error.codigo === "CATEGORIA_NO_ENCONTRADA") {
        const nombre = CATEGORIAS.find((c) => c.idCategoria === idCategoria)?.texto;
        return `La categoría ${nombre ? `"${nombre}" ` : ""}todavía no está disponible.`;
    }
    if (error.status === 403) return "Tu cuenta no tiene permiso para ver el catálogo.";
    if (error.status === 400) return error.errores[0]?.mensaje ?? error.mensaje;
    if (error.status === 0) return error.mensaje;
    return "No pudimos cargar los productos. Inténtalo de nuevo.";
}

function FarmerHomePage() {
    const navigate = useNavigate();

    // Filtros del catálogo (GET /api/v1/catalogo). La página de la interfaz empieza en 1.
    const [busqueda, setBusqueda] = useState("");
    const [municipio, setMunicipio] = useState("");
    const [idCategoria, setIdCategoria] = useState<number | undefined>();
    const [orden, setOrden] = useState<OrdenCatalogo>(ORDEN_POR_DEFECTO);
    const [pagina, setPagina] = useState(1);

    // Lo que se escribe se consulta cuando la persona deja de teclear.
    // El municipio se escoge de una lista, así que se consulta de una vez.
    const texto = useValorDiferido(busqueda.trim());

    const { datos, error, cargando, recargar } = useCatalogo({
        pagina: pagina - 1,
        tamano: PRODUCTOS_POR_PAGINA,
        idCategoria,
        municipio,
        texto,
        orden,
    });

    // Si el token venció o ya no es válido, el backend responde 401: se vuelve al login.
    useEffect(() => {
        if (error?.status === 401) {
            clearToken();
            navigate("/login", { replace: true });
        }
    }, [error, navigate]);

    // Si la página actual dejó de existir (p. ej. se agotó el stock de varios productos),
    // se pasa a la última. Se ajusta durante el render, como recomienda React.
    const totalPaginas = datos?.totalPaginas ?? 0;
    if (!cargando && totalPaginas > 0 && pagina > totalPaginas) setPagina(totalPaginas);

    const hayFiltros = Boolean(busqueda.trim() || municipio || idCategoria);
    const filtrosModificados = hayFiltros || orden !== ORDEN_POR_DEFECTO;

    // Cada filtro nuevo vuelve a la primera página.
    const cambiarBusqueda = (valor: string) => { setBusqueda(valor); setPagina(1); };
    const cambiarMunicipio = (valor: string) => { setMunicipio(valor); setPagina(1); };
    const cambiarCategoria = (id: number | undefined) => { setIdCategoria(id); setPagina(1); };
    const cambiarOrden = (valor: OrdenCatalogo) => { setOrden(valor); setPagina(1); };
    const limpiarFiltros = () => {
        setBusqueda("");
        setMunicipio("");
        setIdCategoria(undefined);
        setOrden(ORDEN_POR_DEFECTO);
        setPagina(1);
    };

    return (
        <FarmerLayout seccion="inicio" busqueda={busqueda} onBuscar={cambiarBusqueda}>
            <BannerCarousel />
            <CategoryCards seleccionada={idCategoria} onSeleccionar={cambiarCategoria} />

            <h1 className="fh-title">Precios de referencia en el Valle del Cauca</h1>

            <div className="fh-toolbar">
                <CatalogFilters
                    municipio={municipio}
                    onMunicipio={cambiarMunicipio}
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
                renderizar={(producto) => <ProductCard producto={producto} />}
                actualizando={cargando}
                error={error && error.status !== 401 ? mensajeDeError(error, idCategoria) : null}
                onReintentar={recargar}
                hayFiltros={hayFiltros}
                onLimpiarFiltros={limpiarFiltros}
            />
        </FarmerLayout>
    );
}

export default FarmerHomePage;
