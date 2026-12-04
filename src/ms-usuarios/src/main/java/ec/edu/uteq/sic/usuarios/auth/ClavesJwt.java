package ec.edu.uteq.sic.usuarios.auth;

import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.HexFormat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.nimbusds.jose.jwk.RSAKey;

/**
 * Par de claves RSA con el que ms-usuarios firma los JWT (RS256).
 *
 * La clave privada llega en la variable de entorno JWT_CLAVE_PRIVADA (PEM PKCS#8), que se define
 * en el archivo .env de cada máquina y nunca en el repositorio. Si la variable está vacía, se genera
 * un par nuevo al arrancar: sirve para la prueba de concepto, pero los tokens emitidos dejan de valer
 * cuando el contenedor se reinicia.
 */
public final class ClavesJwt {

    private static final Logger log = LoggerFactory.getLogger(ClavesJwt.class);

    private final RSAKey jwk;

    private ClavesJwt(RSAPublicKey publica, RSAPrivateCrtKey privada) {
        this.jwk = new RSAKey.Builder(publica)
                .privateKey(privada)
                .keyID(identificador(publica))
                .build();
    }

    public static ClavesJwt desdePemOGenerar(String pem) {
        try {
            if (pem == null || pem.isBlank()) {
                log.warn("JWT_CLAVE_PRIVADA está vacía: se genera un par de claves temporal. "
                        + "Los tokens dejarán de valer si el servicio se reinicia.");
                KeyPairGenerator generador = KeyPairGenerator.getInstance("RSA");
                generador.initialize(2048);
                KeyPair par = generador.generateKeyPair();
                return new ClavesJwt((RSAPublicKey) par.getPublic(), (RSAPrivateCrtKey) par.getPrivate());
            }
            RSAPrivateCrtKey privada = leerPrivada(pem);
            RSAPublicKey publica = (RSAPublicKey) KeyFactory.getInstance("RSA")
                    .generatePublic(new RSAPublicKeySpec(privada.getModulus(), privada.getPublicExponent()));
            log.info("Clave de firma del JWT cargada desde JWT_CLAVE_PRIVADA");
            return new ClavesJwt(publica, privada);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new IllegalStateException("JWT_CLAVE_PRIVADA no es una clave RSA PKCS#8 válida", e);
        }
    }

    static RSAPrivateCrtKey leerPrivada(String pem) throws GeneralSecurityException {
        String base64 = pem
                .replace("\\n", "\n")
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] der = Base64.getDecoder().decode(base64);
        return (RSAPrivateCrtKey) KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
    }

    /** Identificador de la clave (kid): los primeros 16 caracteres del SHA-256 del módulo. */
    private static String identificador(RSAPublicKey publica) {
        try {
            byte[] modulo = publica.getModulus().toByteArray();
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(modulo);
            return "sic-" + HexFormat.of().formatHex(hash).substring(0, 16);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("La JVM no tiene SHA-256", e);
        }
    }

    public RSAKey jwk() {
        return jwk;
    }

    public RSAPublicKey publica() {
        try {
            return jwk.toRSAPublicKey();
        } catch (com.nimbusds.jose.JOSEException e) {
            throw new IllegalStateException(e);
        }
    }
}
