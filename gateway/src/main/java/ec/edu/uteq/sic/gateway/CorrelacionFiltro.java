package ec.edu.uteq.sic.gateway;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Pone a cada petición un identificador de correlación (X-Correlation-Id) que viaja a los servicios
 * y vuelve en la respuesta. Con él se sigue una petición en los logs de todos los contenedores.
 */
@Component
public class CorrelacionFiltro implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(CorrelacionFiltro.class);
    static final String CABECERA = "X-Correlation-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String id = exchange.getRequest().getHeaders().getFirst(CABECERA);
        String correlacion = (id == null || id.isBlank()) ? UUID.randomUUID().toString() : id;
        ServerHttpRequest peticion = exchange.getRequest().mutate().header(CABECERA, correlacion).build();
        exchange.getResponse().getHeaders().set(CABECERA, correlacion);
        // Se guarda la ruta pedida: si la petición termina en /fallback/..., Problemas la usa en "instance".
        ServerWebExchangeUtils.addOriginalRequestUrl(exchange, exchange.getRequest().getURI());
        long inicio = System.currentTimeMillis();
        return chain.filter(exchange.mutate().request(peticion).build())
                .doFinally(s -> log.info("[{}] {} {} -> {} en {} ms", correlacion, peticion.getMethod(),
                        peticion.getPath().value(), exchange.getResponse().getStatusCode(),
                        System.currentTimeMillis() - inicio));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
