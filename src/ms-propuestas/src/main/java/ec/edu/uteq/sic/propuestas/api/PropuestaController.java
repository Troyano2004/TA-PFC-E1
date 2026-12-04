package ec.edu.uteq.sic.propuestas.api;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.uteq.sic.propuestas.api.PropuestaServicio.Solicitante;
import ec.edu.uteq.sic.propuestas.dominio.Propuesta;
import ec.edu.uteq.sic.propuestas.dominio.Propuesta.Estado;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/propuestas")
public class PropuestaController {

    private final PropuestaServicio servicio;

    public PropuestaController(PropuestaServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public Pagina<PropuestaResumen> listar(@AuthenticationPrincipal Jwt jwt,
                                           @RequestParam(required = false) Estado estado,
                                           @RequestParam(defaultValue = "1") int pagina,
                                           @RequestParam(defaultValue = "20") int tamano) {
        return Pagina.de(servicio.listar(solicitante(jwt), estado, pagina, tamano), PropuestaResumen::de);
    }

    @GetMapping("/{id}")
    public PropuestaDetalle obtener(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return servicio.detalle(id, solicitante(jwt));
    }

    @PostMapping
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public ResponseEntity<PropuestaResumen> registrar(@AuthenticationPrincipal Jwt jwt,
                                                      @Valid @RequestBody NuevaPropuesta nueva) {
        Propuesta p = servicio.registrar(nueva, solicitante(jwt));
        return ResponseEntity.created(URI.create("/api/v1/propuestas/" + p.getId())).body(PropuestaResumen.de(p));
    }

    @PutMapping("/{id}/decision")
    @PreAuthorize("hasRole('COORDINADOR')")
    public PropuestaResumen decidir(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                    @Valid @RequestBody PeticionDecision peticion) {
        return PropuestaResumen.de(servicio.decidir(id, peticion, solicitante(jwt)));
    }

    private static Solicitante solicitante(Jwt jwt) {
        return new Solicitante(Long.valueOf(jwt.getSubject()), jwt.getClaimAsString("rol"),
                "Bearer " + jwt.getTokenValue());
    }
}
