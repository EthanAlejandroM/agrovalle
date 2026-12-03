import { useSyncExternalStore } from "react";

export interface Aviso {
    id: number;
    tipo: "exito" | "error";
    texto: string;
}

const DURACION_MS = { exito: 2500, error: 4500 };

let avisos: Aviso[] = [];
let siguienteId = 1;
const suscriptores = new Set<() => void>();

function publicar(lista: Aviso[]) {
    avisos = lista;
    suscriptores.forEach((avisar) => avisar());
}

/** Avisos breves que se cierran solos. */
export const avisosStore = {
    mostrar(tipo: Aviso["tipo"], texto: string) {
        const aviso = { id: siguienteId++, tipo, texto };
        publicar([...avisos, aviso].slice(-3));
        window.setTimeout(() => avisosStore.cerrar(aviso.id), DURACION_MS[tipo]);
    },
    cerrar(id: number) {
        publicar(avisos.filter((a) => a.id !== id));
    },
};

export function useAvisos(): Aviso[] {
    return useSyncExternalStore(
        (avisar) => {
            suscriptores.add(avisar);
            return () => suscriptores.delete(avisar);
        },
        () => avisos
    );
}
