import type { Ref } from "react";
import { Bell, Headset, Menu, Search } from "lucide-react";

// Con `true` se muestra el punto rojo de notificaciones del diseño.
const HAY_NOTIFICACIONES = false;

interface FarmerTopBarProps {
    menuAbierto: boolean;
    onMostrarMenu: () => void;
    mostrarMenuRef?: Ref<HTMLButtonElement>;
    /** Sin `onBuscar` no hay buscador. */
    busqueda?: string;
    onBuscar?: (valor: string) => void;
    saludo?: string;
}

function FarmerTopBar({ menuAbierto, onMostrarMenu, mostrarMenuRef, busqueda, onBuscar, saludo }: FarmerTopBarProps) {
    return (
        <header className="fh-topbar">
            {!menuAbierto && (
                <button
                    ref={mostrarMenuRef}
                    type="button"
                    className="fh-icon-btn"
                    onClick={onMostrarMenu}
                    aria-label="Mostrar menú"
                    aria-controls="fh-sidebar"
                    aria-expanded={false}
                >
                    <Menu size={30} strokeWidth={2.5} aria-hidden="true" />
                </button>
            )}

            {saludo && <h1 className="fh-topbar__greeting">{saludo}</h1>}

            {onBuscar ? (
                <form
                    role="search"
                    className="fh-search"
                    onSubmit={(event) => event.preventDefault()}
                >
                    <Search size={20} strokeWidth={2.5} aria-hidden="true" />
                    <input
                        type="search"
                        name="busqueda"
                        value={busqueda}
                        onChange={(e) => onBuscar(e.target.value)}
                        placeholder="Verduras..."
                        aria-label="Buscar productos"
                        maxLength={100}
                        autoComplete="off"
                    />
                </form>
            ) : (
                <span className="fh-topbar__spacer" />
            )}

            {/* Notificaciones y asesor: pendientes de desarrollo. */}
            <button type="button" className="fh-icon-btn" aria-label="Notificaciones">
                <Bell size={28} fill="currentColor" aria-hidden="true" />
                {HAY_NOTIFICACIONES && <span className="fh-icon-btn__dot" aria-hidden="true" />}
            </button>
            <button type="button" className="fh-icon-btn" aria-label="Hablar con un asesor">
                <Headset size={30} strokeWidth={2.25} aria-hidden="true" />
            </button>
        </header>
    );
}

export default FarmerTopBar;
