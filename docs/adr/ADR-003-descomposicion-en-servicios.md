# ADR-003: Descomposición en servicios y datos de cada uno

- Estado: aceptada
- Fecha: 2026-12-03
- Responsable: Bueno Troya Erwin Daniel (Arquitecto)
- Relacionado con: ADR-001, ADR-004, `docs/diagramas/c4-nivel3-componentes.drawio`, `api/openapi.yaml`

## Contexto

ADR-001 eligió microservicios por subdominio y dejó una tabla con cinco servicios. En E1 esa tabla era una intención: no decía qué tablas son de cada servicio, qué pasa con las historias que tocan dos subdominios ni dónde cae cada ruta del API. Para la E2 hay que cerrarlo, porque el contrato OpenAPI, el `docker-compose.yml` y la matriz de trazabilidad dependen de esa respuesta.

Al revisar las trece historias de usuario aparecieron tres casos dudosos:

1. HU-12 (aprobar el tema) y HU-01 (subir la propuesta) son dos pasos del mismo trámite. ¿Un servicio de "temas" aparte o dentro de ms-propuestas?
2. HU-04 y HU-13 (tutorías y sus actas) usan el director asignado y alimentan el expediente del documento. ¿Van con documentos, con evaluación o en un servicio propio?
3. HU-09 (asignar director y tribunal) aparecía en E1 repartida entre ms-propuestas y ms-evaluacion. Una historia con dos dueños termina con dos copias del mismo dato.

## Opciones consideradas

### Opción A: un servicio por entidad

Temas, propuestas, documentos, tutorías, tribunales, calificaciones y actas, cada uno en su servicio.

- A favor: servicios muy pequeños y fáciles de leer.
- En contra: casi toda acción cruza dos o tres servicios. Aprobar un tema y registrar la propuesta pasaría por dos bases sin transacción. ADR-001 ya descartó dividir por entidad.

### Opción B: los cinco servicios de ADR-001, con reglas de pertenencia

Cada dato tiene un solo servicio dueño. Para decidir el dueño se usa una pregunta: ¿qué servicio necesita que el dato sea exacto para tomar una decisión?

- A favor: las decisiones que exigen consistencia fuerte (tabla CAP de E1) quedan dentro de una sola base.
- En contra: ms-documentos queda más grande que los demás, porque reúne documento, revisión y tutorías.

## Decisión

Elegimos la opción B. Quedan cinco servicios y el gateway:

| Servicio | Datos que le pertenecen | Rutas del gateway | Historias |
|---|---|---|---|
| ms-usuarios | cuentas, rol, hash BCrypt de la contraseña, tokens de renovación | `/api/v1/auth`, `/api/v1/usuarios` | (RNF-08) |
| ms-propuestas | temas, propuestas, decisión de la comisión, tutor elegido | `/api/v1/propuestas` | HU-01, HU-02, HU-12 |
| ms-documentos | versiones del documento con su SHA-256, revisión del director, validación de habilitantes, tutorías y actas de tutoría | `/api/v1/documentos`, `/api/v1/tutorias` | HU-04, HU-05, HU-08, HU-10, HU-13 |
| ms-evaluacion | resolución de director y tribunal, sustentación, calificaciones, actas de calificación y legalización | `/api/v1/sustentaciones`, `/api/v1/actas` | HU-06, HU-07, HU-09, HU-11 |
| ms-notificaciones | avisos enviados y pendientes, id de eventos ya procesados | `/api/v1/notificaciones`, `/ws` | HU-03 |

Respuestas a los tres casos:

1. Los temas quedan en ms-propuestas. La regla "sin tema aprobado no hay propuesta" se cumple dentro de una sola base.
2. Las tutorías quedan en ms-documentos. El acta de tutoría se adjunta al expediente del documento y el reglamento exige cinco asesorías por corte antes de evaluar (Art. 57), un dato que revisa el mismo servicio que guarda el documento.
3. HU-09 pasa entera a ms-evaluacion. El tribunal solo sirve para calificar, y ms-evaluacion es quien lo necesita exacto. ms-propuestas deja de registrar el tribunal; el tutor elegido por el estudiante sigue en ms-propuestas.

Regla de datos (se mantiene de E1): cada servicio tiene su base PostgreSQL y ningún otro servicio se conecta a ella. En `docker-compose.yml` esto no queda solo escrito: cada base está en una red de Docker a la que solo entra su servicio. Un dato ajeno se obtiene de dos formas:

- por la API del dueño, cuando hace falta el valor exacto en ese momento (ms-documentos pregunta a ms-propuestas si la propuesta está APROBADA; ms-evaluacion pregunta a ms-documentos si el director aprobó);
- por un evento, cuando basta una copia que puede llegar unos segundos tarde (ms-notificaciones arma el aviso con los datos del evento).

## Consecuencias

Positivas:

- Las decisiones PC/EC de la tabla CAP se toman dentro de una sola base: decisión de la propuesta, aprobación del documento, calificaciones y acta.
- Cada ruta del contrato tiene un solo servicio de destino, y la tabla de rutas del gateway sale directamente de esta tabla.
- La matriz de trazabilidad queda sin historias huérfanas ni servicios sin historia.

Negativas y cómo las manejamos:

- ms-documentos es el servicio más grande y el que recibe el pico de subidas. Es también el que se escala en RNF-03, así que tenerlo separado sigue siendo correcto. Si en la Semana 7 crece demasiado, la primera candidata a salir son las tutorías.
- ms-usuarios no atiende una historia propia. Lo dejamos así porque es la base de RNF-08: sin él no hay JWT ni roles.
- Mostrar el nombre de un usuario obliga a llamar a ms-usuarios. Se maneja con tiempo límite, cortocircuito y una copia en caché de 10 minutos (ADR-004).
