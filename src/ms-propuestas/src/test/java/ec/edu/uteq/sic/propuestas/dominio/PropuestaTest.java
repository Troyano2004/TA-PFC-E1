package ec.edu.uteq.sic.propuestas.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import ec.edu.uteq.sic.propuestas.dominio.Propuesta.Decision;
import ec.edu.uteq.sic.propuestas.dominio.Propuesta.Estado;
import ec.edu.uteq.sic.propuestas.error.ApiExcepcion;

class PropuestaTest {

    private final Instant ahora = Instant.parse("2026-12-04T15:00:00Z");

    private Propuesta nueva() {
        return new Propuesta("Sistema de reserva de laboratorios", "Resumen de prueba", 1L, 10L,
                LocalDate.of(2026, 12, 1));
    }

    @Test
    void unaPropuestaNuevaEmpiezaEnviada() {
        assertEquals(Estado.ENVIADA, nueva().getEstado());
    }

    @Test
    void aprobarSinObservacionesEstaPermitido() {
        Propuesta p = nueva();
        p.decidir(Decision.APROBADA, "  ", 20L, ahora);
        assertEquals(Estado.APROBADA, p.getEstado());
        assertNull(p.getObservaciones());
        assertEquals(20L, p.getDecididaPor());
        assertEquals(ahora, p.getFechaDecision());
    }

    @Test
    void rechazarSinObservacionesDevuelve400() {
        ApiExcepcion e = assertThrows(ApiExcepcion.class, () -> nueva().decidir(Decision.RECHAZADA, null, 20L, ahora));
        assertEquals(400, e.estado().value());
        assertEquals("OBSERVACIONES_OBLIGATORIAS", e.codigo());
    }

    @Test
    void unaPropuestaYaDecididaNoAdmiteOtraDecision() {
        Propuesta p = nueva();
        p.decidir(Decision.RECHAZADA, "El alcance no corresponde a la carrera", 20L, ahora);
        ApiExcepcion e = assertThrows(ApiExcepcion.class, () -> p.decidir(Decision.APROBADA, null, 20L, ahora));
        assertEquals(409, e.estado().value());
    }
}
