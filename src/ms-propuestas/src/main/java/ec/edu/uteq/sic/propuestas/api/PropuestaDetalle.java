package ec.edu.uteq.sic.propuestas.api;

import java.time.Instant;
import java.time.LocalDate;

import ec.edu.uteq.sic.propuestas.cliente.UsuarioDto;

/**
 * Respuesta combinada: la propuesta sale de este servicio y el estudiante y el tutor, de ms-usuarios.
 * datosUsuarioDesde vale "ms-usuarios" o "cache"; con "cache" el nombre puede tener hasta 10 minutos de atraso.
 */
public record PropuestaDetalle(Long id, String titulo, String resumen, String estado, LocalDate fechaEnvio,
                               UsuarioDto estudiante, UsuarioDto tutor, String observaciones,
                               Instant fechaDecision, String datosUsuarioDesde) {
}
