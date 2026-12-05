# ADR-004: Comunicación sincrónica y asincrónica

- Estado: aceptada (complementa a ADR-002)
- Fecha: 2026-12-03
- Responsable: Bueno Troya Erwin Daniel (Arquitecto)
- Relacionado con: ADR-002, ADR-003, `src/ms-propuestas`, `gateway/src/main/resources/application.yml`

## Contexto

ADR-002 eligió REST para lo que alguien espera y RabbitMQ para los avisos. Dejó tres cosas para después: el patrón outbox (en E3), el cortocircuito (sin configuración) y la forma de los eventos. Al armar la prueba de concepto vimos que no se podía esperar a E3 con el outbox: sin él, si RabbitMQ está caído cuando la comisión aprueba una propuesta, la decisión se guarda y el aviso se pierde sin que nadie lo note. Eso contradice RNF-05 y el riesgo R-04.

También hacía falta decidir dónde se valida el JWT. Haindl et al. revisaron 54 estudios sobre seguridad entre servicios y concluyen que la autenticación entre servicios es de lo menos analizado [haindl2024interservice]. Si solo el gateway revisa el token, cualquiera que entre a la red interna llama a los servicios sin credenciales.

## Opciones consideradas

### Para publicar eventos

- A. Publicar en RabbitMQ justo después de guardar. Simple, pero si el broker falla después del commit, el evento se pierde.
- B. Tabla de salida (outbox): el evento se guarda en la misma transacción que el cambio de estado y otro proceso lo publica. Si el broker falla, el evento espera en la tabla.
- C. Captura de cambios de la base (Debezium). Funciona sin tocar el código, pero suma un contenedor más y un conector por base. Demasiado para cinco servicios y un periodo.

### Para validar el JWT

- A. Solo en el gateway; los servicios confían en cabeceras que pone el gateway.
- B. En el gateway y otra vez en cada servicio, con la misma clave pública.

## Decisión

1. Llamadas sincrónicas (REST). Se mantienen las de ADR-002 (I09 a I12). Cada una tiene tiempo límite de conexión y de lectura, un reintento solo si la conexión fue rechazada (fallo rápido) y un cortocircuito de Resilience4j. No se reintenta una lectura lenta: reintentarla duplicaría la espera. Los valores están en la sección de resiliencia del documento.
2. Eventos con tabla de salida (opción B). Se adelanta de E3 a E2. Cada servicio que publica tiene la tabla `evento_saliente`. Un proceso la lee cada 2 segundos y marca el evento como publicado solo cuando RabbitMQ confirma que lo recibió (publisher confirms). En la prueba de concepto ya funciona en ms-propuestas con `propuesta.decidida`.
3. Topología. Un exchange de tipo topic, `sic.eventos`, con la clave igual al tipo del evento. La cola `notificaciones.eventos` es durable y la declara también el publicador, así que existe aunque ms-notificaciones no haya arrancado. Un mensaje rechazado tres veces pasa a `notificaciones.eventos.fallidos`.
4. Forma de los eventos. Todos llevan `idEvento` (UUID), `tipo`, `version` y `ocurridoEn`, más los datos propios. El consumidor guarda los `idEvento` procesados y descarta los repetidos, porque RabbitMQ entrega al menos una vez.
5. JWT validado dos veces (opción B). El gateway rechaza sin token con 401. Cada servicio vuelve a comprobar la firma con la clave pública de ms-usuarios (`/api/v1/auth/jwks`) y saca el rol del token. Cuando un servicio llama a otro, reenvía el JWT del usuario. Así el servicio llamado aplica sus reglas con el rol real de quien hizo la petición.

## Consecuencias

Positivas:

- Con RabbitMQ detenido, la comisión puede seguir decidiendo propuestas. Los eventos esperan en la tabla y salen cuando el broker vuelve. Se demuestra en el video con `docker compose stop rabbitmq`.
- Con ms-notificaciones apagado, los eventos esperan en su cola durable.
- Llegar a la red de Docker no basta para leer datos: sin JWT, cada servicio responde 401.

Negativas y cómo las manejamos:

- Un aviso puede salir hasta 2 segundos después de la decisión. Es aceptable para avisos (tabla CAP: notificaciones son PA/EL).
- La tabla de salida crece. En la Semana 7 se agrega un borrado de eventos publicados con más de 30 días.
- Validar la firma en cada servicio cuesta algo de CPU. La clave pública se descarga una vez y se guarda, así que no hay una llamada a ms-usuarios por petición.
- Si ms-usuarios se reinicia sin `JWT_CLAVE_PRIVADA` en el `.env`, genera otra clave y los tokens emitidos dejan de valer. Por eso la clave va en el `.env` de cada máquina (ADR-005).

## Referencias

Las claves corresponden a `docs/referencias.bib`.

- [haindl2024interservice] Haindl, Kochberger y Sveggen, IEEE Access, 2024.
- [kaminski2025rabbitmq] Kamiński, Kłonica y Pańczyk, Journal of Computer Sciences Institute, 2025.
