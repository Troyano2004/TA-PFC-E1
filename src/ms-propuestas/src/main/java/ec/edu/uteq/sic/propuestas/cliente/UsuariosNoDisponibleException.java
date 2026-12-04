package ec.edu.uteq.sic.propuestas.cliente;

/** ms-usuarios no respondió a tiempo, el cortocircuito está abierto y no hay copia en caché. */
public class UsuariosNoDisponibleException extends RuntimeException {

    public UsuariosNoDisponibleException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
