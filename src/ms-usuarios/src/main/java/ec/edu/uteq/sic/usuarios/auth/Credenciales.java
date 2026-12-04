package ec.edu.uteq.sic.usuarios.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Cuerpo de POST /api/v1/auth/login. */
public record Credenciales(
        @NotBlank(message = "es obligatorio") @Email(message = "no es un correo válido") String correo,
        @NotBlank(message = "es obligatoria") String contrasena) {
}
