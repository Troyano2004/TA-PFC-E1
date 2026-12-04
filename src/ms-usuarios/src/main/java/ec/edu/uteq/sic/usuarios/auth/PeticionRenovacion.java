package ec.edu.uteq.sic.usuarios.auth;

import jakarta.validation.constraints.NotBlank;

/** Cuerpo de POST /api/v1/auth/renovar. */
public record PeticionRenovacion(@NotBlank(message = "es obligatorio") String tokenRenovacion) {
}
