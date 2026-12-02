/**
 * Categorías que se muestran en el inicio, en el orden del diseño de Canva.
 *
 * `idCategoria` debe coincidir con el "Id_categoria" de la tabla categoria_producto,
 * porque el catálogo filtra por ese id (GET /api/v1/catalogo?idCategoria=...).
 * Si un id no existe, el backend responde 404 CATEGORIA_NO_ENCONTRADA y el inicio
 * lo informa sin romperse.
 */
export const CATEGORIAS = [
    { idCategoria: 3, texto: "Legumbres y cereales", imagen: "legumbres-cereales.webp" }, // Legumbres y Granos
    { idCategoria: 6, texto: "Café y Cacao", imagen: "cafe-cacao.webp" }, // Café, Cacao y Té
    { idCategoria: 5, texto: "Frutos secos y semillas", imagen: "frutos-secos-semillas.webp" },
    { idCategoria: 7, texto: "Procesados y conservas", imagen: "procesados-conservas.webp" }, // Alimentos Procesados y Conservas
    { idCategoria: 2, texto: "Verduras", imagen: "verduras.webp" }, // Verduras y Hortalizas
    { idCategoria: 1, texto: "Frutas", imagen: "frutas.webp" }, // Frutas Frescas
    { idCategoria: 4, texto: "Especias y hierbas", imagen: "especias-hierbas.webp" }, // Hierbas y Especias
] as const;
