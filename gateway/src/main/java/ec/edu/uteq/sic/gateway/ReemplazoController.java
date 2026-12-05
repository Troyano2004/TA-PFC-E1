package ec.edu.uteq.sic.gateway;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Respuesta de reemplazo del cortocircuito de cada ruta. Cuando un servicio está caído, no responde
 * en el tiempo límite o su cortocircuito está abierto, el usuario recibe un 503 claro en menos de
 * 6 segundos, en lugar de una página en blanco o una espera sin fin.
 */
@RestController
public class ReemplazoController {

    @RequestMapping("/fallback/{servicio}")
    public Mono<Void> servicioNoDisponible(@PathVariable String servicio, ServerWebExchange exchange) {
        return Problemas.escribir(exchange, HttpStatus.SERVICE_UNAVAILABLE, "SERVICIO_NO_DISPONIBLE",
                "El servicio de " + servicio + " no está disponible en este momento. Intente de nuevo en unos minutos");
    }
}
