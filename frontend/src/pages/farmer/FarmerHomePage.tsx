import BannerCarousel from "../../components/farmer/BannerCarousel";
import CategoryCards from "../../components/farmer/CategoryCards";
import CatalogFilters from "../../components/farmer/CatalogFilters";
import FarmerLayout from "../../components/farmer/FarmerLayout";
import Pagination from "../../components/farmer/Pagination";
import ProductCard from "../../components/farmer/ProductCard";
import ProductGrid from "../../components/farmer/ProductGrid";
import { useFiltrosCatalogo } from "../../hooks/useFiltrosCatalogo";

/** Inicio del agricultor: banners, categorías y precios de referencia del catálogo (HU-20). */
function FarmerHomePage() {
    const catalogo = useFiltrosCatalogo();

    return (
        <FarmerLayout seccion="inicio" busqueda={catalogo.busqueda} onBuscar={catalogo.cambiarBusqueda}>
            <BannerCarousel />
            <CategoryCards seleccionada={catalogo.idCategoria} onSeleccionar={catalogo.cambiarCategoria} />

            <h1 className="fh-title">Precios de referencia en el Valle del Cauca</h1>

            <div className="fh-toolbar">
                <CatalogFilters
                    municipio={catalogo.municipio}
                    onMunicipio={catalogo.cambiarMunicipio}
                    orden={catalogo.orden}
                    onOrden={catalogo.cambiarOrden}
                    hayFiltros={catalogo.filtrosModificados}
                    onLimpiar={catalogo.limpiarFiltros}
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
                renderizar={(producto) => <ProductCard producto={producto} />}
                actualizando={catalogo.cargando}
                error={catalogo.mensajeError}
                onReintentar={catalogo.recargar}
                hayFiltros={catalogo.hayFiltros}
                onLimpiarFiltros={catalogo.limpiarFiltros}
            />
        </FarmerLayout>
    );
}

export default FarmerHomePage;
