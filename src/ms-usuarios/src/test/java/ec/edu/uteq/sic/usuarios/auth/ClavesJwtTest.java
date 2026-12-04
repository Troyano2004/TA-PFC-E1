package ec.edu.uteq.sic.usuarios.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.KeyPairGenerator;
import java.util.Base64;

import org.junit.jupiter.api.Test;

class ClavesJwtTest {

    @Test
    void sinVariableGeneraUnParTemporal() {
        ClavesJwt claves = ClavesJwt.desdePemOGenerar("");
        assertNotNull(claves.jwk().getKeyID());
        assertEquals(2048, claves.publica().getModulus().bitLength());
    }

    @Test
    void leeLaClaveDesdeUnPemConSaltosEscapados() throws Exception {
        KeyPairGenerator generador = KeyPairGenerator.getInstance("RSA");
        generador.initialize(2048);
        var par = generador.generateKeyPair();
        String base64 = Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(par.getPrivate().getEncoded());
        // En el .env la clave va en una sola línea con \n escritos como texto.
        String pem = ("-----BEGIN PRIVATE KEY-----\n" + base64 + "\n-----END PRIVATE KEY-----").replace("\n", "\\n");

        ClavesJwt claves = ClavesJwt.desdePemOGenerar(pem);

        assertEquals(par.getPublic(), claves.publica());
    }

    @Test
    void unaClaveMalFormadaDetieneElArranque() {
        assertThrows(IllegalStateException.class, () -> ClavesJwt.desdePemOGenerar("no-es-una-clave"));
    }

    @Test
    void elHashDelTokenDeRenovacionEsEstable() {
        assertEquals(64, TokenServicio.hash("abc").length());
        assertEquals(TokenServicio.hash("abc"), TokenServicio.hash("abc"));
    }
}
