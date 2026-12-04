package ec.edu.uteq.sic.propuestas.cliente;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/**
 * Cliente REST de ms-usuarios. Es la única clase de ms-propuestas que sabe dónde está ms-usuarios.
 *
 * Cada llamada pasa por tres protecciones (sección de resiliencia del documento):
 * 1. tiempo límite de conexión y de lectura en el RestClient;
 * 2. un reintento, solo si la conexión fue rechazada (fallo rápido, no por lectura lenta);
 * 3. el cortocircuito "usuarios" de Resilience4j, que deja de llamar mientras ms-usuarios falla.
 * Si todo falla, se usa la copia en caché del usuario; si no la hay, se lanza
 * UsuariosNoDisponibleException y el controlador responde 503.
 */
public class UsuariosClient {

    private static final Logger log = LoggerFactory.getLogger(UsuariosClient.class);
    private static final Duration VIDA_CACHE = Duration.ofMinutes(10);

    private final RestClient restClient;
    private final CircuitBreaker cortocircuito;
    private final String baseUrl;
    private final Map<Long, Copia> cache = new ConcurrentHashMap<>();

    private record Copia(UsuarioDto usuario, Instant guardadoEn) {
    }

    public UsuariosClient(RestClient restClient, CircuitBreakerFactory<?, ?> fabrica, String baseUrl) {
        this.restClient = restClient;
        this.cortocircuito = fabrica.create("usuarios");
        this.baseUrl = baseUrl;
    }

    /**
     * @param autorizacion la cabecera Authorization de la petición original. Se reenvía para que
     *                     ms-usuarios también compruebe el JWT (no confía en la red interna).
     */
    public ResultadoUsuario obtener(Long id, String autorizacion) {
        return cortocircuito.run(
                () -> new ResultadoUsuario(llamar(id, autorizacion), false),
                error -> desdeCache(id, error));
    }

    private Optional<UsuarioDto> llamar(Long id, String autorizacion) {
        for (int intento = 1; ; intento++) {
            long inicio = System.nanoTime();
            try {
                UsuarioDto usuario = restClient.get()
                        .uri("/api/v1/usuarios/{id}", id)
                        .header(HttpHeaders.AUTHORIZATION, autorizacion)
                        .retrieve()
                        .body(UsuarioDto.class);
                log.info("GET {}/api/v1/usuarios/{} -> 200 en {} ms", baseUrl, id, milisDesde(inicio));
                if (usuario != null) {
                    cache.put(id, new Copia(usuario, Instant.now()));
                }
                return Optional.ofNullable(usuario);
            } catch (HttpClientErrorException.NotFound e) {
                // Un usuario que no existe no es una falla de ms-usuarios: no abre el cortocircuito.
                log.info("GET {}/api/v1/usuarios/{} -> 404", baseUrl, id);
                return Optional.empty();
            } catch (ResourceAccessException e) {
                boolean conexionRechazada = e.getMessage() != null && e.getMessage().contains("Connection refused");
                if (intento == 1 && conexionRechazada) {
                    log.info("ms-usuarios rechazó la conexión, se reintenta una vez");
                    pausa(200);
                    continue;
                }
                log.warn("GET {}/api/v1/usuarios/{} falló en {} ms: {}", baseUrl, id, milisDesde(inicio), e.getMessage());
                throw e;
            }
        }
    }

    private ResultadoUsuario desdeCache(Long id, Throwable error) {
        Copia copia = cache.get(id);
        if (copia != null && copia.guardadoEn().plus(VIDA_CACHE).isAfter(Instant.now())) {
            log.warn("ms-usuarios no disponible ({}); se usa la copia en caché del usuario {}", error.toString(), id);
            return new ResultadoUsuario(Optional.of(copia.usuario()), true);
        }
        throw new UsuariosNoDisponibleException("ms-usuarios no está disponible y no hay copia del usuario " + id, error);
    }

    private static void pausa(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static long milisDesde(long inicioNanos) {
        return (System.nanoTime() - inicioNanos) / 1_000_000;
    }
}
