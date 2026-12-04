package ec.edu.uteq.sic.usuarios.auth;

/**
 * Respuesta del inicio de sesión y de la renovación: el JWT de acceso (corto) y el token
 * de renovación (largo y de un solo uso).
 */
public record Sesion(String tokenAcceso, String tipo, long expiraEnSegundos, String tokenRenovacion,
                     UsuarioSesion usuario) {

    public record UsuarioSesion(Long id, String nombres, String correo, String rol) {
    }
}
