package ec.edu.uteq.sic.usuarios.dominio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import ec.edu.uteq.sic.usuarios.dominio.Usuario.Rol;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    Page<Usuario> findByRol(Rol rol, Pageable pageable);

    List<Usuario> findByContrasenaHashIsNull();
}
