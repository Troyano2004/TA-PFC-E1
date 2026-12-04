-- BD usuarios: solo ms-usuarios se conecta a esta base.
CREATE TABLE usuario (
    id               BIGSERIAL    PRIMARY KEY,
    nombres          VARCHAR(150) NOT NULL,
    correo           VARCHAR(120) NOT NULL UNIQUE,
    rol              VARCHAR(20)  NOT NULL CHECK (rol IN ('ESTUDIANTE', 'DOCENTE', 'COORDINADOR', 'ADMINISTRADOR')),
    carrera          VARCHAR(100) NOT NULL,
    contrasena_hash  VARCHAR(100),
    activo           BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE token_renovacion (
    id          BIGSERIAL   PRIMARY KEY,
    id_usuario  BIGINT      NOT NULL REFERENCES usuario (id),
    token_hash  VARCHAR(64) NOT NULL UNIQUE,
    expira_en   TIMESTAMPTZ NOT NULL,
    revocado    BOOLEAN     NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_token_renovacion_usuario ON token_renovacion (id_usuario);
