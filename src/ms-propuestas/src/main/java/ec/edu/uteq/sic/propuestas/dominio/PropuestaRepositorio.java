package ec.edu.uteq.sic.propuestas.dominio;

import java.util.Collection;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import ec.edu.uteq.sic.propuestas.dominio.Propuesta.Estado;

public interface PropuestaRepositorio extends JpaRepository<Propuesta, Long> {

    Page<Propuesta> findByEstadoIn(Collection<Estado> estados, Pageable pageable);

    Page<Propuesta> findByIdEstudianteAndEstadoIn(Long idEstudiante, Collection<Estado> estados, Pageable pageable);

    Page<Propuesta> findByIdTutorAndEstadoIn(Long idTutor, Collection<Estado> estados, Pageable pageable);

    boolean existsByIdEstudianteAndEstadoIn(Long idEstudiante, Collection<Estado> estados);
}
