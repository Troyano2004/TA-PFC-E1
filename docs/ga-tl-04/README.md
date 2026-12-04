# GA-TL-04: contrato OpenAPI de ms-propuestas

Taller individual de Aplicaciones Distribuidas (UTEQ, 7.º B) de **Rivas Piloso Dayver Yahir**, sobre el PFC SIC-UTEQ.
Docente: Ing. Gleiston Cicerón Guerrero Ulloa. Cierre: sábado 5 de diciembre de 2026, 23:59.

## Por qué está en esta carpeta

El enunciado pide `docs/api/` para el contrato y la colección, y `docs/` para el informe. En este repositorio esas rutas son del contrato del equipo para E2 (issue "[E2] Contratos OpenAPI de los servicios", a cargo de Bueno). Para no sobrescribir el trabajo de un compañero, todo el taller está en `docs/ga-tl-04/`, con la misma organización: `api/` para el contrato y la colección, y el `.tex` con su PDF al lado.

## Qué hay

| Ruta | Contenido |
|---|---|
| `api/openapi.yaml` | Contrato OpenAPI 3.0.3 de ms-propuestas: 7 operaciones, JWT Bearer, errores RFC 9457 |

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

La colección de Postman y la captura de la validación se suben el 4 de diciembre; el documento y el PDF del SGA, el 5.
