import { Plus } from "lucide-react";
import { Link } from "react-router-dom";

/** Botón flotante «+»; el texto aparece al pasar el mouse o con el teclado. */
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
