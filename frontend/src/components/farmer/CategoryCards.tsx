const CATEGORIAS = [
    { id: "legumbres", texto: "Legumbres y cereales", imagen: "legumbres-cereales.webp" },
    { id: "cafe", texto: "Café y Cacao", imagen: "cafe-cacao.webp" },
    { id: "frutos-secos", texto: "Frutos secos y semillas", imagen: "frutos-secos-semillas.webp" },
    { id: "procesados", texto: "Procesados y conservas", imagen: "procesados-conservas.webp" },
    { id: "verduras", texto: "Verduras", imagen: "verduras.webp" },
    { id: "frutas", texto: "Frutas", imagen: "frutas.webp" },
    { id: "especias", texto: "Especias y hierbas", imagen: "especias-hierbas.webp" },
];

/** Tarjetas de categoría. TODO: filtrar productos por categoría cuando haya productos publicados. */
function CategoryCards() {
    return (
        <ul className="fh-cats" aria-label="Categorías de productos">
            {CATEGORIAS.map((categoria) => (
                <li key={categoria.id}>
                    <button type="button" className="fh-cat">
                        <img
                            src={`/assets/inicio/categorias/${categoria.imagen}`}
                            alt=""
                            width={72}
                            height={56}
                        />
                        <span>{categoria.texto}</span>
                    </button>
                </li>
            ))}
        </ul>
    );
}

export default CategoryCards;
