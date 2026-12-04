package ec.edu.uteq.sic.propuestas.api;

import ec.edu.uteq.sic.propuestas.dominio.Propuesta.Decision;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Cuerpo de PUT /api/v1/propuestas/{id}/decision. */
public record PeticionDecision(
        @NotNull(message = "es obligatoria: APROBADA o RECHAZADA") Decision decision,
        @Size(max = 1000, message = "debe tener como máximo 1000 caracteres") String observaciones) {
}
