-- BD propuestas: solo ms-propuestas se conecta a esta base.
-- id_estudiante e id_tutor son id de ms-usuarios: no hay clave foránea hacia otra base.
CREATE TABLE propuesta (
    id              BIGSERIAL     PRIMARY KEY,
    titulo          VARCHAR(250)  NOT NULL,
    resumen         VARCHAR(2000) NOT NULL,
    estado          VARCHAR(20)   NOT NULL CHECK (estado IN ('ENVIADA', 'EN_REVISION', 'APROBADA', 'RECHAZADA')),
    fecha_envio     DATE          NOT NULL,
    id_estudiante   BIGINT        NOT NULL,
    id_tutor        BIGINT        NOT NULL,
    observaciones   VARCHAR(1000),
    decidida_por    BIGINT,
    fecha_decision  TIMESTAMPTZ,
    version         BIGINT        NOT NULL DEFAULT 0
);

CREATE INDEX idx_propuesta_estudiante ON propuesta (id_estudiante);
CREATE INDEX idx_propuesta_tutor ON propuesta (id_tutor);

-- Tabla de salida (outbox) de los eventos de este servicio (ADR-004).
CREATE TABLE evento_saliente (
    id            UUID        PRIMARY KEY,
    tipo          VARCHAR(60) NOT NULL,
    carga         TEXT        NOT NULL,
    creado_en     TIMESTAMPTZ NOT NULL,
    publicado_en  TIMESTAMPTZ,
    intentos      INT         NOT NULL DEFAULT 0
);

CREATE INDEX idx_evento_pendiente ON evento_saliente (creado_en) WHERE publicado_en IS NULL;
