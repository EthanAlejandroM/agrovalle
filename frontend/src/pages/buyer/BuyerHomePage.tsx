import BuyerProductCard from "../../components/buyer/BuyerProductCard";
import BannerCarousel from "../../components/farmer/BannerCarousel";
import CategoryCards from "../../components/farmer/CategoryCards";
import CatalogFilters from "../../components/farmer/CatalogFilters";
import FarmerLayout from "../../components/farmer/FarmerLayout";
import Pagination from "../../components/farmer/Pagination";
import ProductGrid from "../../components/farmer/ProductGrid";
import { BANNERS_COMPRADOR } from "../../constants/banners";
import { useFiltrosCatalogo } from "../../hooks/useFiltrosCatalogo";
import { getSession, nombreVisible } from "../../utils/session";

const TEXTO_OFERTAS =
    "¡Revisa las ofertas que los agricultores tienen para ti! Muy pronto vas a encontrar aquí descuentos en tubérculos, cereales y más.";

/**
 * Inicio del comprador (T-20.22 y T-20.23, complemento de HU-20), según el diseño: saludo en la
 * barra superior, franja de ofertas, banners, categorías (HU-04), filtros con municipio (HU-15) y
 * los productos publicados por todos los agricultores (GET /api/v1/catalogo).
 *
 * Sin backend todavía (O-17): la franja de ofertas, la calificación y el botón del carrito de cada
 * producto se muestran con «Próximamente». El comprador no tiene el filtro de fechas de cosecha.
 */
function BuyerHomePage() {
    const catalogo = useFiltrosCatalogo();
    const nombre = nombreVisible(getSession()).split(" ")[0];

    return (
        <FarmerLayout
            seccion="inicio"
            busqueda={catalogo.busqueda}
            onBuscar={catalogo.cambiarBusqueda}
            saludo={nombre ? `Hey ${nombre}!` : "Hola!"}
        >
            <div className="fh-buyer">
                {/* Franja de ofertas del diseño: el texto se desplaza; sin backend todavía (O-17). */}
                <div className="fh-ticker" data-proximamente="dentro">
                    <p className="fh-ticker__track">
                        <span>{TEXTO_OFERTAS}</span>
                        <span aria-hidden="true">{TEXTO_OFERTAS}</span>
                    </p>
                </div>

                <BannerCarousel banners={BANNERS_COMPRADOR} pegados />

                <h2 className="fh-subtitle">Categorías</h2>
                <CategoryCards seleccionada={catalogo.idCategoria} onSeleccionar={catalogo.cambiarCategoria} />

                <div className="fh-toolbar">
                    <CatalogFilters
                        municipio={catalogo.municipio}
                        onMunicipio={catalogo.cambiarMunicipio}
                        orden={catalogo.orden}
                        onOrden={catalogo.cambiarOrden}
                        hayFiltros={catalogo.filtrosModificados}
                        onLimpiar={catalogo.limpiarFiltros}
                        conFechasCosecha={false}
                    />
                    {catalogo.totalPaginas > 1 && (
                        <Pagination
                            pagina={catalogo.pagina}
                            totalPaginas={catalogo.totalPaginas}
                            onCambiar={catalogo.cambiarPagina}
                        />
                    )}
                </div>

                <ProductGrid
                    productos={catalogo.productos}
                    renderizar={(producto) => <BuyerProductCard producto={producto} />}
                    actualizando={catalogo.cargando}
                    error={catalogo.mensajeError}
                    onReintentar={catalogo.recargar}
                    hayFiltros={catalogo.hayFiltros}
                    onLimpiarFiltros={catalogo.limpiarFiltros}
                />
            </div>
        </FarmerLayout>
    );
}

export default BuyerHomePage;
