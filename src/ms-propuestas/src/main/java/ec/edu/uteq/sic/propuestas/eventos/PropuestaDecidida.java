package ec.edu.uteq.sic.propuestas.eventos;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Evento propuesta.decidida, versión 1. Es el esquema PropuestaDecidida de docs/eventos/
 * y de la sección de comunicación asincrónica del documento.
 */
public record PropuestaDecidida(UUID idEvento, String tipo, int version, OffsetDateTime ocurridoEn,
                                Long idPropuesta, Long idEstudiante, Long idTutor, String decision,
                                String observaciones, Long decididaPor) {

    public static final String TIPO = "propuesta.decidida";
}
