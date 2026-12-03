import { useEffect, useRef, useState, type ReactNode } from "react";
import { useNavigate } from "react-router-dom";

import { clearToken, getSession, nombreVisible } from "../../utils/session";
import FarmerSidebar, { type Rol, type Seccion } from "./FarmerSidebar";
import FarmerTopBar from "./FarmerTopBar";
import PublishFab from "./PublishFab";
import "../../styles/farmer-home.css";

const ANCHO_ESCRITORIO = "(min-width: 900px)";

interface FarmerLayoutProps {
    /** Sección del menú que queda resaltada. */
    seccion: Seccion;
    /** Texto de la barra de búsqueda superior. */
    busqueda: string;
    onBuscar: (valor: string) => void;
    /** Saludo en la barra superior (inicio del comprador). */
    saludo?: string;
    children: ReactNode;
}

/**
 * Estructura común de las páginas del agricultor y del comprador (inicio, inventario...): menú
 * lateral según el rol de la sesión, barra superior con búsqueda y, solo para el agricultor, el
 * botón flotante "Publicar nuevo producto".
 * En escritorio el menú empieza abierto; en celular es un panel que se cierra con Escape.
 */
function FarmerLayout({ seccion, busqueda, onBuscar, saludo, children }: FarmerLayoutProps) {
    const navigate = useNavigate();
    const session = getSession();
    const rol: Rol = session?.rol === "COMPRADOR" ? "COMPRADOR" : "AGRICULTOR";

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

    const cerrarSesion = () => {
        clearToken();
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
        </div>
    );
}

export default FarmerLayout;
