package ec.edu.uteq.sic.propuestas.cliente;

import java.util.Optional;

/**
 * Respuesta del cliente de ms-usuarios. desdeCache indica que ms-usuarios no respondió y se usó
 * la última copia guardada (como máximo de 10 minutos, tabla CAP/PACELC).
 */
public record ResultadoUsuario(Optional<UsuarioDto> usuario, boolean desdeCache) {
}
