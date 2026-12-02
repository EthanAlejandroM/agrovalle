/** Órdenes que acepta GET /api/v1/catalogo (cualquier otro valor responde 400). */
export type OrdenCatalogo = "nombre_asc" | "nombre_desc" | "precio_asc" | "precio_desc";

/** Unidades de medida del backend (enum UnidadMedida). */
export type UnidadMedida =
    | "KILOGRAMO"
    | "GRAMO"
    | "TONELADA"
    | "ARROBA"
    | "BULTO"
    | "LITRO"
    | "MILILITRO"
    | "GALON"
    | "UNIDAD";

/** Producto del catálogo tal como lo devuelve el backend (ProductoCatalogoRespuesta, HU-20). */
export interface ProductoCatalogo {
    idProducto: number;
    nombre: string;
    tipoProducto: string;
    idCategoria: number;
    categoria: string;
    /** Precio por unidad de medida, en COP. */
    precio: number;
    unidadMedida: UnidadMedida;
    /** Municipio del agricultor (usuario.ubicacion_valle). */
    municipio: string;
    /** Suma de los lotes con existencias, en la unidad de medida del producto. */
    cantidadDisponible: number;
    nombreAgricultor: string;
    imagen: string;
    /** true solo para compradores: el agricultor ve el catálogo, pero no compra. */
    puedeComprar: boolean;
}

/** Página genérica del backend (PaginaRespuesta). `pagina` empieza en 0. */
export interface PaginaRespuesta<T> {
    contenido: T[];
    pagina: number;
    tamano: number;
    totalElementos: number;
    totalPaginas: number;
}

/** Parámetros de consulta del catálogo. Los vacíos no se envían. */
export interface ConsultaCatalogo {
    /** Página desde 0. */
    pagina: number;
    /** De 1 a 50. */
    tamano: number;
    idCategoria?: number;
    municipio?: string;
    texto?: string;
    orden?: OrdenCatalogo;
}
