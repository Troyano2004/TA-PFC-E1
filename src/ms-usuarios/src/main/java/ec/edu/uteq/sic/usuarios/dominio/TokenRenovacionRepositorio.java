package ec.edu.uteq.sic.usuarios.dominio;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenRenovacionRepositorio extends JpaRepository<TokenRenovacion, Long> {

    Optional<TokenRenovacion> findByTokenHash(String tokenHash);
}
