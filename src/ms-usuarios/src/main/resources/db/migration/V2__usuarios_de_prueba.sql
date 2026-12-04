-- Usuarios de prueba, los mismos del esqueleto de E1. Se crean sin contraseña:
-- DatosDemo les asigna el hash de DEMO_CONTRASENA al arrancar (ver .env.example).
INSERT INTO usuario (id, nombres, correo, rol, carrera) VALUES
    (1,  'Andrea Paola Cedeño Mora',   'acedeno@uteq.example', 'ESTUDIANTE',  'Ingeniería de Software'),
    (2,  'Luis Fernando Vera Alava',   'lvera@uteq.example',   'ESTUDIANTE',  'Ingeniería de Software'),
    (3,  'María José Torres Quinto',   'mtorres@uteq.example', 'ESTUDIANTE',  'Ingeniería de Software'),
    (10, 'Carlos Alberto Ruiz León',   'cruiz@uteq.example',   'DOCENTE',     'Ingeniería de Software'),
    (11, 'Patricia Elena Mora Bravo',  'pmora@uteq.example',   'DOCENTE',     'Ingeniería de Software'),
    (20, 'Jorge Iván Peña Salazar',    'jpena@uteq.example',   'COORDINADOR', 'Ingeniería de Software');

SELECT setval('usuario_id_seq', 100);
