import { useRef } from "react";
import { ChevronLeft, ChevronRight } from "lucide-react";

// Los banners todavía no redirigen a ninguna parte, por eso son solo imágenes.
const BANNERS = [
    { src: "/assets/inicio/banners/agricultor-1.webp", alt: "Consulta el alza de precios de productos agrícolas a nivel nacional" },
    { src: "/assets/inicio/banners/agricultor-2.webp", alt: "Planta tu futuro" },
    { src: "/assets/inicio/banners/agricultor-3.webp", alt: "Frescura y calidad en tus manos" },
    { src: "/assets/inicio/banners/agricultor-4.webp", alt: "Buenos agricultores, buenas cosechas" },
];

const MARGEN = 4; // tolerancia en px al comparar posiciones de scroll

function BannerCarousel() {
    const pistaRef = useRef<HTMLUListElement>(null);

    /** Avanza o retrocede un banner. Al llegar al final vuelve al otro extremo. */
    function mover(direccion: 1 | -1) {
        const pista = pistaRef.current;
        if (!pista) return;

        const items = Array.from(pista.children) as HTMLElement[];
        const actual = pista.scrollLeft;
        const maximo = pista.scrollWidth - pista.clientWidth;

        let destino: number;
        if (direccion === 1) {
            destino =
                actual >= maximo - MARGEN
                    ? 0
                    : items.find((i) => i.offsetLeft > actual + MARGEN)?.offsetLeft ?? maximo;
        } else {
            destino =
                actual <= MARGEN
                    ? maximo
                    : [...items].reverse().find((i) => i.offsetLeft < actual - MARGEN)?.offsetLeft ?? 0;
        }

        const sinAnimacion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
        pista.scrollTo({ left: Math.min(destino, maximo), behavior: sinAnimacion ? "auto" : "smooth" });
    }

    return (
        <section
            className="fh-banners"
            aria-roledescription="carrusel"
            aria-label="Anuncios destacados"
        >
            <ul className="fh-banners__track" ref={pistaRef}>
                {BANNERS.map((banner) => (
                    <li key={banner.src} className="fh-banners__item">
                        <img src={banner.src} alt={banner.alt} draggable={false} />
                    </li>
                ))}
            </ul>

            <button
                type="button"
                className="fh-arrow fh-arrow--prev"
                onClick={() => mover(-1)}
                aria-label="Banner anterior"
            >
                <ChevronLeft size={28} strokeWidth={3.25} aria-hidden="true" />
            </button>
            <button
                type="button"
                className="fh-arrow fh-arrow--next"
                onClick={() => mover(1)}
                aria-label="Banner siguiente"
            >
                <ChevronRight size={28} strokeWidth={3.25} aria-hidden="true" />
            </button>
        </section>
    );
}

export default BannerCarousel;
