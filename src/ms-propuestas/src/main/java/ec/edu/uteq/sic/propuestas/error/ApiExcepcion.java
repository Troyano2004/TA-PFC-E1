package ec.edu.uteq.sic.propuestas.error;

import org.springframework.http.HttpStatus;

/** Error de negocio que se responde con el formato único de error. */
public class ApiExcepcion extends RuntimeException {

    private final HttpStatus estado;
    private final String codigo;

    public ApiExcepcion(HttpStatus estado, String codigo, String mensaje) {
        super(mensaje);
        this.estado = estado;
        this.codigo = codigo;
    }

    public HttpStatus estado() {
        return estado;
    }

    public String codigo() {
        return codigo;
    }
}
