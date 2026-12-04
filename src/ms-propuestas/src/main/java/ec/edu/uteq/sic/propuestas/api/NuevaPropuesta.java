package ec.edu.uteq.sic.propuestas.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Cuerpo de POST /api/v1/propuestas. El estudiante sale del JWT, no del cuerpo. */
public record NuevaPropuesta(
        @NotBlank(message = "es obligatorio") @Size(min = 10, max = 250, message = "debe tener entre 10 y 250 caracteres") String titulo,
        @NotBlank(message = "es obligatorio") @Size(max = 2000, message = "debe tener como máximo 2000 caracteres") String resumen,
        @NotNull(message = "es obligatorio") @Positive(message = "debe ser un id válido") Long idTutor) {
}
