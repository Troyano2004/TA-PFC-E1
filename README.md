# SIC-UTEQ: Sistema distribuido de gestión de la Unidad de Integración Curricular

Proyecto Fin de Curso de Aplicaciones Distribuidas (UTEQ, 7.º B). Entrega 2 (versión 2.0): arquitectura de microservicios, contrato del API y estrategia de contenerización. El repositorio es acumulativo y conserva la entrega 1.

## Integrantes y roles

| Integrante | Rol |
|---|---|
| Bueno Troya Erwin Daniel | Arquitecto |
| Mendoza Villarroel Elian Jossue | Líder de Desarrollo |
| Zambrano Triviño Leonel Leonidas | Responsable de Calidad |
| Rivas Piloso Dayver Yahir | Responsable de Documentación |

## Levantamiento de información

Entrevista con la Ing. Jessica Ponce, Coordinadora de la Carrera de Ingeniería de Software de la UTEQ, el jueves 19 de noviembre de 2026, grabada en video. Además se hizo una consulta complementaria a docentes de la carrera familiarizados con el proceso de titulación. Las fotografías están en `evidencias/levantamiento/` y la relación entre requisitos y fuentes en `docs/entrevista-hallazgos.md`.

Enlace al video de la entrevista: https://drive.google.com/drive/folders/1HLHANzWTiUYHDHOlk-jD68KpwNUQuwF_?usp=sharing

Al inicio de la grabación, la Ing. Jessica Ponce da su consentimiento expreso para ser grabada.

## Video de presentación de la entrega 2

Enlace: **PENDIENTE: pegar aquí el enlace al video de 5 a 7 minutos**

## Estructura

```
/src/ms-usuarios/     servicio de usuarios, inicio de sesión y JWT, con su Dockerfile
/src/ms-propuestas/   servicio de propuestas, con su Dockerfile
/gateway/             API Gateway (Spring Cloud Gateway), con su Dockerfile
/api/openapi.yaml     contrato OpenAPI 3 de los cinco servicios
/docs/                main.tex, secciones, referencias.bib, figuras y PDF compilado
/docs/adr/            ADR-001 a ADR-005
/docs/diagramas/      diagramas C4 editables (draw.io)
/evidencias/          fotografías, capturas y levantamiento
docker-compose.yml    sistema completo de la prueba de concepto
.env.example          variables de entorno, sin valores
BITACORA.md
README.md
```

## Levantar el sistema (prueba de concepto de E2)

Se levantan siete contenedores: API Gateway, ms-usuarios y ms-propuestas con su base PostgreSQL cada uno, RabbitMQ y Redis. Solo el gateway publica un puerto, el 8080.

### Requisitos

- Docker Desktop con Docker Compose v2 (`docker compose version`). No hace falta JDK ni Maven: cada imagen compila su servicio en una primera etapa.
- Los puertos 8080 y 15672 libres.

### Pasos

1. Clonar el repositorio y entrar a la carpeta:

   ```powershell
   git clone https://github.com/Troyano2004/TA-PFC-E1.git
   cd TA-PFC-E1
   ```

2. Crear el `.env` a partir de la plantilla y llenar los valores (contraseñas propias de su máquina):

   ```powershell
   copy .env.example .env
   notepad .env
   ```

   `USUARIOS_DB_CONTRASENA`, `PROPUESTAS_DB_CONTRASENA`, `RABBITMQ_CONTRASENA` y `DEMO_CONTRASENA` son obligatorias para la demostración. `JWT_CLAVE_PRIVADA` puede quedar vacía: ms-usuarios genera una clave temporal al arrancar. El `.env` está en `.gitignore` y nunca se sube.

3. Construir y levantar:

   ```powershell
   docker compose up --build
   ```

   La primera vez tarda varios minutos porque Maven descarga las dependencias dentro de los contenedores. El sistema está listo cuando, en otra ventana, `docker compose ps` muestra los siete contenedores con estado `healthy`.

### Probar

En PowerShell:

```powershell
# Sin token: 401 con el formato de error del contrato
curl.exe -i http://localhost:8080/api/v1/propuestas/1

# Iniciar sesión como estudiante (contraseña = DEMO_CONTRASENA del .env)
$clave = Read-Host "Contraseña de prueba"
$cuerpo = @{ correo = "acedeno@uteq.example"; contrasena = $clave } | ConvertTo-Json
$sesion = Invoke-RestMethod -Method Post http://localhost:8080/api/v1/auth/login -ContentType "application/json" -Body $cuerpo
$cab = @{ Authorization = "Bearer " + $sesion.tokenAcceso }

# Con token: la propuesta sale de ms-propuestas y el estudiante y el tutor, de ms-usuarios
Invoke-RestMethod http://localhost:8080/api/v1/propuestas/1 -Headers $cab | ConvertTo-Json -Depth 5

# Como coordinador: decidir una propuesta (publica propuesta.decidida en RabbitMQ)
$cuerpo = @{ correo = "jpena@uteq.example"; contrasena = $clave } | ConvertTo-Json
$coord = Invoke-RestMethod -Method Post http://localhost:8080/api/v1/auth/login -ContentType "application/json" -Body $cuerpo
$cabC = @{ Authorization = "Bearer " + $coord.tokenAcceso }
$decision = @{ decision = "APROBADA" } | ConvertTo-Json
Invoke-RestMethod -Method Put http://localhost:8080/api/v1/propuestas/3/decision -Headers $cabC -ContentType "application/json" -Body $decision
```

El evento queda en la cola `notificaciones.eventos`: abrir http://localhost:15672 (usuario `sic`, contraseña `RABBITMQ_CONTRASENA`) y revisar la pestaña Queues. ms-notificaciones todavía no existe, así que el mensaje espera en la cola.

Usuarios de prueba (todos con la contraseña de `DEMO_CONTRASENA`):

| Correo | Rol |
|---|---|
| acedeno@uteq.example, lvera@uteq.example, mtorres@uteq.example | ESTUDIANTE |
| cruiz@uteq.example, pmora@uteq.example | DOCENTE |
| jpena@uteq.example | COORDINADOR |

### Comprobar la resiliencia

```powershell
docker compose stop ms-usuarios      # la propuesta ya consultada sale con "datosUsuarioDesde": "cache"
docker compose stop ms-propuestas    # el gateway responde 503 SERVICIO_NO_DISPONIBLE
docker compose stop rabbitmq         # las decisiones se siguen guardando; los eventos esperan en la tabla de salida
docker compose start ms-usuarios ms-propuestas rabbitmq
```

### Validar el contrato

```powershell
npx @redocly/cli lint api/openapi.yaml
```

También se puede pegar `api/openapi.yaml` en https://editor.swagger.io.

### Pruebas unitarias

En la carpeta de cada servicio (requieren JDK 17):

```powershell
.\mvnw.cmd test
```

### Apagar

```powershell
docker compose down        # conserva los datos en los volúmenes
docker compose down -v     # borra también los datos; las migraciones los recrean al volver a levantar
```

## Rutas del API Gateway

| Ruta | Servicio | JWT |
|---|---|---|
| `POST /api/v1/auth/login`, `POST /api/v1/auth/renovar` | ms-usuarios | No |
| `/api/v1/usuarios/**` | ms-usuarios | Sí |
| `/api/v1/propuestas/**` | ms-propuestas | Sí |
| `/api/v1/documentos/**`, `/api/v1/tutorias/**` | ms-documentos (Semana 7) | Sí |
| `/api/v1/sustentaciones/**`, `/api/v1/actas/**` | ms-evaluacion (Semana 7) | Sí |
| `/api/v1/notificaciones/**`, `/ws/**` | ms-notificaciones (Semana 7) | Sí |

El detalle de cada operación está en `api/openapi.yaml`.

## Videos de la entrega 1

Enlace al video de presentación: https://drive.google.com/drive/folders/1ZEDSr69Gy8LO9-3fWkCDxHKzORE5Vhqv

Partes de cada integrante:

| Integrante | Rol | Video |
|---|---|---|
| Bueno Troya Erwin Daniel | Arquitecto | https://drive.google.com/file/d/1qszEgoOmt2goSX3YcI8aN4rRhFUnoobX/view?usp=sharing |
| Mendoza Villarroel Elian Jossue | Líder de Desarrollo | https://drive.google.com/file/d/1kFoXy6jGxW0iS80BClQJqEdqynRrq-Q9/view?usp=sharing |
| Zambrano Triviño Leonel Leonidas | Responsable de Calidad | https://drive.google.com/file/d/1zefec2fmq9gIBR-Za-sWRSBf6gF6teOz/view?usp=sharing |
| Rivas Piloso Dayver Yahir | Responsable de Documentación | https://drive.google.com/drive/folders/1dLucAbG7ajinStyrY1H4kpts5t7voXKd?usp=sharing |

## Compilación del documento

- Compilador: pdflatex con biber (TeX Live 2024 o MiKTeX actualizado; `biblatex-ieee` reciente, porque el documento usa la cadena `artno`)
- Archivo principal: `docs/main.tex`
- Orden de comandos, dentro de `docs/`:

```bash
cd docs
pdflatex main.tex
biber main
pdflatex main.tex
pdflatex main.tex
```

- Dependencias: babel (spanish), biblatex (style=ieee, backend=biber), csquotes, booktabs, array, longtable, tabularx, pdflscape, listings, xcolor, xurl, hyperref, graphicx, geometry, lmodern

El PDF de una página para el SGA se genera con `pdflatex sga.tex` dentro de `docs/`.
