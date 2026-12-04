package ec.edu.uteq.sic.usuarios.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.uteq.sic.usuarios.dominio.Usuario.Rol;
import ec.edu.uteq.sic.usuarios.dominio.UsuarioRepositorio;
import ec.edu.uteq.sic.usuarios.error.ApiExcepcion;

@RestController
@Validated
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private static final Logger log = LoggerFactory.getLogger(UsuarioController.class);

    private final UsuarioRepositorio repositorio;

    public UsuarioController(UsuarioRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping
    public Pagina<UsuarioVista> listar(@RequestParam(required = false) Rol rol,
                                       @RequestParam(defaultValue = "1") int pagina,
                                       @RequestParam(defaultValue = "20") int tamano) {
        Pageable pageable = paginacion(pagina, tamano);
        var resultado = rol == null ? repositorio.findAll(pageable) : repositorio.findByRol(rol, pageable);
        log.info("GET /api/v1/usuarios rol={} pagina={} -> {} usuarios", rol, pagina, resultado.getNumberOfElements());
        return Pagina.de(resultado, UsuarioVista::de);
    }

    @GetMapping("/yo")
    public UsuarioVista yo(@AuthenticationPrincipal Jwt jwt) {
        return obtener(Long.valueOf(jwt.getSubject()));
    }

    @GetMapping("/{id}")
    public UsuarioVista obtener(@PathVariable Long id) {
        return repositorio.findById(id)
                .map(UsuarioVista::de)
                .orElseThrow(() -> new ApiExcepcion(HttpStatus.NOT_FOUND, "USUARIO_NO_ENCONTRADO",
                        "No existe el usuario " + id));
    }

    static Pageable paginacion(int pagina, int tamano) {
        if (pagina < 1 || tamano < 1 || tamano > 100) {
            throw new ApiExcepcion(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO",
                    "pagina debe ser 1 o más y tamano debe estar entre 1 y 100");
        }
        return PageRequest.of(pagina - 1, tamano, Sort.by("id"));
    }
}
