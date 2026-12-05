package ec.edu.uteq.sic.gateway;

import java.net.InetSocketAddress;
import java.security.Principal;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import reactor.core.publisher.Mono;

/**
 * Llaves del límite de solicitudes (RequestRateLimiter con Redis, algoritmo de cubeta de fichas).
 *
 * - usuarioKeyResolver (por defecto): cuenta por usuario, con el "sub" del JWT. Un estudiante que
 *   recarga muchas veces no le quita cupo a los demás.
 * - ipKeyResolver: cuenta por dirección IP. Se usa en el inicio de sesión, donde todavía no hay
 *   usuario, para frenar intentos repetidos de adivinar contraseñas.
 */
@Configuration
public class LimitesConfig {

    @Bean
    @Primary
    KeyResolver usuarioKeyResolver() {
        return exchange -> exchange.getPrincipal().map(Principal::getName);
    }

    @Bean
    KeyResolver ipKeyResolver() {
        return exchange -> {
            InetSocketAddress remota = exchange.getRequest().getRemoteAddress();
            return Mono.just(remota == null ? "desconocida" : remota.getAddress().getHostAddress());
        };
    }
}
