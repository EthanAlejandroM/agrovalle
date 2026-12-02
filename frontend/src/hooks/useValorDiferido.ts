import { useEffect, useState } from "react";

/**
 * Devuelve `valor` solo cuando deja de cambiar durante `espera` ms.
 * Sirve para no consultar el backend con cada tecla.
 */
export function useValorDiferido<T>(valor: T, espera = 400): T {
    const [diferido, setDiferido] = useState(valor);

    useEffect(() => {
        const temporizador = window.setTimeout(() => setDiferido(valor), espera);
        return () => window.clearTimeout(temporizador);
    }, [valor, espera]);

    return diferido;
}
