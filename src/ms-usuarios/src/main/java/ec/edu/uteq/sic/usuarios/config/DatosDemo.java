package ec.edu.uteq.sic.usuarios.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ec.edu.uteq.sic.usuarios.dominio.UsuarioRepositorio;

/**
 * Los usuarios de prueba se crean con la migración V2 sin contraseña. Al arrancar, si la variable
 * DEMO_CONTRASENA tiene valor, se les asigna su hash BCrypt. Así ninguna contraseña ni hash queda
 * escrita en el repositorio, y en un entorno real basta con dejar la variable vacía.
 */
@Component
public class DatosDemo implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosDemo.class);

    private final UsuarioRepositorio usuarios;
    private final PasswordEncoder contrasenas;
    private final String contrasenaDemo;

    public DatosDemo(UsuarioRepositorio usuarios, PasswordEncoder contrasenas,
                     @Value("${sic.demo.contrasena:}") String contrasenaDemo) {
        this.usuarios = usuarios;
        this.contrasenas = contrasenas;
        this.contrasenaDemo = contrasenaDemo;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        var sinContrasena = usuarios.findByContrasenaHashIsNull();
        if (contrasenaDemo.isBlank()) {
            log.warn("DEMO_CONTRASENA está vacía: {} usuarios de prueba quedan sin poder iniciar sesión",
                    sinContrasena.size());
            return;
        }
        sinContrasena.forEach(u -> u.setContrasenaHash(contrasenas.encode(contrasenaDemo)));
        usuarios.saveAll(sinContrasena);
        log.info("ms-usuarios listo: {} usuarios en la base, {} recibieron la contraseña de prueba",
                usuarios.count(), sinContrasena.size());
    }
}
