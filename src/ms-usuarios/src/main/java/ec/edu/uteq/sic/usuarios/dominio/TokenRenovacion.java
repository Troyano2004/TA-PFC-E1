package ec.edu.uteq.sic.usuarios.dominio;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Token de renovación. Se guarda solo su hash SHA-256: si alguien copia la tabla,
 * no puede usar los tokens. Cada token se usa una sola vez (al renovar se revoca y se emite otro).
 */
@Entity
@Table(name = "token_renovacion")
public class TokenRenovacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "expira_en", nullable = false)
    private Instant expiraEn;

    @Column(nullable = false)
    private boolean revocado = false;

    protected TokenRenovacion() {
    }

    public TokenRenovacion(Long idUsuario, String tokenHash, Instant expiraEn) {
        this.idUsuario = idUsuario;
        this.tokenHash = tokenHash;
        this.expiraEn = expiraEn;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public boolean vigente(Instant ahora) {
        return !revocado && ahora.isBefore(expiraEn);
    }

    public void revocar() {
        this.revocado = true;
    }
}
