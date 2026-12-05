package ec.edu.uteq.sic.gateway;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Set;

import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Escribe errores del gateway con el mismo formato que los servicios (esquema Problema del contrato).
 */
final class Problemas {

    private Problemas() {
    }

    static Mono<Void> escribir(ServerWebExchange exchange, HttpStatus estado, String codigo, String detalle) {
        ServerHttpResponse respuesta = exchange.getResponse();
        if (respuesta.isCommitted()) {
            return Mono.empty();
        }
        String fecha = OffsetDateTime.now(ZoneId.of("America/Guayaquil")).truncatedTo(ChronoUnit.SECONDS).toString();
        String ruta = rutaOriginal(exchange).replace("\"", "");
        String json = "{\"type\":\"about:blank\",\"title\":\"" + estado.getReasonPhrase() + "\",\"status\":"
                + estado.value() + ",\"detail\":\"" + detalle + "\",\"instance\":\"" + ruta + "\",\"codigo\":\""
                + codigo + "\",\"fecha\":\"" + fecha + "\",\"errores\":[]}";
        respuesta.setStatusCode(estado);
        respuesta.getHeaders().setContentType(MediaType.parseMediaType("application/problem+json"));
        DataBuffer buffer = respuesta.bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
        return respuesta.writeWith(Mono.just(buffer));
    }

    /** En una respuesta de reemplazo la ruta actual es /fallback/...; se muestra la que pidió el usuario. */
    private static String rutaOriginal(ServerWebExchange exchange) {
        Set<URI> originales = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ORIGINAL_REQUEST_URL_ATTR);
        if (originales != null && !originales.isEmpty()) {
            return originales.iterator().next().getPath();
        }
        return exchange.getRequest().getPath().value();
    }
}
