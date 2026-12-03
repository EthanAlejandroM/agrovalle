import { Plus } from "lucide-react";
import { Link } from "react-router-dom";

/**
 * Botón flotante "+" fijo en la esquina inferior derecha, en el inicio y el inventario del agricultor.
 * El texto "Publicar nuevo producto" aparece solo al pasar el mouse (o al enfocarlo con teclado).
 * Abre el formulario de publicación (T-02.14).
 */
function PublishFab() {
    return (
        <div className="fh-fab">
            <Link to="/inventario/publicar" className="fh-fab__btn">
                <span className="fh-fab__label">Publicar nuevo producto</span>
                <span className="fh-fab__plus" aria-hidden="true">
                    <Plus size={32} strokeWidth={3.25} />
                </span>
            </Link>
        </div>
    );
}

export default PublishFab;
