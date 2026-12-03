import { z } from "zod";

import { UNIDADES_MEDIDA } from "../constants/unidades";

/** Máximo de las columnas numeric(10,2). */
const MAXIMO_NUMERICO = 100_000_000;

export const TAMANO_MAXIMO_IMAGEN = 5 * 1024 * 1024;
export const TIPOS_IMAGEN = ["image/jpeg", "image/png", "image/webp"];

/** Hoy en la zona horaria local, como "AAAA-MM-DD". */
export function hoyLocal(): string {
    const ahora = new Date();
    const mes = String(ahora.getMonth() + 1).padStart(2, "0");
    const dia = String(ahora.getDate()).padStart(2, "0");
    return `${ahora.getFullYear()}-${mes}-${dia}`;
}

const numeroPositivo = (obligatorio: string) =>
    z
        .string()
        .trim()
        .min(1, obligatorio)
        .regex(/^\d+([.,]\d{1,2})?$/, "Ingresa un número sin puntos de miles y con máximo 2 decimales")
        .transform((valor) => Number(valor.replace(",", ".")))
        .refine((valor) => valor > 0, "Debe ser mayor que cero")
        .refine((valor) => valor < MAXIMO_NUMERICO, "El valor es demasiado grande");

const texto = (obligatorio: string, maximo: number) =>
    z.string().trim().min(1, obligatorio).max(maximo, `Máximo ${maximo} caracteres`);

/** Mismas reglas de POST /api/v1/productos. */
export const publicarProductoSchema = z
    .object({
        nombre: texto("El nombre del producto es obligatorio", 100),
        tipoProducto: texto("El tipo de producto es obligatorio", 100),

        categoriaId: z
            .string()
            .min(1, "Selecciona una categoría")
            .transform(Number),

        unidadMedida: z.enum(UNIDADES_MEDIDA, { error: "Selecciona una unidad de medida" }),

        precio: numeroPositivo("El precio es obligatorio"),

        imagen: z
            .custom<File>((valor) => valor instanceof File, "Selecciona una imagen del producto")
            .refine((archivo) => TIPOS_IMAGEN.includes(archivo.type), "La imagen debe ser JPG, PNG o WEBP")
            .refine((archivo) => archivo.size <= TAMANO_MAXIMO_IMAGEN, "La imagen no puede superar 5 MB"),

        fechaCosecha: z
            .string()
            .min(1, "La fecha de cosecha es obligatoria")
            .refine((fecha) => fecha <= hoyLocal(), "La fecha de cosecha no puede ser posterior a hoy"),

        cantidadProducida: numeroPositivo("La cantidad producida es obligatoria"),
        cantidadDisponible: numeroPositivo("La cantidad disponible es obligatoria"),

        ubicacionLote: texto("La ubicación del lote es obligatoria", 255),
    })
    .refine((datos) => datos.cantidadDisponible <= datos.cantidadProducida, {
        message: "No puede superar la cantidad producida",
        path: ["cantidadDisponible"],
        // Se revisa en cuanto las dos cantidades son válidas, aunque falten otros campos.
        when: (payload) =>
            !payload.issues.some((issue) =>
                ["cantidadProducida", "cantidadDisponible"].includes(String(issue.path?.[0]))
            ),
    });

export type PublicarProductoInput = z.input<typeof publicarProductoSchema>;
export type PublicarProductoOutput = z.output<typeof publicarProductoSchema>;

/** Del producto solo se editan precio e imagen; el lote abierto se valida con `validarLote`. */
export const editarProductoSchema = z.object({
    precio: numeroPositivo("El precio es obligatorio"),
    imagen: z
        .custom<File | undefined>((valor) => valor === undefined || valor instanceof File)
        .refine((archivo) => !archivo || TIPOS_IMAGEN.includes(archivo.type), "La imagen debe ser JPG, PNG o WEBP")
        .refine((archivo) => !archivo || archivo.size <= TAMANO_MAXIMO_IMAGEN, "La imagen no puede superar 5 MB"),
    loteDisponible: z.string(),
    loteProducida: z.string(),
    loteFecha: z.string(),
});

export type EditarProductoInput = z.input<typeof editarProductoSchema>;
export type EditarProductoOutput = z.output<typeof editarProductoSchema>;

type CampoLote = "loteDisponible" | "loteProducida" | "loteFecha";

export interface ErrorLote {
    campo: CampoLote;
    mensaje: string;
}

export interface CambiosLote {
    cantidadDisponible?: number;
    cantidadProducida?: number;
    fechaCosecha?: string;
}

function leerCantidad(texto: string): number | null {
    const limpio = texto.trim();
    if (!/^\d+([.,]\d{1,2})?$/.test(limpio)) return null;
    return Number(limpio.replace(",", "."));
}

/** Valida el lote abierto con las reglas del backend según su estado y devuelve lo que cambió. */
export function validarLote(
    lote: { estado: "DISPONIBLE" | "AGOTADO"; cantidadProducida: number; cantidadDisponible: number; fechaCosecha: string },
    valores: { loteDisponible: string; loteProducida: string; loteFecha: string }
): { errores: ErrorLote[]; cambios: CambiosLote | null } {
    const errores: ErrorLote[] = [];
    const disponible = leerCantidad(valores.loteDisponible);

    if (lote.estado === "DISPONIBLE") {
        if (valores.loteDisponible.trim() === "") {
            errores.push({ campo: "loteDisponible", mensaje: "La cantidad disponible es obligatoria" });
        } else if (disponible === null) {
            errores.push({ campo: "loteDisponible", mensaje: "Ingresa un número con máximo 2 decimales" });
        } else if (disponible > lote.cantidadProducida) {
            errores.push({ campo: "loteDisponible", mensaje: "No puede superar la cantidad producida" });
        }
        if (errores.length > 0 || disponible === lote.cantidadDisponible) return { errores, cambios: null };
        return { errores, cambios: { cantidadDisponible: disponible! } };
    }

    // Lote AGOTADO: sin cantidad disponible escrita, no hay cambios.
    const producida = leerCantidad(valores.loteProducida);
    const nadaCambio =
        valores.loteDisponible.trim() === "" &&
        producida === lote.cantidadProducida &&
        valores.loteFecha === lote.fechaCosecha;
    if (nadaCambio) return { errores, cambios: null };

    if (valores.loteProducida.trim() === "") {
        errores.push({ campo: "loteProducida", mensaje: "La cantidad producida es obligatoria" });
    } else if (producida === null) {
        errores.push({ campo: "loteProducida", mensaje: "Ingresa un número con máximo 2 decimales" });
    } else if (producida <= 0) {
        errores.push({ campo: "loteProducida", mensaje: "Debe ser mayor que cero" });
    }

    if (valores.loteDisponible.trim() === "") {
        errores.push({ campo: "loteDisponible", mensaje: "Para reabastecer el lote ingresa la cantidad disponible" });
    } else if (disponible === null) {
        errores.push({ campo: "loteDisponible", mensaje: "Ingresa un número con máximo 2 decimales" });
    } else if (disponible <= 0) {
        errores.push({ campo: "loteDisponible", mensaje: "Debe ser mayor que cero para reabastecer el lote" });
    } else if (producida !== null && producida > 0 && disponible > producida) {
        errores.push({ campo: "loteDisponible", mensaje: "No puede superar la cantidad producida" });
    }

    if (valores.loteFecha === "") {
        errores.push({ campo: "loteFecha", mensaje: "La fecha de cosecha es obligatoria" });
    } else if (valores.loteFecha > hoyLocal()) {
        errores.push({ campo: "loteFecha", mensaje: "La fecha de cosecha no puede ser posterior a hoy" });
    }

    if (errores.length > 0) return { errores, cambios: null };

    const cambios: CambiosLote = { cantidadDisponible: disponible! };
    if (producida !== lote.cantidadProducida) cambios.cantidadProducida = producida!;
    if (valores.loteFecha !== lote.fechaCosecha) cambios.fechaCosecha = valores.loteFecha;
    return { errores, cambios };
}
