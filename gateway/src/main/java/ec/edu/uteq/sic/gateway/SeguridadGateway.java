package ec.edu.uteq.sic.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * El gateway es el primer control de autenticación (RNF-08): rechaza con 401 toda petición sin un JWT
 * válido antes de que llegue a un servicio. La firma se comprueba con la clave pública de ms-usuarios
 * (JWKS), que se descarga una vez y se guarda; si llega un token con otra clave (kid), se vuelve a pedir.
 *
 * Rutas públicas: inicio de sesión, renovación del token, salud del gateway y respuestas de reemplazo.
 */
@Configuration
@EnableWebFluxSecurity
public class SeguridadGateway {

    @Bean
    SecurityWebFilterChain filtros(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .authorizeExchange(rutas -> rutas
                        .pathMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/renovar").permitAll()
                        .pathMatchers("/actuator/health/**", "/fallback/**").permitAll()
                        .anyExchange().authenticated())
                .oauth2ResourceServer(o -> o
                        .jwt(jwt -> { })
                        .authenticationEntryPoint((exchange, e) -> Problemas.escribir(exchange,
                                HttpStatus.UNAUTHORIZED, "NO_AUTENTICADO",
                                "Falta el token de acceso, está vencido o su firma no es válida"))
                        .accessDeniedHandler((exchange, e) -> Problemas.escribir(exchange,
                                HttpStatus.FORBIDDEN, "SIN_PERMISO", "Su rol no permite realizar esta operación")))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((exchange, ex) -> Problemas.escribir(exchange,
                                HttpStatus.UNAUTHORIZED, "NO_AUTENTICADO",
                                "Falta el token de acceso, está vencido o su firma no es válida")))
                .build();
    }
}
