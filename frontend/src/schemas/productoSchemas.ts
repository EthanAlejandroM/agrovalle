import { z } from "zod";

import { UNIDADES_MEDIDA } from "../constants/unidades";

/** Máximo que guardan las columnas numeric(10,2) de precio y cantidades. */
const MAXIMO_NUMERICO = 100_000_000;

/** Igual que el backend (T-02.15). */
export const TAMANO_MAXIMO_IMAGEN = 5 * 1024 * 1024;
export const TIPOS_IMAGEN = ["image/jpeg", "image/png", "image/webp"];

/** Fecha de hoy en la zona horaria de la persona, como "AAAA-MM-DD" (formato de <input type="date">). */
export function hoyLocal(): string {
    const ahora = new Date();
    const mes = String(ahora.getMonth() + 1).padStart(2, "0");
    const dia = String(ahora.getDate()).padStart(2, "0");
    return `${ahora.getFullYear()}-${mes}-${dia}`;
}

/** Número mayor que 0 con máximo 2 decimales; acepta coma o punto decimal. */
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

/**
 * Formulario «Publicar nuevo producto» (T-02.12): las mismas reglas de POST /api/v1/productos,
 * para que el agricultor no envíe datos que el backend va a rechazar.
 */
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
            // "AAAA-MM-DD" se compara bien como texto.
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
