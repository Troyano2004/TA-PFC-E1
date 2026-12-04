-- Las mismas tres propuestas del esqueleto de E1.
INSERT INTO propuesta (id, titulo, resumen, estado, fecha_envio, id_estudiante, id_tutor) VALUES
    (1, 'Aplicación móvil para el seguimiento de prácticas preprofesionales',
        'Aplicación Android para que el estudiante registre sus horas de práctica y el tutor las valide.',
        'EN_REVISION', DATE '2026-11-10', 1, 10),
    (2, 'Sistema de alerta temprana de deserción estudiantil con aprendizaje automático',
        'Modelo de clasificación con datos académicos para avisar a la coordinación de estudiantes en riesgo.',
        'APROBADA', DATE '2026-10-28', 2, 11),
    (3, 'Plataforma web para la reserva de laboratorios de la facultad',
        'Aplicación web para reservar laboratorios por horas, con aprobación del responsable de cada laboratorio.',
        'ENVIADA', DATE '2026-11-18', 3, 10);

SELECT setval('propuesta_id_seq', 100);
