package ec.edu.uteq.sic.usuarios.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Usuario del sistema. Desde E2 vive en la base propia de ms-usuarios (BD usuarios).
 * Ningún otro servicio lee esta tabla: si necesitan el nombre o el rol, llaman a la API.
 */
@Entity
@Table(name = "usuario")
public class Usuario {

    public enum Rol {
        ESTUDIANTE,
        DOCENTE,
        COORDINADOR,
        ADMINISTRADOR
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombres;

    @Column(nullable = false, unique = true, length = 120)
    private String correo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Column(nullable = false, length = 100)
    private String carrera;

    /** Hash BCrypt de la contraseña. Nunca se devuelve por la API. */
    @Column(name = "contrasena_hash", length = 100)
    private String contrasenaHash;

    @Column(nullable = false)
    private boolean activo = true;

    protected Usuario() {
    }

    public Long getId() {
        return id;
    }

    public String getNombres() {
        return nombres;
    }

    public String getCorreo() {
        return correo;
    }

    public Rol getRol() {
        return rol;
    }

    public String getCarrera() {
        return carrera;
    }

    public String getContrasenaHash() {
        return contrasenaHash;
    }

    public void setContrasenaHash(String contrasenaHash) {
        this.contrasenaHash = contrasenaHash;
    }

    public boolean isActivo() {
        return activo;
    }
}
