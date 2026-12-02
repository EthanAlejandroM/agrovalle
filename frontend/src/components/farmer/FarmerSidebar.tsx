import type { CSSProperties, Ref } from "react";
import { Link } from "react-router-dom";
import { ChevronLeft, LogOut, Settings } from "lucide-react";

export type SeccionAgricultor = "inicio" | "inventario" | "estadisticas" | "ofertas" | "pedidos";

interface NavItem {
    id: SeccionAgricultor;
    texto: string;
    icono: string;
    /** Página a la que lleva; sin ruta, la opción todavía no navega. */
    ruta?: string;
}

// Inicio e Inventario ya tienen página; el resto de opciones todavía no navega.
const ITEMS: NavItem[] = [
    { id: "inicio", texto: "Inicio", icono: "home.svg", ruta: "/inicio" },
    { id: "inventario", texto: "Inventario", icono: "box.svg", ruta: "/inventario" },
    { id: "estadisticas", texto: "Estadísticas", icono: "stadistics.svg" },
    { id: "ofertas", texto: "Ofertas", icono: "offer.svg" },
    { id: "pedidos", texto: "Pedidos", icono: "transport.svg" },
];

interface FarmerSidebarProps {
    abierto: boolean;
    /** Sección resaltada en el menú. */
    seccion: SeccionAgricultor;
    nombre: string;
    rol: string;
    onOcultar: () => void;
    onCerrarSesion: () => void;
    ocultarRef?: Ref<HTMLButtonElement>;
}

function FarmerSidebar({ abierto, seccion, nombre, rol, onOcultar, onCerrarSesion, ocultarRef }: FarmerSidebarProps) {
    return (
        <aside
            id="fh-sidebar"
            className={`fh-sidebar${abierto ? " is-open" : ""}`}
            aria-label="Menú principal"
        >
            <div className="fh-sidebar__head">
                <img
                    src="/assets/inicio/logo-horizontal.webp"
                    alt="AgroValle Connect"
                    className="fh-sidebar__logo"
                    width={582}
                    height={226}
                />
                <button
                    ref={ocultarRef}
                    type="button"
                    className="fh-sidebar__hide"
                    onClick={onOcultar}
                    aria-label="Ocultar menú"
                    aria-controls="fh-sidebar"
                    aria-expanded={abierto}
                >
                    <ChevronLeft size={30} strokeWidth={2.75} aria-hidden="true" />
                </button>
            </div>

            <nav aria-label="Secciones">
                <ul className="fh-nav">
                    {ITEMS.map((item) => {
                        const activo = item.id === seccion;
                        const clase = `fh-nav__link${activo ? " is-active" : ""}`;
                        // El SVG se usa como máscara y toma el color del texto del enlace:
                        // blanco si la opción está inactiva y verde si está activa. Así no importa
                        // el color con el que se exportó cada ícono (home.svg venía en verde).
                        const contenido = (
                            <>
                                <span
                                    className="fh-nav__icon"
                                    aria-hidden="true"
                                    style={{ "--icono": `url(/assets/inicio/menu/${item.icono})` } as CSSProperties}
                                />
                                <span>{item.texto}</span>
                            </>
                        );
                        return (
                            <li key={item.id}>
                                {item.ruta ? (
                                    <Link
                                        to={item.ruta}
                                        className={clase}
                                        aria-current={activo ? "page" : undefined}
                                    >
                                        {contenido}
                                    </Link>
                                ) : (
                                    <button type="button" className={clase}>
                                        {contenido}
                                    </button>
                                )}
                            </li>
                        );
                    })}
                </ul>
            </nav>

            <div className="fh-sidebar__foot">
                <div className="fh-profile">
                    <img
                        src="/assets/profile/agricultor-default.webp"
                        alt=""
                        className="fh-profile__photo"
                        width={52}
                        height={52}
                    />
                    <div className="fh-profile__text">
                        <strong className="fh-profile__name">{nombre}</strong>
                        <span className="fh-profile__role">{rol}</span>
                    </div>
                </div>

                {/* Configuraciones todavía no tiene página */}
                <button type="button" className="fh-foot-link">
                    <Settings size={22} aria-hidden="true" />
                    <span>Configuraciones</span>
                </button>
                <button type="button" className="fh-foot-link" onClick={onCerrarSesion}>
                    <LogOut size={22} aria-hidden="true" />
                    <span>Cerrar sesión</span>
                </button>
            </div>
        </aside>
    );
}

export default FarmerSidebar;
