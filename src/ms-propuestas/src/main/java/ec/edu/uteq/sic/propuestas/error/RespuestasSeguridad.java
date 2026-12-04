package ec.edu.uteq.sic.propuestas.error;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Respuestas 401 y 403 con el formato único de error. Se escriben a mano porque ocurren
 * en los filtros de seguridad, antes de llegar a los controladores.
 */
@Component
public class RespuestasSeguridad implements AuthenticationEntryPoint, AccessDeniedHandler {

    @Override
    public void commence(HttpServletRequest req, HttpServletResponse res, AuthenticationException e)
            throws IOException {
        escribir(res, 401, "Unauthorized", "NO_AUTENTICADO",
                "Falta el token de acceso, está vencido o su firma no es válida", req.getRequestURI());
    }

    @Override
    public void handle(HttpServletRequest req, HttpServletResponse res, AccessDeniedException e)
            throws IOException {
        escribir(res, 403, "Forbidden", "SIN_PERMISO",
                "Su rol no permite realizar esta operación", req.getRequestURI());
    }

    private static void escribir(HttpServletResponse res, int estado, String titulo, String codigo,
                                 String detalle, String ruta) throws IOException {
        String fecha = OffsetDateTime.now(ZoneId.of("America/Guayaquil")).truncatedTo(ChronoUnit.SECONDS).toString();
        String json = "{\"type\":\"about:blank\",\"title\":\"" + titulo + "\",\"status\":" + estado
                + ",\"detail\":\"" + detalle + "\",\"instance\":\"" + escapar(ruta) + "\",\"codigo\":\"" + codigo
                + "\",\"fecha\":\"" + fecha + "\",\"errores\":[]}";
        res.setStatus(estado);
        res.setContentType("application/problem+json");
        res.setCharacterEncoding(StandardCharsets.UTF_8.name());
        res.getWriter().write(json);
    }

    private static String escapar(String texto) {
        return texto == null ? "" : texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
