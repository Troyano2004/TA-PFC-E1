# GA-TL-04: contrato OpenAPI de ms-propuestas

Taller individual de Aplicaciones Distribuidas (UTEQ, 7.º B) de **Rivas Piloso Dayver Yahir**, sobre el PFC SIC-UTEQ.
Docente: Ing. Gleiston Cicerón Guerrero Ulloa. Cierre: sábado 5 de diciembre de 2026, 23:59.

## Por qué está en esta carpeta

El enunciado pide `docs/api/` para el contrato y la colección, y `docs/` para el informe. El taller es individual y varios integrantes documentaron el mismo servicio en este repositorio, así que cada uno usó una carpeta propia (`docs/ga-tl-04-bueno/`, `docs/ga-tl-04-mendoza/`) para que ningún `openapi.yaml` sobrescriba a otro. El contrato del equipo para E2 está aparte, en `api/openapi.yaml`. Este taller está en `docs/ga-tl-04/` con la misma organización: `api/` para el contrato y la colección, y el `.tex` con su PDF al lado.

## Qué hay

| Ruta | Contenido |
|---|---|
| `api/openapi.yaml` | Contrato OpenAPI 3.0.3 de ms-propuestas: 7 operaciones, JWT Bearer, errores RFC 9457 |
| `api/GA-TL-04-ms-propuestas.postman_collection.json` | Colección de Postman (v2.1) con las 7 solicitudes y los 53 ejemplos de respuesta del contrato |
| `api/GA-TL-04-local.postman_environment.json` | Entorno de Postman con `baseUrl` y `token` (vacío) |
| `evidencias/validacion-swagger-editor.png` | Validación en Swagger Editor con la fecha y la hora del sistema |
| `ga-tl-04.tex` y `ga-tl-04.pdf` | Documento de 2 páginas: decisiones de diseño, endpoints y requisitos, aportes |
| `sga-ga-tl-04.tex` y `sga-ga-tl-04.pdf` | PDF de una página que se sube al SGA (usa `img/logo_uteq_completo.jpg`) |

## Endpoints

Todos bajo `/api/v1` y con `Authorization: Bearer <token>`.

| Método | Ruta | Historia |
|---|---|---|
| GET | `/propuestas` | HU-02, HU-12 |
| POST | `/propuestas` | HU-12 |
| GET | `/propuestas/{idPropuesta}` | HU-01, HU-02 |
| PATCH | `/propuestas/{idPropuesta}` | HU-12 |
| POST | `/propuestas/{idPropuesta}/archivos` | HU-01 |
| GET | `/propuestas/{idPropuesta}/decisiones` | HU-02 |
| POST | `/propuestas/{idPropuesta}/decisiones` | HU-02, HU-12 |

## Cómo revisarlo

- Swagger Editor: abrir <https://editor.swagger.io>, menú *File → Import file* y elegir `api/openapi.yaml`.
- Postman: *Import* y elegir los dos JSON de `api/`. Seleccionar el entorno **GA-TL-04 local** y poner un JWT en `token`.
- Documento: `pdflatex ga-tl-04.tex` dos veces dentro de esta carpeta (no usa biber).
