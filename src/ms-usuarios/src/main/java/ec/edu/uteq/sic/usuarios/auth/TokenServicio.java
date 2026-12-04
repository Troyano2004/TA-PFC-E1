package ec.edu.uteq.sic.usuarios.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ec.edu.uteq.sic.usuarios.dominio.TokenRenovacion;
import ec.edu.uteq.sic.usuarios.dominio.TokenRenovacionRepositorio;
import ec.edu.uteq.sic.usuarios.dominio.Usuario;
import ec.edu.uteq.sic.usuarios.dominio.UsuarioRepositorio;
import ec.edu.uteq.sic.usuarios.error.ApiExcepcion;

/**
 * Emite y renueva los tokens. El JWT de acceso dura como máximo 60 minutos (RNF-08) y lleva el id
 * del usuario en "sub", su rol en "rol" y su correo. El token de renovación es un valor aleatorio
 * de 256 bits que se guarda como hash y se cambia por otro cada vez que se usa.
 */
@Service
public class TokenServicio {

    private static final Logger log = LoggerFactory.getLogger(TokenServicio.class);
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final UsuarioRepositorio usuarios;
    private final TokenRenovacionRepositorio renovaciones;
    private final PasswordEncoder contrasenas;
    private final JwtEncoder firmador;
    private final ClavesJwt claves;
    private final Duration duracionAcceso;
    private final Duration duracionRenovacion;
    private final String emisor;

    public TokenServicio(UsuarioRepositorio usuarios, TokenRenovacionRepositorio renovaciones,
                         PasswordEncoder contrasenas, JwtEncoder firmador, ClavesJwt claves,
                         @Value("${sic.jwt.minutos-acceso:60}") long minutosAcceso,
                         @Value("${sic.jwt.horas-renovacion:8}") long horasRenovacion,
                         @Value("${sic.jwt.emisor:sic-uteq}") String emisor) {
        this.usuarios = usuarios;
        this.renovaciones = renovaciones;
        this.contrasenas = contrasenas;
        this.firmador = firmador;
        this.claves = claves;
        this.duracionAcceso = Duration.ofMinutes(Math.min(minutosAcceso, 60));
        this.duracionRenovacion = Duration.ofHours(horasRenovacion);
        this.emisor = emisor;
    }

    @Transactional
    public Sesion iniciarSesion(Credenciales credenciales) {
        Usuario usuario = usuarios.findByCorreoIgnoreCase(credenciales.correo())
                .filter(Usuario::isActivo)
                .filter(u -> u.getContrasenaHash() != null
                        && contrasenas.matches(credenciales.contrasena(), u.getContrasenaHash()))
                .orElseThrow(() -> {
                    log.info("Inicio de sesión rechazado para {}", credenciales.correo());
                    // Mismo mensaje si el correo no existe o la contraseña no coincide.
                    return new ApiExcepcion(HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS",
                            "El correo o la contraseña no son correctos");
                });
        log.info("Inicio de sesión de {} ({})", usuario.getCorreo(), usuario.getRol());
        return emitir(usuario);
    }

    @Transactional
    public Sesion renovar(String tokenRenovacion) {
        Instant ahora = Instant.now();
        TokenRenovacion guardado = renovaciones.findByTokenHash(hash(tokenRenovacion))
                .filter(t -> t.vigente(ahora))
                .orElseThrow(() -> new ApiExcepcion(HttpStatus.UNAUTHORIZED, "RENOVACION_INVALIDA",
                        "El token de renovación no existe, ya se usó o está vencido. Inicie sesión otra vez"));
        guardado.revocar();
        Usuario usuario = usuarios.findById(guardado.getIdUsuario())
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ApiExcepcion(HttpStatus.UNAUTHORIZED, "RENOVACION_INVALIDA",
                        "La cuenta ya no está activa"));
        return emitir(usuario);
    }

    private Sesion emitir(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(emisor)
                .subject(String.valueOf(usuario.getId()))
                .issuedAt(ahora)
                .expiresAt(ahora.plus(duracionAcceso))
                .claim("rol", usuario.getRol().name())
                .claim("correo", usuario.getCorreo())
                .build();
        JwsHeader cabecera = JwsHeader.with(SignatureAlgorithm.RS256).keyId(claves.jwk().getKeyID()).build();
        String acceso = firmador.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();

        String renovacion = aleatorio();
        renovaciones.save(new TokenRenovacion(usuario.getId(), hash(renovacion), ahora.plus(duracionRenovacion)));

        return new Sesion(acceso, "Bearer", duracionAcceso.toSeconds(), renovacion,
                new Sesion.UsuarioSesion(usuario.getId(), usuario.getNombres(), usuario.getCorreo(),
                        usuario.getRol().name()));
    }

    private static String aleatorio() {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String hash(String valor) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
