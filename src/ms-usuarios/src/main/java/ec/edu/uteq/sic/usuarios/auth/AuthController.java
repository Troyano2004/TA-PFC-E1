package ec.edu.uteq.sic.usuarios.auth;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nimbusds.jose.jwk.JWKSet;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final TokenServicio tokens;
    private final ClavesJwt claves;

    public AuthController(TokenServicio tokens, ClavesJwt claves) {
        this.tokens = tokens;
        this.claves = claves;
    }

    @PostMapping("/login")
    public Sesion login(@Valid @RequestBody Credenciales credenciales) {
        return tokens.iniciarSesion(credenciales);
    }

    @PostMapping("/renovar")
    public Sesion renovar(@Valid @RequestBody PeticionRenovacion peticion) {
        return tokens.renovar(peticion.tokenRenovacion());
    }

    /**
     * Clave pública en formato JWKS. La leen el API Gateway y los demás servicios para comprobar
     * la firma de cada JWT sin llamar a ms-usuarios en cada petición.
     */
    @GetMapping(value = "/jwks", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> jwks() {
        return new JWKSet(claves.jwk().toPublicJWK()).toJSONObject();
    }
}
