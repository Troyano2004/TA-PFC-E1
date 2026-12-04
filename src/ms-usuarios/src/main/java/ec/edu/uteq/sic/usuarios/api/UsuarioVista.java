package ec.edu.uteq.sic.usuarios.api;

import ec.edu.uteq.sic.usuarios.dominio.Usuario;

/** Lo que la API muestra de un usuario. El hash de la contraseña nunca sale del servicio. */
public record UsuarioVista(Long id, String nombres, String correo, String rol, String carrera) {

    public static UsuarioVista de(Usuario u) {
        return new UsuarioVista(u.getId(), u.getNombres(), u.getCorreo(), u.getRol().name(), u.getCarrera());
    }
}
