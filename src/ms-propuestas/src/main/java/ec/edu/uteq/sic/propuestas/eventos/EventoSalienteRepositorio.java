package ec.edu.uteq.sic.propuestas.eventos;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoSalienteRepositorio extends JpaRepository<EventoSaliente, UUID> {

    List<EventoSaliente> findTop50ByPublicadoEnIsNullOrderByCreadoEnAsc();
}
