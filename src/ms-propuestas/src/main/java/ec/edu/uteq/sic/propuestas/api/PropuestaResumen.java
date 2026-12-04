package ec.edu.uteq.sic.propuestas.api;

import java.time.LocalDate;

import ec.edu.uteq.sic.propuestas.dominio.Propuesta;

/** Elemento de los listados: no consulta a ms-usuarios, para no hacer una llamada por fila. */
public record PropuestaResumen(Long id, String titulo, String estado, LocalDate fechaEnvio,
                               Long idEstudiante, Long idTutor) {

    public static PropuestaResumen de(Propuesta p) {
        return new PropuestaResumen(p.getId(), p.getTitulo(), p.getEstado().name(), p.getFechaEnvio(),
                p.getIdEstudiante(), p.getIdTutor());
    }
}
