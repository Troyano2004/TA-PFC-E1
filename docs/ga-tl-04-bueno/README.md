# GA-TL-04: contrato OpenAPI de ms-propuestas

Taller individual de Aplicaciones Distribuidas (UTEQ, 7.º B) de Bueno Troya Erwin Daniel, hecho sobre el PFC SIC-UTEQ.
Docente: Ing. Gleiston Cicerón Guerrero Ulloa. Cierre: sábado 5 de diciembre de 2026, 23:59.

## Qué hice

Escribí el contrato OpenAPI 3.0.3 de ms-propuestas, el servicio donde empieza el proceso de titulación: el estudiante registra su tema, la comisión formativa lo aprueba o lo rechaza, el estudiante sube la propuesta en PDF y la comisión toma la decisión final. El contrato tiene seis endpoints bajo `/api/v1/propuestas`, autenticación Bearer JWT y un mismo formato de error para todas las rutas (`application/problem+json`, RFC 9457). Los dos listados están paginados.

Con el contrato armé una colección de Postman que usa los mismos ejemplos, y un documento corto en LaTeX donde explico las decisiones de diseño y relaciono cada endpoint con su requisito funcional.

## Por qué está en esta carpeta

El enunciado pide `docs/api/` para el contrato y la colección, y `docs/` para el documento. En este repositorio el contrato del equipo para la entrega 2 está en `api/openapi.yaml`, en la raíz, y mis compañeros tienen sus talleres en `docs/ga-tl-04/` y `docs/ga-tl-04-mendoza/`. Para no mezclar el mío con ninguno de esos, lo puse en `docs/ga-tl-04-bueno/` y adentro mantuve la misma organización.

## Contenido

| Ruta | Qué es |
|---|---|
| `api/openapi.yaml` | Contrato OpenAPI 3.0.3 de ms-propuestas |
| `api/SIC-UTEQ-ms-propuestas.postman_collection.json` | Colección de Postman con los 6 endpoints y sus ejemplos de solicitud y respuesta |
| `api/SIC-UTEQ-local.postman_environment.json` | Entorno de Postman con `baseUrl` y `token` |
| `evidencias/validacion-swagger-editor.png` | Captura de la validación en Swagger Editor, con fecha y hora |
| `GA-TL-04-api-rest.tex` y `.pdf` | Documento del taller (toma los datos de `docs/datos.tex`) |

## Endpoints

Todos piden `Authorization: Bearer <token>`.

| Método | Ruta | Historia |
|---|---|---|
| GET | `/api/v1/propuestas` | HU-02, HU-12 |
| POST | `/api/v1/propuestas` | HU-12 |
| GET | `/api/v1/propuestas/{propuestaId}` | HU-01, HU-02 |
| PUT | `/api/v1/propuestas/{propuestaId}/archivo` | HU-01 |
| GET | `/api/v1/propuestas/{propuestaId}/decisiones` | HU-02 |
| POST | `/api/v1/propuestas/{propuestaId}/decisiones` | HU-02, HU-12 |

Para probarlo, pega `api/openapi.yaml` en https://editor.swagger.io. En Postman se importan los dos JSON, se elige el entorno "SIC-UTEQ local" y se pone el JWT en la variable `token`.

## Sobre el historial de commits

Empecé el taller el 2 de diciembre en un repositorio aparte, https://github.com/Troyano2004/GA-TL-04, porque me confundí sobre dónde había que subirlo. Ahí quedaron los primeros commits, separados por día (la estructura de carpetas el 2 de diciembre y las dos primeras versiones del contrato el 4). Cuando me di cuenta de que el enunciado pide el repositorio del PFC, rehice esos mismos pasos en esta carpeta. El contenido es el mismo; lo único que cambió es el enlace del contacto del contrato, que ahora apunta a este repositorio.
