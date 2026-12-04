package ec.edu.uteq.sic.propuestas.eventos;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Tabla de salida (outbox). El evento se guarda en la misma transacción que el cambio de estado,
 * y PublicadorEventos lo envía a RabbitMQ después. Si RabbitMQ está caído, la decisión igual queda
 * guardada y el evento sale cuando el broker vuelve (ADR-004).
 */
@Entity
@Table(name = "evento_saliente")
public class EventoSaliente {

    @Id
    private UUID id;

    @Column(nullable = false, length = 60)
    private String tipo;

    @Column(nullable = false, columnDefinition = "text")
    private String carga;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    @Column(name = "publicado_en")
    private Instant publicadoEn;

    @Column(nullable = false)
    private int intentos;

    protected EventoSaliente() {
    }

    public EventoSaliente(UUID id, String tipo, String carga, Instant creadoEn) {
        this.id = id;
        this.tipo = tipo;
        this.carga = carga;
        this.creadoEn = creadoEn;
    }

    public UUID getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public String getCarga() {
        return carga;
    }

    public void marcarPublicado(Instant ahora) {
        this.publicadoEn = ahora;
    }

    public void sumarIntento() {
        this.intentos++;
    }
}
