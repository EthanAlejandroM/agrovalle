export interface Banner {
    src: string;
    alt: string;
}

// Los banners todavía no redirigen a ninguna parte, por eso son solo imágenes.

export const BANNERS_AGRICULTOR: Banner[] = [
    { src: "/assets/inicio/banners/agricultor-1.webp", alt: "Consulta el alza de precios de productos agrícolas a nivel nacional" },
    { src: "/assets/inicio/banners/agricultor-2.webp", alt: "Planta tu futuro" },
    { src: "/assets/inicio/banners/agricultor-3.webp", alt: "Frescura y calidad en tus manos" },
    { src: "/assets/inicio/banners/agricultor-4.webp", alt: "Buenos agricultores, buenas cosechas" },
];

/** Banners del inicio del comprador, en el orden del diseño. */
export const BANNERS_COMPRADOR: Banner[] = [
    { src: "/assets/inicio/banners/comprador-organicos.jpg", alt: "Los mejores productos orgánicos a la puerta de tu casa" },
    { src: "/assets/inicio/banners/comprador-cosechado.webp", alt: "Cosechado con pureza, servido con amor" },
    { src: "/assets/inicio/banners/comprador-frescos.jpg", alt: "¿Estás buscando productos frescos? ¡Aquí está lo que necesitas!" },
    { src: "/assets/inicio/banners/comprador-alza-precios.webp", alt: "Consulta el alza de precios de productos agrícolas a nivel nacional" },
];
