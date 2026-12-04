package ec.edu.uteq.sic.propuestas.error;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Formato único de error de SIC-UTEQ (RFC 9457, application/problem+json) con tres campos propios:
 * codigo, que la aplicación web reconoce sin leer el texto; fecha; y errores, uno por campo inválido.
 * Es el mismo esquema "Problema" de api/openapi.yaml.
 */
public record Problema(String type, String title, int status, String detail, String instance,
                       String codigo, OffsetDateTime fecha, List<ErrorCampo> errores) {

    private static final ZoneId ZONA = ZoneId.of("America/Guayaquil");

    public record ErrorCampo(String campo, String mensaje) {
    }

    public static Problema de(int status, String titulo, String codigo, String detalle, String ruta,
                              List<ErrorCampo> errores) {
        return new Problema("about:blank", titulo, status, detalle, ruta, codigo,
                OffsetDateTime.now(ZONA).truncatedTo(ChronoUnit.SECONDS), errores);
    }

    public static Problema de(int status, String titulo, String codigo, String detalle, String ruta) {
        return de(status, titulo, codigo, detalle, ruta, List.of());
    }
}
