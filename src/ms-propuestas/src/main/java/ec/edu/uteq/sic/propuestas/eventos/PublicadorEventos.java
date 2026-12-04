package ec.edu.uteq.sic.propuestas.eventos;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ec.edu.uteq.sic.propuestas.config.RabbitConfig;

/**
 * Lee la tabla de salida cada 2 segundos y publica en RabbitMQ lo pendiente. Un evento se marca
 * como publicado solo cuando el broker confirma que lo recibió (publisher confirms). Si RabbitMQ no
 * responde, el evento queda pendiente y se vuelve a intentar en la siguiente vuelta.
 */
@Component
public class PublicadorEventos {

    private static final Logger log = LoggerFactory.getLogger(PublicadorEventos.class);

    private final EventoSalienteRepositorio repositorio;
    private final RabbitTemplate rabbit;

    public PublicadorEventos(EventoSalienteRepositorio repositorio, RabbitTemplate rabbit) {
        this.repositorio = repositorio;
        this.rabbit = rabbit;
    }

    @Scheduled(fixedDelayString = "${sic.eventos.intervalo-ms:2000}")
    @Transactional
    public void publicarPendientes() {
        for (EventoSaliente evento : repositorio.findTop50ByPublicadoEnIsNullOrderByCreadoEnAsc()) {
            try {
                Message mensaje = MessageBuilder.withBody(evento.getCarga().getBytes(StandardCharsets.UTF_8))
                        .setContentType("application/json")
                        .setContentEncoding("UTF-8")
                        .setMessageId(evento.getId().toString())
                        .setType(evento.getTipo())
                        .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                        .build();
                rabbit.invoke(operaciones -> {
                    operaciones.send(RabbitConfig.EXCHANGE, evento.getTipo(), mensaje);
                    operaciones.waitForConfirmsOrDie(5000);
                    return null;
                });
                evento.marcarPublicado(Instant.now());
                log.info("Evento {} {} publicado en {}", evento.getTipo(), evento.getId(), RabbitConfig.EXCHANGE);
            } catch (RuntimeException e) {
                evento.sumarIntento();
                log.warn("RabbitMQ no confirmó el evento {}: queda pendiente ({})", evento.getId(), e.getMessage());
                return; // Si el broker está caído, no tiene sentido seguir con los demás en esta vuelta.
            }
        }
    }
}
