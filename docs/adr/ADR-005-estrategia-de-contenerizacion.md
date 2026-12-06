# ADR-005: Estrategia de contenerización

- Estado: aceptada
- Fecha: 2026-12-04
- Responsable: Bueno Troya Erwin Daniel (Arquitecto)
- Relacionado con: ADR-001, ADR-003, `docker-compose.yml`, `.env.example`, Dockerfile de cada servicio

## Contexto

En E1 cada servicio se arrancaba a mano con `mvnw spring-boot:run` en su propia ventana y los datos estaban en memoria. Para la E2 tienen que levantarse juntos el gateway, los servicios, una base por servicio, RabbitMQ y Redis, en las computadoras de los cuatro integrantes y en la del docente, con un solo comando.

Hay tres restricciones:

1. El repositorio es público. Una contraseña o una clave escrita en un archivo queda expuesta para siempre en el historial (riesgo R-05).
2. Las computadoras del equipo son distintas (Windows con Docker Desktop en todas). No queremos pedir JDK ni Maven instalados para levantar el sistema.
3. La imagen de cada servicio tiene que ser pequeña y con pocas piezas, porque cada paquete del sistema operativo es una posible vulnerabilidad. Mills et al. siguieron 380 imágenes de Docker Hub entre julio de 2022 y enero de 2023 y el total de vulnerabilidades subió 26,1 %, aunque muchas imágenes se actualizaban seguido [mills2023longitudinal].

## Opciones consideradas

### Construcción de la imagen

- A. Compilar el `.jar` en la computadora y copiarlo a la imagen. La imagen es pequeña, pero cada uno necesita JDK y Maven, y el resultado depende de la versión instalada.
- B. Una etapa con el JDK completo y Maven que compila y también ejecuta. No hace falta nada instalado, pero la imagen final lleva el compilador, Maven y el código fuente.
- C. Construcción en dos etapas (multi-stage): la primera compila con `maven:3.9-eclipse-temurin-17`, la segunda solo tiene el JRE (`eclipse-temurin:17-jre-alpine`) y el `.jar`.

### Orquestación local

- A. Docker Compose.
- B. Kubernetes local (minikube o kind). Es lo que se usaría en producción, pero suma una curva de aprendizaje que no cabe en la Semana 7.

## Decisión

1. Dockerfile en dos etapas (opción C) para ms-usuarios, ms-propuestas y el gateway, y el mismo patrón para los servicios de la Semana 7. La etapa de compilación usa una caché de `~/.m2` de BuildKit para no descargar las dependencias en cada construcción. La imagen final corre con un usuario sin privilegios (`sic`) y limita la memoria de la JVM al 75 % de la del contenedor.
2. Docker Compose (opción A) con un archivo en la raíz.
3. Redes. Cinco redes: `red-gateway` (gateway y Redis), `red-servicios` (gateway y microservicios), `red-mensajeria` (servicios que usan RabbitMQ) y una red por base (`red-usuarios`, `red-propuestas`). Así ms-propuestas no puede ni siquiera abrir una conexión a la base de ms-usuarios.
4. Puertos. Solo el gateway publica un puerto (8080). La consola de RabbitMQ se publica en `127.0.0.1:15672`, solo para revisar las colas en la demostración. Ningún servicio ni base es accesible desde fuera de Docker, como pide la mitigación de R05 de E1.
5. Volúmenes. Un volumen con nombre por base y otro para RabbitMQ. Los datos sobreviven a `docker compose down` y se borran solo con `down -v`.
6. Secretos. Todo lo sensible entra por variables de entorno leídas de un `.env` que está en `.gitignore`. Al repositorio sube `.env.example` con los nombres y sin valores. `docker-compose.yml` usa `${VARIABLE:?mensaje}` para las contraseñas obligatorias: si falta el `.env`, Compose se detiene con un mensaje claro en lugar de arrancar con una contraseña vacía. Las contraseñas de los usuarios de prueba tampoco están en el código: ms-usuarios les pone el hash de `DEMO_CONTRASENA` al arrancar.
7. Salud y orden de arranque. Cada contenedor tiene `healthcheck`: `pg_isready` en las bases, `rabbitmq-diagnostics ping`, `redis-cli ping` y `/actuator/health/liveness` en los servicios. `depends_on` con `condition: service_healthy` fija el orden: bases y broker, luego ms-usuarios, luego ms-propuestas, y al final el gateway. Todos tienen `restart: unless-stopped`, que es la base de RNF-06.

## Consecuencias

Positivas:

- Con Docker Desktop y el `.env` basta `docker compose up --build`. El README lo explica paso a paso.
- La imagen final no tiene compilador ni código fuente, y corre sin root.
- Un `git clone` del repositorio no entrega ninguna credencial.

Negativas y cómo las manejamos:

- La primera construcción tarda varios minutos porque descarga las dependencias de Maven dentro del contenedor. Las siguientes usan la caché.
- Las imágenes base envejecen y acumulan vulnerabilidades [mills2023longitudinal]. En la Semana 7 se fija la versión exacta de cada imagen y se revisan con `docker scout cves` antes de cada entrega.
- Compose corre todo en una sola máquina, así que no prueba fallos de red reales entre nodos. Para eso queda E4.

## Referencias

Las claves corresponden a `docs/referencias.bib`.

- [mills2023longitudinal] Mills, White y Legg, Computers & Security, 2023.
