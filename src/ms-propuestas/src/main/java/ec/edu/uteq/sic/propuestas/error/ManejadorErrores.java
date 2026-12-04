package ec.edu.uteq.sic.propuestas.error;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import ec.edu.uteq.sic.propuestas.cliente.UsuariosNoDisponibleException;

import jakarta.servlet.http.HttpServletRequest;

/** Convierte toda excepción en una respuesta con el formato único de error. */
@RestControllerAdvice
public class ManejadorErrores {

    private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);
    private static final MediaType PROBLEMA = MediaType.parseMediaType("application/problem+json");

    @ExceptionHandler(ApiExcepcion.class)
    ResponseEntity<Problema> negocio(ApiExcepcion e, HttpServletRequest req) {
        return responder(Problema.de(e.estado().value(), e.estado().getReasonPhrase(), e.codigo(),
                e.getMessage(), req.getRequestURI()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Problema> validacion(MethodArgumentNotValidException e, HttpServletRequest req) {
        List<Problema.ErrorCampo> errores = e.getBindingResult().getFieldErrors().stream()
                .map(f -> new Problema.ErrorCampo(f.getField(), f.getDefaultMessage()))
                .toList();
        return responder(Problema.de(400, "Bad Request", "DATOS_INVALIDOS",
                "La petición tiene datos incompletos o con formato incorrecto", req.getRequestURI(), errores));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<Problema> ilegible(Exception e, HttpServletRequest req) {
        return responder(Problema.de(400, "Bad Request", "DATOS_INVALIDOS",
                "No se pudo leer la petición: revise el JSON y los parámetros", req.getRequestURI()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<Problema> sinPermiso(AccessDeniedException e, HttpServletRequest req) {
        return responder(Problema.de(403, "Forbidden", "SIN_PERMISO",
                "Su rol no permite realizar esta operación", req.getRequestURI()));
    }

    @ExceptionHandler({NoResourceFoundException.class, HttpRequestMethodNotSupportedException.class,
            HttpMediaTypeNotSupportedException.class})
    ResponseEntity<Problema> rutaNoValida(Exception e, HttpServletRequest req) {
        int estado = ((ErrorResponse) e).getStatusCode().value();
        return responder(Problema.de(estado, HttpStatus.valueOf(estado).getReasonPhrase(), "RUTA_NO_VALIDA",
                "La ruta o el método no existen en esta API", req.getRequestURI()));
    }

    @ExceptionHandler(UsuariosNoDisponibleException.class)
    ResponseEntity<Problema> usuariosCaido(UsuariosNoDisponibleException e, HttpServletRequest req) {
        log.warn("Respondiendo 503: {}", e.getMessage());
        return responder(Problema.de(503, "Service Unavailable", "SERVICIO_NO_DISPONIBLE",
                "Los datos de usuarios no están disponibles en este momento. Intente de nuevo en unos minutos",
                req.getRequestURI()));
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ResponseEntity<Problema> concurrencia(ObjectOptimisticLockingFailureException e, HttpServletRequest req) {
        return responder(Problema.de(409, "Conflict", "MODIFICADA_POR_OTRO",
                "Otra persona modificó la propuesta al mismo tiempo. Recargue y vuelva a intentar",
                req.getRequestURI()));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Problema> inesperado(Exception e, HttpServletRequest req) {
        log.error("Error no controlado en {}", req.getRequestURI(), e);
        return responder(Problema.de(500, "Internal Server Error", "ERROR_INTERNO",
                "Ocurrió un error inesperado. Intente de nuevo en unos minutos", req.getRequestURI()));
    }

    private static ResponseEntity<Problema> responder(Problema p) {
        return ResponseEntity.status(HttpStatus.valueOf(p.status())).contentType(PROBLEMA).body(p);
    }
}
