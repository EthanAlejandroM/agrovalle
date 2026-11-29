import type { Ref } from "react";
import { ChevronLeft, LogOut, Settings } from "lucide-react";

interface NavItem {
    id: string;
    texto: string;
    icono: string;
    activo?: boolean;
}

// Solo "Inicio" existe por ahora; el resto de opciones todavía no navega a ninguna página.
const ITEMS: NavItem[] = [
    { id: "inicio", texto: "Inicio", icono: "home.svg", activo: true },
    { id: "inventario", texto: "Inventario", icono: "box.svg" },
    { id: "estadisticas", texto: "Estadísticas", icono: "stadistics.svg" },
    { id: "ofertas", texto: "Ofertas", icono: "offer.svg" },
    { id: "transporte", texto: "Transporte", icono: "transport.svg" },
];

interface FarmerSidebarProps {
    abierto: boolean;
    nombre: string;
    rol: string;
    onOcultar: () => void;
    onCerrarSesion: () => void;
    ocultarRef?: Ref<HTMLButtonElement>;
}

function FarmerSidebar({ abierto, nombre, rol, onOcultar, onCerrarSesion, ocultarRef }: FarmerSidebarProps) {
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
                    {ITEMS.map((item) => (
                        <li key={item.id}>
                            <button
                                type="button"
                                className={`fh-nav__link${item.activo ? " is-active" : ""}`}
                                aria-current={item.activo ? "page" : undefined}
                            >
                                <img
                                    src={`/assets/inicio/menu/${item.icono}`}
                                    alt=""
                                    className="fh-nav__icon"
                                />
                                <span>{item.texto}</span>
                            </button>
                        </li>
                    ))}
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
