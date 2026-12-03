import { useEffect, useRef, useState, type ReactNode } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { ChevronDown, CircleAlert, MapPin } from "lucide-react";
import { Controller, useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";

import FormField from "../../components/auth/FormField";
import ImagePicker from "../../components/farmer/ImagePicker";
import { useProductoInventario } from "../../hooks/useProductoInventario";
import {
    editarProductoSchema,
    hoyLocal,
    validarLote,
    type EditarProductoInput,
    type EditarProductoOutput,
} from "../../schemas/productoSchemas";
import { parseApiError, type ApiErrorInfo } from "../../services/api";
import { productoService } from "../../services/productoService";
import type { LoteInventario, ProductoInventarioDetalle } from "../../types/inventario";
import type { ActualizacionProducto } from "../../types/producto";
import { formatearCantidad, formatearFechaLarga, nombreUnidad, simboloUnidad } from "../../utils/formato";
import { clearToken } from "../../utils/session";
import "../../styles/product-form.css";

type Campo = keyof EditarProductoInput;
type Paso = "imagen" | "producto" | "lote";

/** Tiempo que se ve el aviso «cambios guardados». */
const DURACION_AVISO_MS = 2500;

/** Etiqueta con el asterisco rojo de campo obligatorio del diseño. */
const obligatorio = (texto: string) => (
    <>
        {texto} <span className="pf-required" aria-hidden="true">*</span>
    </>
);

/** Dato que se muestra con forma de campo pero no se puede editar (sin foco ni cursor de escritura). */
function CampoFijo({ id, etiqueta, children, icono }: {
    id: string;
    etiqueta: ReactNode;
    children: ReactNode;
    icono?: ReactNode;
}) {
    return (
        <div className="form-group">
            <span id={`${id}-etiqueta`} className="pf-label">{etiqueta}</span>
            <div className={`pf-readonly${icono ? " pf-readonly--icono" : ""}`} role="textbox"
                aria-readonly="true" aria-labelledby={`${id}-etiqueta`}>
                {icono}
                <span>{children}</span>
            </div>
        </div>
    );
}

/** Valores del formulario a partir del producto y del lote abierto. */
function valoresIniciales(producto: ProductoInventarioDetalle, lote?: LoteInventario): EditarProductoInput {
    return {
        precio: String(producto.precio),
        imagen: undefined,
        ...valoresLote(lote),
    };
}

/** Un lote AGOTADO empieza con la cantidad disponible vacía: escribirla es reabastecerlo. */
function valoresLote(lote?: LoteInventario) {
    return {
        loteDisponible: lote && lote.estado === "DISPONIBLE" ? String(lote.cantidadDisponible) : "",
        loteProducida: lote ? String(lote.cantidadProducida) : "",
        loteFecha: lote?.fechaCosecha ?? "",
    };
}

function mensajeDeCarga(error: ApiErrorInfo): string {
    if (error.codigo === "PRODUCTO_NO_ENCONTRADO") return "Este producto no existe o ya no está en tu inventario.";
    if (error.status === 403) return "Solo puedes editar los productos que tú publicaste.";
    if (error.status === 0) return error.mensaje;
    return "No pudimos cargar el producto. Inténtalo de nuevo.";
}

/**
 * «Editar producto publicado» (T-13.25 a T-13.28, complemento de HU-13), según el diseño.
 *
 * - Del producto solo se editan el precio y la imagen (PATCH /productos/{id}); el resto se muestra.
 * - «Registro de lotes»: al hacer clic en una fila se despliega el lote. Lo que se puede editar
 *   depende de su estado (PATCH /productos/{id}/lotes/{idLote}): DISPONIBLE, solo la cantidad
 *   disponible; AGOTADO, reabastecerlo con cantidades y fecha.
 * - «Guardar cambios» envía solo lo que cambió: primero el producto y después el lote abierto.
 */
function EditProductPage() {
    const navigate = useNavigate();
    const { idProducto } = useParams();
    const id = Number(idProducto);

    const { producto, error, cargando, recargar } = useProductoInventario(id);
    const [loteAbierto, setLoteAbierto] = useState<number | null>(null);
    const [aviso, setAviso] = useState<{ tipo: "exito" | "error"; texto: string } | null>(null);
    const [paso, setPaso] = useState<Paso | null>(null);
    const [imagenSubida, setImagenSubida] = useState<{ archivo: File; url: string } | null>(null);
    const avisoRef = useRef<HTMLParagraphElement>(null);
    // El efecto que rellena el formulario necesita el lote abierto sin volver a correr al cambiarlo.
    const loteAbiertoRef = useRef<number | null>(null);

    const {
        register,
        control,
        handleSubmit,
        reset,
        setValue,
        setError,
        clearErrors,
        formState: { errors, isSubmitting, isDirty },
    } = useForm<EditarProductoInput, unknown, EditarProductoOutput>({
        resolver: zodResolver(editarProductoSchema),
        defaultValues: { precio: "", loteDisponible: "", loteProducida: "", loteFecha: "" },
    });

    // Cada vez que llega el producto (al abrir la página o después de guardar), el formulario parte
    // de los datos actuales.
    useEffect(() => {
        if (!producto) return;
        const lote = producto.lotes.find((l) => l.idLote === loteAbiertoRef.current);
        reset(valoresIniciales(producto, lote));
    }, [producto, reset]);

    // Si el token venció o ya no es válido, el backend responde 401: se vuelve al login.
    useEffect(() => {
        if (error?.status === 401) {
            clearToken();
            navigate("/login", { replace: true });
        }
    }, [error, navigate]);

    // El aviso de éxito se cierra solo; el de error queda hasta el siguiente intento.
    useEffect(() => {
        if (aviso?.tipo !== "exito") return;
        const temporizador = window.setTimeout(() => setAviso(null), DURACION_AVISO_MS);
        return () => window.clearTimeout(temporizador);
    }, [aviso]);

    useEffect(() => {
        if (aviso) avisoRef.current?.scrollIntoView({ behavior: "smooth", block: "center" });
    }, [aviso]);

    const volver = () => {
        if (isDirty && !window.confirm("¿Quieres salir sin guardar? Se perderán los cambios.")) return;
        const indice = (window.history.state as { idx?: number } | null)?.idx ?? 0;
        if (indice > 0) navigate(-1);
        else navigate("/inventario");
    };

    const abrirLote = (lote: LoteInventario) => {
        const siguiente = loteAbierto === lote.idLote ? null : lote.idLote;
        loteAbiertoRef.current = siguiente;
        setLoteAbierto(siguiente);
        clearErrors(["loteDisponible", "loteProducida", "loteFecha"]);
        const valores = valoresLote(siguiente === null ? undefined : lote);
        setValue("loteDisponible", valores.loteDisponible);
        setValue("loteProducida", valores.loteProducida);
        setValue("loteFecha", valores.loteFecha);
    };

    const marcar = (campo: Campo, mensaje: string) =>
        setError(campo, { message: mensaje }, { shouldFocus: true });

    /** Error del backend al guardar. `productoGuardado`: el precio o la imagen sí se guardaron. */
    const manejarError = (apiError: ApiErrorInfo, productoGuardado: boolean) => {
        const general = (texto: string) =>
            setAviso({
                tipo: "error",
                texto: productoGuardado ? `Se guardaron el precio y la imagen, pero no el lote. ${texto}` : texto,
            });

        switch (apiError.codigo) {
            case "IMAGEN_INVALIDA":
            case "IMAGEN_DEMASIADO_GRANDE":
                return marcar("imagen", apiError.mensaje);
            case "ALMACENAMIENTO_NO_DISPONIBLE":
                return general("No pudimos subir la imagen en este momento. Inténtalo de nuevo en unos minutos.");
            case "DATOS_PRODUCTO_INVALIDOS":
                return marcar("precio", apiError.mensaje);
            case "CANTIDAD_LOTE_INVALIDA":
                return marcar(
                    apiError.mensaje.includes("producida debe") ? "loteProducida" : "loteDisponible",
                    apiError.mensaje
                );
            case "FECHA_COSECHA_INVALIDA":
                return marcar("loteFecha", apiError.mensaje);
            case "CAMPO_NO_EDITABLE":
            case "CONFLICTO_CONCURRENCIA":
            case "LOTE_NO_ENCONTRADO":
                // El lote cambió en el servidor (por ejemplo, por una compra): se recargan los datos.
                general("El lote cambió mientras lo editabas, por ejemplo por una compra. "
                    + "Actualizamos los datos: revísalos e inténtalo de nuevo.");
                recargar();
                return;
            case "SOLICITUD_SIN_CAMBIOS":
                return general("No hay cambios para guardar.");
            case "AGRICULTOR_NO_AUTORIZADO":
            case "ROL_AGRICULTOR_INVALIDO":
                return general("Solo puedes editar los productos que tú publicaste.");
            case "PRODUCTO_NO_ENCONTRADO":
                return general("Este producto ya no existe.");
        }

        if (apiError.codigo === "VALIDACION_FALLIDA" && apiError.errores.length > 0) {
            const campos: Record<string, Campo> = {
                precio: "precio",
                imagen: "imagen",
                cantidadDisponible: "loteDisponible",
                cantidadProducida: "loteProducida",
                fechaCosecha: "loteFecha",
            };
            apiError.errores.forEach(({ campo, mensaje }) => {
                if (campos[campo]) setError(campos[campo], { message: mensaje });
            });
            if (apiError.errores.some(({ campo }) => !campos[campo])) general(apiError.mensaje);
            return;
        }

        general(apiError.status === 0 ? apiError.mensaje : "No pudimos guardar los cambios. Inténtalo de nuevo.");
    };

    const onSubmit = async (valores: EditarProductoOutput) => {
        if (!producto) return;
        setAviso(null);

        const lote = producto.lotes.find((l) => l.idLote === loteAbierto);
        const { errores: erroresLote, cambios: cambiosLote } = lote
            ? validarLote(lote, valores)
            : { errores: [], cambios: null };

        if (erroresLote.length > 0) {
            erroresLote.forEach(({ campo, mensaje }, i) =>
                setError(campo, { message: mensaje }, { shouldFocus: i === 0 }));
            return;
        }

        const cambiosProducto: ActualizacionProducto = {};
        if (valores.precio !== producto.precio) cambiosProducto.precio = valores.precio;

        if (!valores.imagen && cambiosProducto.precio === undefined && !cambiosLote) {
            setAviso({ tipo: "error", texto: "No hay cambios para guardar." });
            return;
        }

        let productoGuardado = false;
        try {
            if (valores.imagen) {
                setPaso("imagen");
                let url = imagenSubida?.archivo === valores.imagen ? imagenSubida.url : null;
                if (!url) {
                    url = await productoService.subirImagen(valores.imagen);
                    setImagenSubida({ archivo: valores.imagen, url });
                }
                cambiosProducto.imagen = url;
            }

            if (cambiosProducto.precio !== undefined || cambiosProducto.imagen) {
                setPaso("producto");
                await productoService.actualizar(producto.idProducto, cambiosProducto);
                productoGuardado = true;
            }

            let estadoFinal: string | null = null;
            if (lote && cambiosLote) {
                setPaso("lote");
                const respuesta = await productoService.actualizarLote(producto.idProducto, lote.idLote, cambiosLote);
                estadoFinal = respuesta.estadoLote;
            }

            const detalleLote =
                estadoFinal === "AGOTADO" ? " El lote quedó AGOTADO."
                    : estadoFinal === "DISPONIBLE" && lote?.estado === "AGOTADO" ? " El lote se reabasteció y quedó DISPONIBLE."
                        : "";
            setAviso({ tipo: "exito", texto: `Cambios guardados correctamente.${detalleLote}` });
            setImagenSubida(null);
            recargar();
        } catch (excepcion) {
            const apiError = parseApiError(excepcion);
            if (apiError.status === 401) {
                clearToken();
                navigate("/login", { replace: true });
                return;
            }
            manejarError(apiError, productoGuardado);
        } finally {
            setPaso(null);
        }
    };

    const describe = (campo: Campo) => ({
        "aria-required": true as const,
        "aria-invalid": errors[campo] ? (true as const) : undefined,
        "aria-describedby": errors[campo] ? `${campo}-error` : undefined,
    });

    const textoBoton =
        paso === "imagen" ? "Subiendo imagen…" : isSubmitting ? "Guardando…" : "Guardar cambios";

    let contenido: ReactNode;
    if (producto) {
        const unidad = simboloUnidad(producto.unidadMedida);
        contenido = (
            <form onSubmit={handleSubmit(onSubmit)} noValidate aria-busy={isSubmitting}>
                <fieldset className="pf-section" disabled={isSubmitting}>
                    <legend className="pf-section__title">Información general:</legend>

                    {/* pf-grid--editar: el botón de la imagen va bajo el precio y la imagen a la derecha. */}
                    <div className="pf-grid pf-grid--editar">
                        <CampoFijo id="nombre" etiqueta="Nombre del producto:">{producto.nombre}</CampoFijo>
                        <CampoFijo id="categoria" etiqueta="Categoría del producto:">{producto.categoria}</CampoFijo>
                        <CampoFijo id="tipo" etiqueta="Tipo de producto:">{producto.tipoProducto}</CampoFijo>
                        <CampoFijo id="unidad" etiqueta="Unidad de medida:">
                            {nombreUnidad(producto.unidadMedida)} ({unidad})
                        </CampoFijo>

                        <FormField id="precio" label={obligatorio("Precio por unidad ($ COP):")}
                            error={errors.precio?.message}>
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
                                        urlActual={producto.imagen}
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
                    <legend className="pf-section__title">Registro de lotes:</legend>

                    {producto.lotes.length === 0 ? (
                        <p className="pf-empty">Este producto todavía no tiene lotes registrados.</p>
                    ) : (
                        <div className="pf-lots">
                            <div className="pf-lots__head" aria-hidden="true">
                                <span>id</span>
                                <span>código</span>
                                <span>Fecha de cosecha</span>
                                <span>Estado</span>
                            </div>

                            {producto.lotes.map((lote, indice) => {
                                const abierto = lote.idLote === loteAbierto;
                                const agotado = lote.estado === "AGOTADO";
                                const panelId = `lote-${lote.idLote}-detalle`;
                                return (
                                    <div key={lote.idLote} className={`pf-lot${abierto ? " is-open" : ""}`}>
                                        <button type="button" className="pf-lot__row"
                                            aria-expanded={abierto} aria-controls={panelId}
                                            aria-label={`Lote ${indice + 1}, código ${lote.codigoLote}, cosecha del ${formatearFechaLarga(lote.fechaCosecha)}, ${lote.estado.toLowerCase()}`}
                                            onClick={() => abrirLote(lote)}>
                                            <span>{indice + 1}</span>
                                            <span className="pf-lot__code">{lote.codigoLote}</span>
                                            <span>{formatearFechaLarga(lote.fechaCosecha)}</span>
                                            <span>
                                                <span className={`pf-state pf-state--${agotado ? "agotado" : "disponible"}`}>
                                                    {agotado ? "Agotado" : "Disponible"}
                                                </span>
                                                <ChevronDown size={20} aria-hidden="true" className="pf-lot__chevron" />
                                            </span>
                                        </button>

                                        {abierto && (
                                            <div id={panelId} className="pf-lot__panel">
                                                <p className="pf-lot__hint">
                                                    {agotado
                                                        ? "Este lote está AGOTADO: para reabastecerlo ingresa la nueva cantidad disponible. También puedes cambiar la cantidad producida y la fecha de cosecha."
                                                        : "Con el lote DISPONIBLE solo puedes cambiar la cantidad disponible, sin superar la producida. Si la dejas en 0, el lote queda AGOTADO."}
                                                </p>

                                                <div className="pf-grid pf-grid--lote">
                                                    <CampoFijo id={`codigo-${lote.idLote}`} etiqueta="Código lote:">
                                                        {lote.codigoLote}
                                                    </CampoFijo>

                                                    {agotado ? (
                                                        <FormField id="loteFecha" label={obligatorio("Fecha de cosecha:")}
                                                            error={errors.loteFecha?.message}>
                                                            <input id="loteFecha" type="date" max={hoyLocal()}
                                                                {...describe("loteFecha")} {...register("loteFecha")} />
                                                        </FormField>
                                                    ) : (
                                                        <CampoFijo id={`fecha-${lote.idLote}`} etiqueta="Fecha de cosecha:">
                                                            {formatearFechaLarga(lote.fechaCosecha)}
                                                        </CampoFijo>
                                                    )}

                                                    {agotado ? (
                                                        <FormField id="loteProducida" label={obligatorio("Cantidad producida:")}
                                                            error={errors.loteProducida?.message}>
                                                            <input id="loteProducida" type="text" inputMode="decimal"
                                                                {...describe("loteProducida")} {...register("loteProducida")} />
                                                        </FormField>
                                                    ) : (
                                                        <CampoFijo id={`producida-${lote.idLote}`} etiqueta="Cantidad producida:">
                                                            {formatearCantidad(lote.cantidadProducida)} {unidad}
                                                        </CampoFijo>
                                                    )}

                                                    <FormField id="loteDisponible" label={obligatorio("Cantidad disponible:")}
                                                        error={errors.loteDisponible?.message}>
                                                        <input id="loteDisponible" type="text" inputMode="decimal"
                                                            placeholder={agotado ? "Ej. 500" : undefined}
                                                            {...describe("loteDisponible")} {...register("loteDisponible")} />
                                                    </FormField>

                                                    <CampoFijo id={`estado-${lote.idLote}`} etiqueta="Estado del lote:">
                                                        {lote.estado}
                                                    </CampoFijo>

                                                    <CampoFijo id={`ubicacion-${lote.idLote}`} etiqueta="Ubicación del lote / Finca:"
                                                        icono={<MapPin size={20} aria-hidden="true" />}>
                                                        {lote.ubicacionLote}
                                                    </CampoFijo>
                                                </div>
                                            </div>
                                        )}
                                    </div>
                                );
                            })}
                        </div>
                    )}
                </fieldset>

                <p className="pf-note">
                    <CircleAlert size={24} aria-hidden="true" />
                    <span>
                        Del producto solo puedes cambiar el precio y la imagen. Abre un lote para editarlo:
                        con el lote disponible puedes cambiar la cantidad disponible, y con el lote agotado
                        puedes reabastecerlo.
                    </span>
                </p>

                <div className="pf-actions">
                    <button type="submit" className="pf-btn pf-btn--primary" disabled={isSubmitting}>
                        {textoBoton}
                    </button>
                    <button type="button" className="pf-btn pf-btn--secondary" onClick={volver} disabled={isSubmitting}>
                        Volver
                    </button>
                </div>
            </form>
        );
    } else if (error && error.status !== 401) {
        const noExiste = error.codigo === "PRODUCTO_NO_ENCONTRADO" || error.status === 403;
        contenido = (
            <div className="pf-state-box" role="alert">
                <p>{mensajeDeCarga(error)}</p>
                {noExiste ? (
                    <button type="button" className="pf-btn pf-btn--primary" onClick={() => navigate("/inventario")}>
                        Ir al inventario
                    </button>
                ) : (
                    <button type="button" className="pf-btn pf-btn--primary" onClick={recargar}>
                        Reintentar
                    </button>
                )}
            </div>
        );
    } else if (cargando) {
        contenido = <p className="pf-loading" aria-busy="true">Cargando producto…</p>;
    }

    return (
        <div className="pf">
            <header className="pf-header">
                <h1 className="pf-title">Editar producto publicado</h1>
                <img src="/assets/logo-agrovalle.png" alt="AgroValle Connect" className="pf-logo"
                    width={153} height={203} />
            </header>

            <main className="pf-main">
                {aviso && (
                    <p ref={avisoRef} className={aviso.tipo === "exito" ? "pf-success" : "pf-notice"}
                        role={aviso.tipo === "exito" ? "status" : "alert"}>
                        {aviso.texto}
                    </p>
                )}
                {contenido}
            </main>
        </div>
    );
}

export default EditProductPage;
