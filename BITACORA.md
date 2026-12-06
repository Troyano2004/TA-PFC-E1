# Bitácora del equipo

<!-- Una fila por sesión de trabajo, la más reciente al final. Fecha en formato AAAA-MM-DD.
     Integrantes presentes: apellidos de quienes estuvieron. Decisiones y problemas: frases cortas y concretas,
     con el archivo o el issue cuando exista (por ejemplo, "ADR-002", "#12"). -->

| Fecha | Integrantes presentes | Decisiones tomadas | Problemas resueltos |
|---|---|---|---|
| 2026-11-17 | Bueno | Bueno crea el repositorio, la estructura de carpetas (`src/`, `docs/`, `docs/adr/`, `docs/diagramas/`, `evidencias/`), el README, el `.gitignore` y el esqueleto LaTeX del documento (`main.tex`, `datos.tex`, portada, `referencias.bib` y `sga.tex`). | |
| 2026-11-18 | Bueno, Mendoza, Zambrano, Rivas | Reunión por Discord. Revisión del enunciado de TA-PFC-E1 y de la estructura del repositorio. Se acuerda partir del sistema de titulación existente (uteq-export) y entrevistar a la coordinación de la carrera. | |
| 2026-11-19 | Bueno, Mendoza, Zambrano, Rivas | Entrevista a la Ing. Jessica Ponce, Coordinadora de la Carrera de Ingeniería de Software, grabada en video. Fotografías en `evidencias/levantamiento/` (entre ellas `entrevista-04.jpg`). Después, reunión por Discord para revisar lo que dijo y relacionarlo con los requisitos. | |
| 2026-11-20 | Bueno, Mendoza, Zambrano, Rivas | Reunión por Discord. Reparto de roles (Bueno, Arquitecto; Mendoza, Líder de Desarrollo; Zambrano, Responsable de Calidad; Rivas, Responsable de Documentación). Se parte del sistema de titulación existente (uteq-export) y se separa en microservicios por subdominio (ADR-001), con REST como mecanismo principal y RabbitMQ para los avisos (ADR-002). El esqueleto tendrá ms-usuarios (puerto 8081) y ms-propuestas (puerto 8082), en Spring Boot 4.0.2 con Java 17 y datos en memoria. | La portada y el README tenían integrantes de otro grupo; se corrigieron `docs/datos.tex` y el README. |
| 2026-11-22 | Bueno | Sube el documento LaTeX con sus secciones, los ADR-001 y ADR-002, los diagramas C4 de contexto y de contenedores, la relación de requisitos con la entrevista y el PDF del SGA. Crea el tablero en GitHub Projects y compila el documento completo. | |
| 2026-11-22 | Mendoza | Sube los servicios ms-usuarios y ms-propuestas con sus pruebas, el script de issues, la sección del plan, la sección del esqueleto, las capturas de ejecución y las instrucciones del README. Crea los issues de E1 y E2. | En la prueba del esqueleto, PowerShell 5.1 mostraba mal las tildes de la respuesta JSON porque Spring Boot 4 no incluía el charset en el Content-Type; se corrigió con `spring.servlet.encoding.force-response=true`. |
| 2026-11-22 | Zambrano | Sube los requisitos no funcionales con ISO/IEC 25010, el análisis de riesgos con los tres derivados de FORM-AC-01, las referencias en biblatex y el apéndice de verificación de referencias. | |
| 2026-11-22 | Rivas | Sube los trabajos relacionados, la tabla de aportes, las fotografías de las entrevistas y de las sesiones con usuarios, la bitácora y el guion del video. | |
| 2026-11-22 | Bueno, Mendoza, Zambrano, Rivas | Reunión por Discord con pantalla compartida. Revisión del documento compilado y del PDF de una página para el SGA antes de la entrega. Captura en `evidencias/fotos/sesion-discord-revision.png`; el primer bosquejo de la arquitectura está en `evidencias/fotos/sesion-diseno-bosquejo.png`. | |

## Entrega 2 (TA-PFC-E2, 30 de noviembre al 6 de diciembre de 2026)

| Fecha | Integrantes presentes | Decisiones tomadas | Problemas resueltos |
|---|---|---|---|
| 2026-12-02 | Bueno | Se reparte el trabajo de E2 por rol y por día hasta el domingo 6, con un issue por commit. Bueno quita del repositorio el esqueleto en memoria de E1 (ms-usuarios y ms-propuestas), que la E2 reemplaza con PostgreSQL. Sube el ADR-003 con la descomposición en cinco servicios y el dueño de cada dato. | Antes de subir nada se levantó todo con `docker compose up --build` en una copia aparte del repositorio. Aparecieron dos fallas y se corrigieron: en Spring Boot 4 la propiedad de codificación pasó a `spring.servlet.encoding.*` (PowerShell mostraba mal las tildes) y el 503 del gateway devolvía `/fallback/...` en `instance` en vez de la ruta que pidió el usuario. |
| 2026-12-02 | Mendoza | Sube `.env.example` sin valores y agrega `.env` al `.gitignore` para que ninguna contraseña llegue al repositorio. | |
| 2026-12-02 | Zambrano | Sube el contrato `api/openapi.yaml` con los cinco servicios. | |
| 2026-12-03 | Mendoza | Sube ms-usuarios con PostgreSQL, inicio de sesión con JWT y token de renovación, y ms-propuestas con PostgreSQL, cliente de ms-usuarios con tiempo límite y publicación de eventos en RabbitMQ (#28, #30). | |
| 2026-12-03 | Zambrano | Sube las pruebas unitarias de las claves JWT y de las reglas de decisión de propuestas. | |
| 2026-12-04 | Bueno | Sube el API Gateway (JWT, límite de solicitudes con Redis y respuesta 503) y el ADR-004 con la sección de comunicación asincrónica. | |
| 2026-12-04 | Mendoza | Sube los Dockerfile de dos etapas, los `.dockerignore` y el `docker-compose.yml` con las bases, RabbitMQ, Redis y el gateway (#31). | |
| 2026-12-05 | Mendoza | Sube las secciones de seguridad entre servicios y de contenerización (#33). | La revisión con gitleaks marcó cinco coincidencias en `api/openapi.yaml`; eran los tokens de ejemplo del contrato, sin valor real. Se dejó anotado como falso positivo. |
| 2026-12-05 | Zambrano | Sube la sección del contrato REST. | |
| 2026-12-05 | Bueno | Sube el diagrama C4 de nivel 3 con las secciones de arquitectura y gateway, el ADR-005 y las cuatro capturas de la prueba de concepto. | |
| 2026-12-06 | Zambrano | Sube las secciones de resiliencia, trazabilidad y riesgos nuevos, y el apéndice con las cinco referencias verificadas. | |
| 2026-12-06 | Bueno | Se corrige la redacción de las secciones ya subidas para que suenen menos rígidas, sin cambiar datos. Se hace a mano el bosquejo de la descomposición en servicios y las rutas del gateway (`evidencias/fotos/e2-bosquejo-servicios.jpg`). Sube el registro de cambios con las observaciones de E1, la actualización del CAP y PACELC y el resumen de los ADR (#37). | En E1 el docente pidió explicar cómo evolucionó el bosquejo hasta el C4; ahora está en la sección 21. |
| 2026-12-06 | Rivas | Sube las referencias nuevas, el `main.tex` con las secciones de E2, la portada, el README, esta bitácora, la tabla de aportes y la declaración de IA, y compila el PDF final y el del SGA. | |
