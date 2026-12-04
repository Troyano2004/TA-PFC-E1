package ec.edu.uteq.sic.propuestas.api;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

/** Formato común de los listados: la página empieza en 1, como en api/openapi.yaml. */
public record Pagina<T>(List<T> contenido, int pagina, int tamano, long totalElementos, int totalPaginas) {

    public static <E, T> Pagina<T> de(Page<E> page, Function<E, T> convertir) {
        return new Pagina<>(page.getContent().stream().map(convertir).toList(),
                page.getNumber() + 1, page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
