package ec.edu.uteq.sic.propuestas.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Topología de mensajería (sección de comunicación asincrónica y ADR-004).
 *
 * Los servicios publican en el exchange de tipo topic "sic.eventos" con la clave igual al tipo del
 * evento. La cola de ms-notificaciones es durable y se declara también aquí, así que existe aunque
 * ms-notificaciones no haya arrancado: los eventos esperan en ella. Un mensaje que el consumidor
 * rechaza tres veces pasa a la cola de mensajes fallidos en lugar de perderse.
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "sic.eventos";
    public static final String EXCHANGE_FALLIDOS = "sic.eventos.fallidos";
    public static final String COLA_NOTIFICACIONES = "notificaciones.eventos";
    public static final String COLA_FALLIDOS = "notificaciones.eventos.fallidos";

    @Bean
    TopicExchange exchangeEventos() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    TopicExchange exchangeFallidos() {
        return new TopicExchange(EXCHANGE_FALLIDOS, true, false);
    }

    @Bean
    Queue colaNotificaciones() {
        return QueueBuilder.durable(COLA_NOTIFICACIONES)
                .deadLetterExchange(EXCHANGE_FALLIDOS)
                .build();
    }

    @Bean
    Queue colaFallidos() {
        return QueueBuilder.durable(COLA_FALLIDOS).build();
    }

    @Bean
    Binding notificacionesRecibeTodo(Queue colaNotificaciones, TopicExchange exchangeEventos) {
        return BindingBuilder.bind(colaNotificaciones).to(exchangeEventos).with("#");
    }

    @Bean
    Binding fallidosRecibeTodo(Queue colaFallidos, TopicExchange exchangeFallidos) {
        return BindingBuilder.bind(colaFallidos).to(exchangeFallidos).with("#");
    }
}
