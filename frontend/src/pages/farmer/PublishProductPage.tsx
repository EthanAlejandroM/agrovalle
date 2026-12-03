import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import { CircleAlert, MapPin } from "lucide-react";
import { Controller, useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";

import FormField from "../../components/auth/FormField";
import ImagePicker from "../../components/farmer/ImagePicker";
import { CATEGORIAS } from "../../constants/categorias";
import { UNIDADES_MEDIDA } from "../../constants/unidades";
import {
    hoyLocal,
    publicarProductoSchema,
    type PublicarProductoInput,
    type PublicarProductoOutput,
} from "../../schemas/productoSchemas";
import { parseApiError, type ApiErrorInfo } from "../../services/api";
import { productoService } from "../../services/productoService";
import { nombreConTipo, nombreUnidad, simboloUnidad } from "../../utils/formato";
import { clearToken, getSession } from "../../utils/session";
import "../../styles/product-form.css";

type Campo = keyof PublicarProductoInput;

/** Campos que el backend puede señalar en VALIDACION_FALLIDA y que existen en el formulario. */
const CAMPOS_API: Campo[] = [
    "categoriaId", "nombre", "tipoProducto", "unidadMedida", "precio",
    "fechaCosecha", "cantidadProducida", "cantidadDisponible", "ubicacionLote",
];

/** Categorías en orden alfabético para la lista desplegable. */
const CATEGORIAS_ORDENADAS = [...CATEGORIAS].sort((a, b) => a.texto.localeCompare(b.texto, "es"));

type Paso = "imagen" | "producto";

/** Etiqueta con el asterisco rojo de campo obligatorio del diseño. */
const obligatorio = (texto: string) => (
    <>
        {texto} <span className="pf-required" aria-hidden="true">*</span>
    </>
);

/**
 * «Publicar nuevo producto» (T-02.11 a T-02.14, complemento de HU-02), según el diseño:
 * información general del producto e información de su primer lote.
 *
 * Al publicar, primero sube la imagen (POST /productos/imagenes) y después registra el producto
 * con la URL (POST /productos). El código y el estado del lote los asigna el backend.
 */
function PublishProductPage() {
    const navigate = useNavigate();
    const [errorGeneral, setErrorGeneral] = useState<string | null>(null);
    const [paso, setPaso] = useState<Paso | null>(null);
    const avisoRef = useRef<HTMLParagraphElement>(null);

    // Si la imagen ya se subió y falla el registro del producto, al reintentar no se sube otra vez.
    const [imagenSubida, setImagenSubida] = useState<{ archivo: File; url: string } | null>(null);

    // Lleva la vista hasta el aviso general cuando aparece.
    useEffect(() => {
        if (errorGeneral) avisoRef.current?.scrollIntoView({ behavior: "smooth", block: "center" });
    }, [errorGeneral]);

    const {
        register,
        control,
        handleSubmit,
        setError,
        formState: { errors, isSubmitting, isDirty },
    } = useForm<PublicarProductoInput, unknown, PublicarProductoOutput>({
        resolver: zodResolver(publicarProductoSchema),
        defaultValues: {
            nombre: "",
            tipoProducto: "",
            categoriaId: "",
            precio: "",
            fechaCosecha: "",
            cantidadProducida: "",
            cantidadDisponible: "",
            ubicacionLote: "",
        },
    });

    const mostrarErrorGeneral = (mensaje: string) => setErrorGeneral(mensaje);

    const marcar = (campo: Campo, mensaje: string) =>
        setError(campo, { message: mensaje }, { shouldFocus: true });

    const manejarError = (error: ApiErrorInfo) => {
        switch (error.codigo) {
            case "IMAGEN_INVALIDA":
            case "IMAGEN_DEMASIADO_GRANDE":
                return marcar("imagen", error.mensaje);
            case "ALMACENAMIENTO_NO_DISPONIBLE":
                return mostrarErrorGeneral(
                    "No pudimos subir la imagen en este momento. Inténtalo de nuevo en unos minutos."
                );
            case "FECHA_COSECHA_INVALIDA":
                return marcar("fechaCosecha", error.mensaje);
            case "CANTIDAD_LOTE_INVALIDA":
                return marcar(
                    error.mensaje.includes("producida debe") ? "cantidadProducida" : "cantidadDisponible",
                    error.mensaje
                );
            case "CATEGORIA_NO_ENCONTRADA":
                return marcar("categoriaId", "Esta categoría todavía no está disponible");
            case "ROL_AGRICULTOR_INVALIDO":
            case "AGRICULTOR_NO_AUTORIZADO":
                return mostrarErrorGeneral("Solo los agricultores pueden publicar productos.");
        }

        if (error.codigo === "VALIDACION_FALLIDA" && error.errores.length > 0) {
            const conCampo = error.errores.filter(({ campo }) => (CAMPOS_API as string[]).includes(campo));
            conCampo.forEach(({ campo, mensaje }) => setError(campo as Campo, { message: mensaje }));
            if (conCampo.length < error.errores.length) mostrarErrorGeneral(error.mensaje);
            return;
        }

        mostrarErrorGeneral(
            error.status === 0 ? error.mensaje : "No pudimos publicar el producto. Inténtalo de nuevo."
        );
    };

    const onSubmit = async (valores: PublicarProductoOutput) => {
        setErrorGeneral(null);

        const session = getSession();
        if (!session) {
            navigate("/login", { replace: true });
            return;
        }
        if (session.id === undefined) {
            mostrarErrorGeneral("Tu sesión está desactualizada. Cierra sesión e ingresa de nuevo.");
            return;
        }

        try {
            setPaso("imagen");
            let url = imagenSubida?.archivo === valores.imagen ? imagenSubida.url : null;
            if (!url) {
                url = await productoService.subirImagen(valores.imagen);
                setImagenSubida({ archivo: valores.imagen, url });
            }

            setPaso("producto");
            await productoService.publicar({
                categoriaId: valores.categoriaId,
                agricultorId: session.id,
                nombre: valores.nombre,
                tipoProducto: valores.tipoProducto,
                unidadMedida: valores.unidadMedida,
                precio: valores.precio,
                imagen: url,
                fechaCosecha: valores.fechaCosecha,
                cantidadProducida: valores.cantidadProducida,
                cantidadDisponible: valores.cantidadDisponible,
                ubicacionLote: valores.ubicacionLote,
            });

            const publicado = nombreConTipo(valores.nombre, valores.tipoProducto);
            navigate("/inventario", { replace: true, state: { publicado } });
        } catch (error) {
            const apiError = parseApiError(error);
            if (apiError.status === 401) {
                clearToken();
                navigate("/login", { replace: true });
                return;
            }
            manejarError(apiError);
        } finally {
            setPaso(null);
        }
    };

    // Si se llegó desde el inicio o el inventario, vuelve allí; con el enlace directo, al inventario.
    const volver = () => {
        const indice = (window.history.state as { idx?: number } | null)?.idx ?? 0;
        if (indice > 0) navigate(-1);
        else navigate("/inventario");
    };

    const cancelar = () => {
        if (isDirty && !window.confirm("¿Quieres salir sin publicar? Se perderán los datos ingresados.")) {
            return;
        }
        volver();
    };

    const describe = (campo: Campo) => ({
        "aria-required": true as const,
        "aria-invalid": errors[campo] ? (true as const) : undefined,
        "aria-describedby": errors[campo] ? `${campo}-error` : undefined,
    });

    const textoBoton =
        paso === "imagen" ? "Subiendo imagen…" : paso === "producto" || isSubmitting ? "Publicando…" : "Publicar";

    return (
        <div className="pf">
            <header className="pf-header">
                <h1 className="pf-title">Publicar nuevo producto</h1>
                <img
                    src="/assets/logo-agrovalle.png"
                    alt="AgroValle Connect"
                    className="pf-logo"
                    width={153}
                    height={203}
                />
            </header>

            <main className="pf-main">
                <p className="pf-subtitle">
                    Completa los datos requeridos para registrar tu producto con un lote.
                </p>

                {errorGeneral && (
                    <p ref={avisoRef} className="pf-notice" role="alert">{errorGeneral}</p>
                )}

                <form onSubmit={handleSubmit(onSubmit)} noValidate aria-busy={isSubmitting}>
                    <fieldset className="pf-section" disabled={isSubmitting}>
                        <legend className="pf-section__title">
                            Información general: <span className="pf-required" aria-hidden="true">*</span>
                        </legend>

                        <div className="pf-grid">
                            <FormField id="nombre" label={obligatorio("Nombre del producto:")} error={errors.nombre?.message}>
                                <input id="nombre" type="text" placeholder="Ej. papa, tomate, cebolla"
                                    {...describe("nombre")} {...register("nombre")} />
                            </FormField>

                            <FormField id="categoriaId" label={obligatorio("Categoría del producto:")}
                                error={errors.categoriaId?.message}>
                                <select id="categoriaId" {...describe("categoriaId")} {...register("categoriaId")}>
                                    <option value="" disabled>Ej. Verduras, Cereales, Frutas</option>
                                    {CATEGORIAS_ORDENADAS.map((c) => (
                                        <option key={c.idCategoria} value={c.idCategoria}>{c.texto}</option>
                                    ))}
                                </select>
                            </FormField>

                            <FormField id="tipoProducto" label={obligatorio("Tipo de producto:")}
                                error={errors.tipoProducto?.message}>
                                <input id="tipoProducto" type="text" placeholder="Ej. capira, chonto, larga"
                                    {...describe("tipoProducto")} {...register("tipoProducto")} />
                            </FormField>

                            <FormField id="unidadMedida" label={obligatorio("Unidad de medida:")}
                                error={errors.unidadMedida?.message}>
                                <select id="unidadMedida" defaultValue=""
                                    {...describe("unidadMedida")} {...register("unidadMedida")}>
                                    <option value="" disabled>Ej. Kilogramos, toneladas, arrobas</option>
                                    {UNIDADES_MEDIDA.map((u) => (
                                        <option key={u} value={u}>{nombreUnidad(u)} ({simboloUnidad(u)})</option>
                                    ))}
                                </select>
                            </FormField>

                            <FormField id="precio" label={obligatorio("Precio por unidad ($ COP):")} error={errors.precio?.message}>
                                <input id="precio" type="text" inputMode="decimal" placeholder="Ej. 5000"
                                    {...describe("precio")} {...register("precio")} />
                            </FormField>

                            <div className="form-group pf-grid__image">
                                <Controller
                                    control={control}
                                    name="imagen"
                                    render={({ field }) => (
                                        <ImagePicker
                                            id="imagen"
                                            archivo={field.value as File | undefined}
                                            onCambiar={field.onChange}
                                            campoRef={field.ref}
                                            error={errors.imagen?.message}
                                            deshabilitado={isSubmitting}
                                        />
                                    )}
                                />
                            </div>
                        </div>
                    </fieldset>

                    <fieldset className="pf-section" disabled={isSubmitting}>
                        <legend className="pf-section__title">
                            Información lote: <span className="pf-required" aria-hidden="true">*</span>
                        </legend>

                        <div className="pf-grid">
                            {/* El backend genera el código y deja el lote DISPONIBLE: no son campos,
                                solo se muestran (sin foco, sin cursor de escritura y sin selección). */}
                            <div className="form-group">
                                <span id="codigoLote-etiqueta" className="pf-label">Código lote:</span>
                                <div className="pf-readonly" role="textbox" aria-readonly="true"
                                    aria-labelledby="codigoLote-etiqueta">
                                    Se asigna automáticamente al publicar
                                </div>
                            </div>

                            <FormField id="fechaCosecha" label={obligatorio("Fecha de cosecha:")}
                                error={errors.fechaCosecha?.message}>
                                <input id="fechaCosecha" type="date" max={hoyLocal()}
                                    {...describe("fechaCosecha")} {...register("fechaCosecha")} />
                            </FormField>

                            <FormField id="cantidadProducida" label={obligatorio("Cantidad producida:")}
                                error={errors.cantidadProducida?.message}>
                                <input id="cantidadProducida" type="text" inputMode="decimal" placeholder="Ej. 500"
                                    {...describe("cantidadProducida")} {...register("cantidadProducida")} />
                            </FormField>

                            <FormField id="cantidadDisponible" label={obligatorio("Cantidad disponible:")}
                                error={errors.cantidadDisponible?.message}>
                                <input id="cantidadDisponible" type="text" inputMode="decimal" placeholder="Ej. 500"
                                    {...describe("cantidadDisponible")} {...register("cantidadDisponible")} />
                            </FormField>

                            <div className="form-group">
                                <span id="estadoLote-etiqueta" className="pf-label">Estado del lote:</span>
                                <div className="pf-readonly" role="textbox" aria-readonly="true"
                                    aria-labelledby="estadoLote-etiqueta">
                                    DISPONIBLE
                                </div>
                            </div>

                            <FormField id="ubicacionLote" label={obligatorio("Ubicación del lote / Finca:")}
                                error={errors.ubicacionLote?.message}>
                                <div className="pf-input-icon">
                                    <MapPin size={20} aria-hidden="true" />
                                    <input id="ubicacionLote" type="text"
                                        placeholder="Vereda La Elvira, Finca La Esperanza, Palmira"
                                        {...describe("ubicacionLote")} {...register("ubicacionLote")} />
                                </div>
                            </FormField>
                        </div>
                    </fieldset>

                    <p className="pf-note">
                        <CircleAlert size={24} aria-hidden="true" />
                        <span>
                            Una vez publiques tu producto no vas a poder editar el lote hasta que el estado del
                            lote muestre “agotado”, pero sí vas a poder editar la cantidad disponible sin superar
                            la cantidad producida.
                        </span>
                    </p>

                    <div className="pf-actions">
                        <button type="submit" className="pf-btn pf-btn--primary" disabled={isSubmitting}>
                            {textoBoton}
                        </button>
                        <button type="button" className="pf-btn pf-btn--secondary" onClick={cancelar}
                            disabled={isSubmitting}>
                            Cancelar
                        </button>
                    </div>
                </form>
            </main>
        </div>
    );
}

export default PublishProductPage;
