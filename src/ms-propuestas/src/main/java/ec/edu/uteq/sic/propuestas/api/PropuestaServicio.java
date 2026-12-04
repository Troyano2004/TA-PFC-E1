package ec.edu.uteq.sic.propuestas.api;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ec.edu.uteq.sic.propuestas.cliente.ResultadoUsuario;
import ec.edu.uteq.sic.propuestas.cliente.UsuarioDto;
import ec.edu.uteq.sic.propuestas.cliente.UsuariosClient;
import ec.edu.uteq.sic.propuestas.dominio.Propuesta;
import ec.edu.uteq.sic.propuestas.dominio.Propuesta.Estado;
import ec.edu.uteq.sic.propuestas.dominio.PropuestaRepositorio;
import ec.edu.uteq.sic.propuestas.error.ApiExcepcion;
import ec.edu.uteq.sic.propuestas.eventos.EventoSaliente;
import ec.edu.uteq.sic.propuestas.eventos.EventoSalienteRepositorio;
import ec.edu.uteq.sic.propuestas.eventos.PropuestaDecidida;
import tools.jackson.databind.json.JsonMapper;

@Service
public class PropuestaServicio {

    private static final Logger log = LoggerFactory.getLogger(PropuestaServicio.class);
    private static final ZoneId ZONA = ZoneId.of("America/Guayaquil");
    private static final Set<Estado> ACTIVAS = EnumSet.of(Estado.ENVIADA, Estado.EN_REVISION, Estado.APROBADA);

    private final PropuestaRepositorio propuestas;
    private final EventoSalienteRepositorio salida;
    private final UsuariosClient usuarios;
    private final JsonMapper json;

    public PropuestaServicio(PropuestaRepositorio propuestas, EventoSalienteRepositorio salida,
                             UsuariosClient usuarios, JsonMapper json) {
        this.propuestas = propuestas;
        this.salida = salida;
        this.usuarios = usuarios;
        this.json = json;
    }

    /** El estudiante ve las suyas, el docente las que dirige y el coordinador todas (RNF-08 y HU-02). */
    @Transactional(readOnly = true)
    public Page<Propuesta> listar(Solicitante quien, Estado estado, int pagina, int tamano) {
        if (pagina < 1 || tamano < 1 || tamano > 100) {
            throw new ApiExcepcion(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO",
                    "pagina debe ser 1 o más y tamano debe estar entre 1 y 100");
        }
        Set<Estado> estados = estado == null ? EnumSet.allOf(Estado.class) : EnumSet.of(estado);
        Pageable pageable = PageRequest.of(pagina - 1, tamano, Sort.by(Sort.Direction.DESC, "fechaEnvio").and(Sort.by("id")));
        return switch (quien.rol()) {
            case "ESTUDIANTE" -> propuestas.findByIdEstudianteAndEstadoIn(quien.id(), estados, pageable);
            case "DOCENTE" -> propuestas.findByIdTutorAndEstadoIn(quien.id(), estados, pageable);
            default -> propuestas.findByEstadoIn(estados, pageable);
        };
    }

    /** Sin transacción abierta: no se retiene una conexión a la base mientras se espera a ms-usuarios. */
    public PropuestaDetalle detalle(Long id, Solicitante quien) {
        Propuesta p = buscarVisible(id, quien);
        ResultadoUsuario estudiante = usuarios.obtener(p.getIdEstudiante(), quien.autorizacion());
        ResultadoUsuario tutor = usuarios.obtener(p.getIdTutor(), quien.autorizacion());
        String origen = estudiante.desdeCache() || tutor.desdeCache() ? "cache" : "ms-usuarios";
        return new PropuestaDetalle(p.getId(), p.getTitulo(), p.getResumen(), p.getEstado().name(), p.getFechaEnvio(),
                estudiante.usuario().orElse(null), tutor.usuario().orElse(null), p.getObservaciones(),
                p.getFechaDecision(), origen);
    }

    @Transactional
    public Propuesta registrar(NuevaPropuesta nueva, Solicitante quien) {
        if (propuestas.existsByIdEstudianteAndEstadoIn(quien.id(), ACTIVAS)) {
            throw new ApiExcepcion(HttpStatus.CONFLICT, "PROPUESTA_EXISTENTE",
                    "Ya tiene una propuesta enviada, en revisión o aprobada");
        }
        UsuarioDto tutor = usuarios.obtener(nueva.idTutor(), quien.autorizacion()).usuario()
                .orElseThrow(() -> new ApiExcepcion(HttpStatus.NOT_FOUND, "TUTOR_NO_ENCONTRADO",
                        "No existe el usuario " + nueva.idTutor()));
        if (!"DOCENTE".equals(tutor.rol())) {
            throw new ApiExcepcion(HttpStatus.BAD_REQUEST, "TUTOR_NO_ES_DOCENTE",
                    "El usuario " + nueva.idTutor() + " no es docente y no puede ser tutor");
        }
        Propuesta guardada = propuestas.save(new Propuesta(nueva.titulo().trim(), nueva.resumen().trim(),
                quien.id(), nueva.idTutor(), LocalDate.now(ZONA)));
        log.info("Propuesta {} registrada por el estudiante {}", guardada.getId(), quien.id());
        return guardada;
    }

    /**
     * Guarda la decisión y el evento propuesta.decidida en la misma transacción (tabla de salida).
     * Si la transacción falla, no queda ni la decisión ni el evento.
     */
    @Transactional
    public Propuesta decidir(Long id, PeticionDecision peticion, Solicitante quien) {
        Propuesta p = propuestas.findById(id).orElseThrow(() -> noEncontrada(id));
        Instant ahora = Instant.now();
        p.decidir(peticion.decision(), peticion.observaciones(), quien.id(), ahora);

        PropuestaDecidida evento = new PropuestaDecidida(UUID.randomUUID(), PropuestaDecidida.TIPO, 1,
                OffsetDateTime.ofInstant(ahora, ZONA), p.getId(), p.getIdEstudiante(), p.getIdTutor(),
                p.getEstado().name(), p.getObservaciones(), quien.id());
        salida.save(new EventoSaliente(evento.idEvento(), evento.tipo(), json.writeValueAsString(evento), ahora));
        log.info("Propuesta {} {} por {}; evento {} en la tabla de salida", id, p.getEstado(), quien.id(), evento.idEvento());
        return p;
    }

    private Propuesta buscarVisible(Long id, Solicitante quien) {
        Propuesta p = propuestas.findById(id).orElseThrow(() -> noEncontrada(id));
        boolean propia = switch (quien.rol()) {
            case "ESTUDIANTE" -> p.getIdEstudiante().equals(quien.id());
            case "DOCENTE" -> p.getIdTutor().equals(quien.id());
            default -> true;
        };
        if (!propia) {
            throw new ApiExcepcion(HttpStatus.FORBIDDEN, "SIN_PERMISO",
                    "No tiene permiso para ver la propuesta " + id);
        }
        return p;
    }

    private static ApiExcepcion noEncontrada(Long id) {
        return new ApiExcepcion(HttpStatus.NOT_FOUND, "PROPUESTA_NO_ENCONTRADA", "No existe la propuesta " + id);
    }

    /** Quién hace la petición, según el JWT. */
    public record Solicitante(Long id, String rol, String autorizacion) {
    }

}
