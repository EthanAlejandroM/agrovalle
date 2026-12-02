import { CATEGORIAS } from "../../constants/categorias";

interface CategoryCardsProps {
    /** Categoría activa; sin valor se muestran todas. */
    seleccionada?: number;
    /** Al tocar la categoría activa se quita el filtro. */
    onSeleccionar: (idCategoria: number | undefined) => void;
}

function CategoryCards({ seleccionada, onSeleccionar }: CategoryCardsProps) {
    return (
        <ul className="fh-cats" aria-label="Filtrar por categoría">
            {CATEGORIAS.map((categoria) => {
                const activa = categoria.idCategoria === seleccionada;
                return (
                    <li key={categoria.idCategoria}>
                        <button
                            type="button"
                            className={`fh-cat${activa ? " is-active" : ""}`}
                            aria-pressed={activa}
                            onClick={() => onSeleccionar(activa ? undefined : categoria.idCategoria)}
                        >
                            <img
                                src={`/assets/inicio/categorias/${categoria.imagen}`}
                                alt=""
                                width={72}
                                height={56}
                            />
                            <span>{categoria.texto}</span>
                        </button>
                    </li>
                );
            })}
        </ul>
    );
}

export default CategoryCards;
