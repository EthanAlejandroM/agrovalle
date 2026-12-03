import { useEffect, useRef } from "react";
import { RefreshCw, Trash2 } from "lucide-react";

import { TIPOS_IMAGEN } from "../../schemas/productoSchemas";

interface ImagePickerProps {
    id: string;
    /** Archivo elegido; todavía no se ha subido. */
    archivo?: File;
    /** Imagen que ya tiene el producto (edición); se muestra mientras no se elija otra. */
    urlActual?: string;
    onCambiar: (archivo: File | undefined) => void;
    /** Ref del formulario (React Hook Form) para enfocar el campo cuando tiene un error. */
    campoRef?: (elemento: HTMLInputElement | null) => void;
    error?: string;
    deshabilitado?: boolean;
}

/**
 * Selector de la imagen del producto con vista previa. Solo elige el archivo: la subida a
 * Supabase Storage (POST /productos/imagenes) se hace al publicar o al guardar, para no dejar
 * imágenes huérfanas si la persona cancela. En la edición muestra la imagen actual (`urlActual`)
 * con el botón «Editar imagen del producto».
 */
function ImagePicker({ id, archivo, urlActual, onCambiar, campoRef, error, deshabilitado }: ImagePickerProps) {
    const inputRef = useRef<HTMLInputElement>(null);
    const vistaPreviaRef = useRef<HTMLImageElement>(null);

    // La vista previa usa una URL temporal del archivo, que se libera al cambiarlo o al salir.
    useEffect(() => {
        if (!archivo || !vistaPreviaRef.current) return;
        const url = URL.createObjectURL(archivo);
        vistaPreviaRef.current.src = url;
        return () => URL.revokeObjectURL(url);
    }, [archivo]);

    const hayImagen = Boolean(archivo || urlActual);
    const elegir = () => inputRef.current?.click();

    return (
        <div className={`pf-image${error ? " pf-image--error" : ""}`}>
            <input
                ref={(elemento) => {
                    inputRef.current = elemento;
                    campoRef?.(elemento);
                }}
                id={id}
                type="file"
                accept={TIPOS_IMAGEN.join(",")}
                className="pf-visually-hidden"
                disabled={deshabilitado}
                aria-invalid={error ? true : undefined}
                aria-describedby={error ? `${id}-error` : `${id}-ayuda`}
                onChange={(e) => {
                    const elegido = e.target.files?.[0];
                    // Se limpia para que volver a elegir el mismo archivo dispare onChange.
                    e.target.value = "";
                    if (elegido) onCambiar(elegido);
                }}
            />

            {hayImagen ? (
                <div className="pf-image__preview">
                    {archivo ? (
                        <img ref={vistaPreviaRef} alt="Vista previa de la imagen del producto" />
                    ) : (
                        <img src={urlActual} alt="Imagen actual del producto" />
                    )}
                    <div className="pf-image__actions">
                        {archivo ? (
                            <>
                                <button type="button" onClick={elegir} disabled={deshabilitado}>
                                    <RefreshCw size={16} aria-hidden="true" />
                                    Cambiar
                                </button>
                                <button
                                    type="button"
                                    onClick={() => onCambiar(undefined)}
                                    disabled={deshabilitado}
                                >
                                    <Trash2 size={16} aria-hidden="true" />
                                    {urlActual ? "Dejar la imagen actual" : "Quitar"}
                                </button>
                            </>
                        ) : (
                            // Edición: el producto ya tiene imagen; botón rojo del diseño.
                            <button
                                type="button"
                                className="pf-image__button"
                                onClick={elegir}
                                disabled={deshabilitado}
                            >
                                Editar imagen del producto
                            </button>
                        )}
                    </div>
                </div>
            ) : (
                <label htmlFor={id} className="pf-image__button">
                    Insertar imagen del producto
                </label>
            )}

            <div className="pf-image__info">
                <p id={`${id}-ayuda`} className="pf-help">JPG, PNG o WEBP de máximo 5 MB.</p>
                {error && (
                    <p id={`${id}-error`} className="field-error" role="alert">{error}</p>
                )}
            </div>
        </div>
    );
}

export default ImagePicker;
