import type { CSSProperties, Ref } from "react";
import { Link } from "react-router-dom";
import { ChevronLeft, LogOut, Settings } from "lucide-react";

export type Rol = "AGRICULTOR" | "COMPRADOR";

export type SeccionAgricultor = "inicio" | "inventario" | "estadisticas" | "ofertas" | "pedidos";
export type SeccionComprador = "inicio" | "carrito" | "ofertas" | "mis-pedidos";
export type Seccion = SeccionAgricultor | SeccionComprador;

interface NavItem {
    id: Seccion;
    texto: string;
    icono: string;
    /** Sin ruta, la opción se muestra con «Próximamente». */
    ruta?: string;
}

const MENU: Record<Rol, NavItem[]> = {
    AGRICULTOR: [
        { id: "inicio", texto: "Inicio", icono: "home.svg", ruta: "/inicio" },
        { id: "inventario", texto: "Inventario", icono: "box.svg", ruta: "/inventario" },
        { id: "estadisticas", texto: "Estadísticas", icono: "stadistics.svg" },
        { id: "ofertas", texto: "Ofertas", icono: "offer.svg" },
        { id: "pedidos", texto: "Pedidos", icono: "transport.svg" },
    ],
    COMPRADOR: [
        { id: "inicio", texto: "Inicio", icono: "home.svg", ruta: "/inicio" },
        { id: "carrito", texto: "Mi carrito", icono: "cart.svg", ruta: "/carrito" },
        { id: "ofertas", texto: "Ofertas", icono: "offer.svg" },
        { id: "mis-pedidos", texto: "Mis pedidos", icono: "transport.svg" },
    ],
};

const TEXTO_ROL: Record<Rol, string> = { AGRICULTOR: "Agricultor", COMPRADOR: "Comprador" };

/** La base de datos no guarda foto de perfil. */
const FOTO_ROL: Record<Rol, string> = {
    AGRICULTOR: "/assets/profile/agricultor-default.webp",
    COMPRADOR: "/assets/profile/comprador-default.jpg",
};

interface FarmerSidebarProps {
    abierto: boolean;
    seccion: Seccion;
    nombre: string;
    rol: Rol;
    onOcultar: () => void;
    onCerrarSesion: () => void;
    ocultarRef?: Ref<HTMLButtonElement>;
    productosCarrito?: number;
}

function FarmerSidebar({
    abierto, seccion, nombre, rol, onOcultar, onCerrarSesion, ocultarRef, productosCarrito = 0,
}: FarmerSidebarProps) {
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
                    {MENU[rol].map((item) => {
                        const activo = item.id === seccion;
                        const clase = `fh-nav__link${activo ? " is-active" : ""}`;
                        // El SVG es una máscara: toma el color del texto, así no importa con qué color se exportó.
                        const contenido = (
                            <>
                                <span className="fh-nav__icon-wrap" aria-hidden="true">
                                    <span
                                        className="fh-nav__icon"
                                        style={{ "--icono": `url(/assets/inicio/menu/${item.icono})` } as CSSProperties}
                                    />
                                    {item.id === "carrito" && productosCarrito > 0 && (
                                        <span className="fh-nav__badge">
                                            {productosCarrito > 99 ? "99+" : productosCarrito}
                                        </span>
                                    )}
                                </span>
                                <span>{item.texto}</span>
                                {item.id === "carrito" && productosCarrito > 0 && (
                                    <span className="visually-hidden"> ({productosCarrito} productos)</span>
                                )}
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
                                    <button type="button" className={`${clase} is-soon`} aria-disabled="true"
                                        data-proximamente="dentro">
                                        {contenido}
                                        <span className="visually-hidden"> (próximamente)</span>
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
                        src={FOTO_ROL[rol]}
                        alt=""
                        className="fh-profile__photo"
                        width={52}
                        height={52}
                    />
                    <div className="fh-profile__text">
                        <strong className="fh-profile__name">{nombre}</strong>
                        <span className="fh-profile__role">{TEXTO_ROL[rol]}</span>
                    </div>
                </div>

                <button type="button" className="fh-foot-link is-soon" aria-disabled="true"
                    data-proximamente="dentro">
                    <Settings size={22} aria-hidden="true" />
                    <span>Configuraciones</span>
                    <span className="visually-hidden"> (próximamente)</span>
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
