import { CheckCircle2, CircleAlert, X } from "lucide-react";

import { avisosStore, useAvisos } from "../../store/avisosStore";
import "../../styles/avisos.css";

function Avisos() {
    const avisos = useAvisos();

    return (
        <div className="avisos" aria-live="polite">
            {avisos.map((aviso) => (
                <div key={aviso.id} className={`aviso aviso--${aviso.tipo}`}
                    role={aviso.tipo === "error" ? "alert" : "status"}>
                    {aviso.tipo === "exito"
                        ? <CheckCircle2 size={20} aria-hidden="true" />
                        : <CircleAlert size={20} aria-hidden="true" />}
                    <p>{aviso.texto}</p>
                    <button type="button" onClick={() => avisosStore.cerrar(aviso.id)} aria-label="Cerrar aviso">
                        <X size={18} aria-hidden="true" />
                    </button>
                </div>
            ))}
        </div>
    );
}

export default Avisos;
