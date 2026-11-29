import { Plus } from "lucide-react";

/**
 * Botón flotante "+" fijo en la esquina inferior derecha.
 * El texto "Publicar nuevo producto" aparece solo al pasar el mouse (o al enfocarlo con teclado).
 * TODO: navegar al formulario de publicación cuando exista (HU20).
 */
function PublishFab() {
    return (
        <div className="fh-fab">
            <button type="button" className="fh-fab__btn">
                <span className="fh-fab__label">Publicar nuevo producto</span>
                <span className="fh-fab__plus" aria-hidden="true">
                    <Plus size={32} strokeWidth={3.25} />
                </span>
            </button>
        </div>
    );
}

export default PublishFab;
