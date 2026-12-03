import { useEffect, useRef, useState, type ReactNode } from "react";
import { useNavigate } from "react-router-dom";

import { carritoStore, useCarrito } from "../../store/carritoStore";
import { clearToken, getSession, nombreVisible } from "../../utils/session";
import Avisos from "../common/Avisos";
import FarmerSidebar, { type Rol, type Seccion } from "./FarmerSidebar";
import FarmerTopBar from "./FarmerTopBar";
import PublishFab from "./PublishFab";
import "../../styles/farmer-home.css";

const ANCHO_ESCRITORIO = "(min-width: 900px)";

interface FarmerLayoutProps {
    seccion: Seccion;
    /** Sin `onBuscar` no se muestra el buscador. */
    busqueda?: string;
    onBuscar?: (valor: string) => void;
    saludo?: string;
    children: ReactNode;
}

/** Menú lateral según el rol, barra superior y, para el agricultor, el botón «Publicar». */
function FarmerLayout({ seccion, busqueda, onBuscar, saludo, children }: FarmerLayoutProps) {
    const navigate = useNavigate();
    const session = getSession();
    const rol: Rol = session?.rol === "COMPRADOR" ? "COMPRADOR" : "AGRICULTOR";
    const { carrito } = useCarrito();

    useEffect(() => {
        if (rol === "COMPRADOR") carritoStore.cargar({ siHaceFalta: true });
    }, [rol]);

    const [menuAbierto, setMenuAbierto] = useState(() => window.matchMedia(ANCHO_ESCRITORIO).matches);

    // El foco acompaña al menú solo cuando la persona lo abre o lo cierra a mano.
    const ocultarRef = useRef<HTMLButtonElement>(null);
    const mostrarRef = useRef<HTMLButtonElement>(null);
    const moverFoco = useRef(false);

    useEffect(() => {
        if (!moverFoco.current) return;
        moverFoco.current = false;
        (menuAbierto ? ocultarRef : mostrarRef).current?.focus();
    }, [menuAbierto]);

    useEffect(() => {
        const consulta = window.matchMedia(ANCHO_ESCRITORIO);
        const alCambiar = (e: MediaQueryListEvent) => setMenuAbierto(e.matches);
        consulta.addEventListener("change", alCambiar);
        return () => consulta.removeEventListener("change", alCambiar);
    }, []);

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

    const cerrarSesion = () => {
        clearToken();
        carritoStore.limpiar();
        navigate("/login", { replace: true });
    };

    return (
        <div className={`fh${menuAbierto ? " is-open" : ""}`}>
            <FarmerSidebar
                abierto={menuAbierto}
                seccion={seccion}
                nombre={nombreVisible(session)}
                rol={rol}
                onOcultar={() => cambiarMenu(false)}
                onCerrarSesion={cerrarSesion}
                ocultarRef={ocultarRef}
                productosCarrito={carrito?.items.length ?? 0}
            />
            {menuAbierto && (
                <div className="fh-backdrop" onClick={() => cambiarMenu(false)} aria-hidden="true" />
            )}

            <main className="fh-main">
                <FarmerTopBar
                    menuAbierto={menuAbierto}
                    onMostrarMenu={() => cambiarMenu(true)}
                    mostrarMenuRef={mostrarRef}
                    busqueda={busqueda}
                    onBuscar={onBuscar}
                    saludo={saludo}
                />
                {children}
            </main>

            {rol === "AGRICULTOR" && <PublishFab />}
            <Avisos />
        </div>
    );
}

export default FarmerLayout;
