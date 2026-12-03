import { useRef } from "react";
import { ChevronLeft, ChevronRight } from "lucide-react";

import { BANNERS_AGRICULTOR, type Banner } from "../../constants/banners";

const MARGEN = 4; // tolerancia en px al comparar posiciones de scroll

interface BannerCarouselProps {
    banners?: Banner[];
    /** Banners de borde a borde, justo debajo de la franja de ofertas (inicio del comprador). */
    pegados?: boolean;
}

function BannerCarousel({ banners = BANNERS_AGRICULTOR, pegados = false }: BannerCarouselProps) {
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
            className={`fh-banners${pegados ? " fh-banners--pegados" : ""}`}
            aria-roledescription="carrusel"
            aria-label="Anuncios destacados"
        >
            <ul className="fh-banners__track" ref={pistaRef}>
                {banners.map((banner) => (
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
