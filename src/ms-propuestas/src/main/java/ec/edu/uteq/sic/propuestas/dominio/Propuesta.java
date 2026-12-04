package ec.edu.uteq.sic.propuestas.dominio;

import java.time.Instant;
import java.time.LocalDate;

import org.springframework.http.HttpStatus;

import ec.edu.uteq.sic.propuestas.error.ApiExcepcion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * Propuesta de tema de titulación. Guarda solo los id del estudiante y del tutor:
 * sus datos son de ms-usuarios y se piden por la API cuando hacen falta.
 */
@Entity
@Table(name = "propuesta")
public class Propuesta {

    public enum Estado {
        ENVIADA,
        EN_REVISION,
        APROBADA,
        RECHAZADA
    }

    public enum Decision {
        APROBADA,
        RECHAZADA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 250)
    private String titulo;

    @Column(nullable = false, length = 2000)
    private String resumen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado;

    @Column(name = "fecha_envio", nullable = false)
    private LocalDate fechaEnvio;

    @Column(name = "id_estudiante", nullable = false)
    private Long idEstudiante;

    @Column(name = "id_tutor", nullable = false)
    private Long idTutor;

    @Column(length = 1000)
    private String observaciones;

    @Column(name = "decidida_por")
    private Long decididaPor;

    @Column(name = "fecha_decision")
    private Instant fechaDecision;

    /** Bloqueo optimista: si dos personas deciden a la vez, la segunda recibe 409. */
    @Version
    private long version;

    protected Propuesta() {
    }

    public Propuesta(String titulo, String resumen, Long idEstudiante, Long idTutor, LocalDate fechaEnvio) {
        this.titulo = titulo;
        this.resumen = resumen;
        this.idEstudiante = idEstudiante;
        this.idTutor = idTutor;
        this.fechaEnvio = fechaEnvio;
        this.estado = Estado.ENVIADA;
    }

    /**
     * Registra la decisión de la comisión (HU-02). Solo se decide una propuesta ENVIADA o EN_REVISION,
     * y un rechazo sin observaciones no se acepta (flujo alternativo de CU02).
     */
    public void decidir(Decision decision, String observaciones, Long idCoordinador, Instant ahora) {
        if (estado != Estado.ENVIADA && estado != Estado.EN_REVISION) {
            throw new ApiExcepcion(HttpStatus.CONFLICT, "ESTADO_NO_PERMITE_DECISION",
                    "La propuesta " + id + " ya está " + estado + " y no admite otra decisión");
        }
        boolean sinObservaciones = observaciones == null || observaciones.isBlank();
        if (decision == Decision.RECHAZADA && sinObservaciones) {
            throw new ApiExcepcion(HttpStatus.BAD_REQUEST, "OBSERVACIONES_OBLIGATORIAS",
                    "Para rechazar una propuesta hay que registrar las observaciones");
        }
        this.estado = decision == Decision.APROBADA ? Estado.APROBADA : Estado.RECHAZADA;
        this.observaciones = sinObservaciones ? null : observaciones.trim();
        this.decididaPor = idCoordinador;
        this.fechaDecision = ahora;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getResumen() {
        return resumen;
    }

    public Estado getEstado() {
        return estado;
    }

    public LocalDate getFechaEnvio() {
        return fechaEnvio;
    }

    public Long getIdEstudiante() {
        return idEstudiante;
    }

    public Long getIdTutor() {
        return idTutor;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public Long getDecididaPor() {
        return decididaPor;
    }

    public Instant getFechaDecision() {
        return fechaDecision;
    }
}
