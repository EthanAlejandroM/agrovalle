import { useEffect, useMemo, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";

import BannerCarousel from "../../components/farmer/BannerCarousel";
import CategoryCards from "../../components/farmer/CategoryCards";
import FarmerSidebar from "../../components/farmer/FarmerSidebar";
import FarmerTopBar from "../../components/farmer/FarmerTopBar";
import HarvestFilters from "../../components/farmer/HarvestFilters";
import Pagination from "../../components/farmer/Pagination";
import ProductGrid from "../../components/farmer/ProductGrid";
import PublishFab from "../../components/farmer/PublishFab";
import { useProductosPublicados } from "../../hooks/useProductosPublicados";
import { filtrarPorFechaCosecha } from "../../utils/productFilters";
import { clearToken, getSession, type Session } from "../../utils/session";
import "../../styles/farmer-home.css";

const PRODUCTOS_POR_PAGINA = 8;
const ANCHO_ESCRITORIO = "(min-width: 900px)";

/** Nombre del token si existe; si no, la parte local del correo con la primera en mayúscula. */
function nombreVisible(session: Session | null): string {
    if (session?.nombre) return session.nombre;
    const local = session?.correo.split("@")[0] ?? "Agricultor";
    return local.charAt(0).toUpperCase() + local.slice(1);
}

function FarmerHomePage() {
    const navigate = useNavigate();
    const session = getSession();
    const { productos } = useProductosPublicados();

    // En escritorio el menú empieza abierto; en celular, cerrado.
    const [menuAbierto, setMenuAbierto] = useState(() => window.matchMedia(ANCHO_ESCRITORIO).matches);
    const [desde, setDesde] = useState("");
    const [hasta, setHasta] = useState("");
    const [pagina, setPagina] = useState(1);

    // El foco acompaña al menú solo cuando la persona lo abre o lo cierra a mano.
    const ocultarRef = useRef<HTMLButtonElement>(null);
    const mostrarRef = useRef<HTMLButtonElement>(null);
    const moverFoco = useRef(false);

    useEffect(() => {
        if (!moverFoco.current) return;
        moverFoco.current = false;
        (menuAbierto ? ocultarRef : mostrarRef).current?.focus();
    }, [menuAbierto]);

    // Al cruzar el punto de corte, el menú se ajusta al tipo de pantalla.
    useEffect(() => {
        const consulta = window.matchMedia(ANCHO_ESCRITORIO);
        const alCambiar = (e: MediaQueryListEvent) => setMenuAbierto(e.matches);
        consulta.addEventListener("change", alCambiar);
        return () => consulta.removeEventListener("change", alCambiar);
    }, []);

    // En celular el menú es un panel: Escape lo cierra.
    useEffect(() => {
        if (!menuAbierto) return;
        const alPulsar = (e: KeyboardEvent) => {
            if (e.key === "Escape" && !window.matchMedia(ANCHO_ESCRITORIO).matches) {
                moverFoco.current = true;
                setMenuAbierto(false);
            }
        };
        window.addEventListener("keydown", alPulsar);
        return () => window.removeEventListener("keydown", alPulsar);
    }, [menuAbierto]);

    const cambiarMenu = (abierto: boolean) => {
        moverFoco.current = true;
        setMenuAbierto(abierto);
    };

    const rangoInvalido = Boolean(desde && hasta && desde > hasta);

    const filtrados = useMemo(
        () => (rangoInvalido ? productos : filtrarPorFechaCosecha(productos, desde, hasta)),
        [productos, desde, hasta, rangoInvalido]
    );

    const totalPaginas = Math.max(1, Math.ceil(filtrados.length / PRODUCTOS_POR_PAGINA));
    const paginaActual = Math.min(pagina, totalPaginas);
    const visibles = filtrados.slice(
        (paginaActual - 1) * PRODUCTOS_POR_PAGINA,
        paginaActual * PRODUCTOS_POR_PAGINA
    );

    const cambiarDesde = (valor: string) => { setDesde(valor); setPagina(1); };
    const cambiarHasta = (valor: string) => { setHasta(valor); setPagina(1); };
    const limpiarFechas = () => { setDesde(""); setHasta(""); setPagina(1); };

    const cerrarSesion = () => {
        clearToken();
        navigate("/login", { replace: true });
    };

    return (
        <div className={`fh${menuAbierto ? " is-open" : ""}`}>
            <FarmerSidebar
                abierto={menuAbierto}
                nombre={nombreVisible(session)}
                rol="Agricultor"
                onOcultar={() => cambiarMenu(false)}
                onCerrarSesion={cerrarSesion}
                ocultarRef={ocultarRef}
            />
            {menuAbierto && (
                <div className="fh-backdrop" onClick={() => cambiarMenu(false)} aria-hidden="true" />
            )}

            <main className="fh-main">
                <FarmerTopBar
                    menuAbierto={menuAbierto}
                    onMostrarMenu={() => cambiarMenu(true)}
                    mostrarMenuRef={mostrarRef}
                />

                <BannerCarousel />
                <CategoryCards />

                <h1 className="fh-title">Precios de referencia en el Valle del Cauca</h1>

                <div className="fh-toolbar">
                    <HarvestFilters
                        desde={desde}
                        hasta={hasta}
                        onDesde={cambiarDesde}
                        onHasta={cambiarHasta}
                        onLimpiar={limpiarFechas}
                        rangoInvalido={rangoInvalido}
                    />
                    {totalPaginas > 1 && (
                        <Pagination
                            pagina={paginaActual}
                            totalPaginas={totalPaginas}
                            onCambiar={setPagina}
                        />
                    )}
                </div>

                <ProductGrid
                    productos={visibles}
                    totalPublicados={productos.length}
                    onLimpiarFiltros={limpiarFechas}
                />
            </main>

            <PublishFab />
        </div>
    );
}

export default FarmerHomePage;
