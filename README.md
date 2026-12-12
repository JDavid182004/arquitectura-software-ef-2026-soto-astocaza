# Soporte EF - SOTO ASTOCAZA, JHONATAN DAVID

Aplicación Java 21 / Spring Boot 3.5.8 / Thymeleaf / JPA / PostgreSQL. MVC y API utilizan CatalogoService y SolicitudService.

## Inicio con Docker

1. Instalar Docker con Compose. Copiar `.env.example` como `.env` y definir `DB_PASSWORD`.
2. Ejecutar `docker compose up --build -d` en esta carpeta.
3. Abrir http://localhost:8080 y http://localhost:8080/api/dashboard.
4. `docker compose restart app` conserva los datos en el volumen `soporte_data`.

## Inicio con Java

Requisitos: JDK 21, PostgreSQL 16 o compatible y acceso inicial a Maven Central. El wrapper descarga Maven 3.9.11.

Crear base `soporte` y usuario propio. Definir `DB_URL` (formato JDBC), `DB_USER`, `DB_PASSWORD`. Para insertar 12 clientes, 6 técnicos y 60 solicitudes, establecer `DEMO_ENABLED=true` sobre una base vacía. Flyway ejecuta la migración automáticamente; Hibernate valida el esquema.

PowerShell:
```powershell
$env:DB_URL='jdbc:postgresql://localhost:5432/soporte'
$env:DB_USER='soporte'
$env:DB_PASSWORD=Read-Host 'Contraseña PostgreSQL'
$env:DEMO_ENABLED='true'
.\mvnw.cmd '-Dmaven.test.skip=true' package
java -jar target/soporte-ef-1.0.0.jar
```

## Pruebas

Las pruebas de integración usan PostgreSQL real y vacían SOLO la base exclusiva de pruebas. Crear `soporte_test`; jamás apuntar TEST_DB_URL a una base con datos que se deseen conservar.
```powershell
$env:TEST_DB_URL='jdbc:postgresql://localhost:5432/soporte_test'
$env:TEST_DB_USER='soporte'
$env:TEST_DB_PASSWORD=Read-Host 'Contraseña base de pruebas'
.\mvnw.cmd test
```
Los XML y TXT se generan en `target/surefire-reports`. Por defecto las pruebas buscan PostgreSQL local en el puerto 55432; sobrescribir TEST_DB_URL para otro entorno. Para ejecutar solo pruebas unitarias: `mvnw.cmd '-Dtest=CalculadoraCostosTest,EstadosTest' test`.

## Organización por ejercicio

- P1: `calculo`, pruebas `CalculadoraCostosTest`.
- P2: `flujo` (seis clases State y contexto), `notificacion` (Adapter y Observer), `EstadosTest`.
- P3: `entity`, `repository`, `service`, `controller/WebController`, `templates`, migraciones, `config/DatosDemo` e `IntegracionPostgresTest`.
- P4: `controller/ApiController`, `controller/ApiErrores`, `dto`, idempotencia en `SolicitudService`, Dockerfile y colección Postman en la carpeta 04_Pruebas de la entrega.

Los importes históricos se almacenan como instantánea del cálculo. Las ediciones recalculan usando el cliente actual. La retirada de solicitudes no terminales es una baja lógica: conserva claves e historial y las excluye de consultas e indicadores. Las terminales no pueden editarse ni retirarse.

## API

GET/POST `/api/clientes`; GET/POST `/api/tecnicos`; GET/POST `/api/solicitudes`; GET `/api/solicitudes/{id}`; PATCH `/api/solicitudes/{id}/estado`; GET `/api/solicitudes/{id}/historial`; GET `/api/dashboard`.

POST solicitudes requiere `Idempotency-Key`. Entrada: `{"clienteId":1,"tipo":"SOFTWARE","equipos":3,"prioridad":"CRITICA"}`. Los campos costo, estado inicial y versión no se aceptan. PATCH: `{"destino":"ASIGNADA","version":0,"tecnicoId":1,"detalle":"Asignación"}`. Solo al asignar se envía tecnicoId; en otras transiciones se omite o se envía null.

Filtros combinables: `estado`, `prioridad`, `tecnicoId`, `clienteId`, `desde`, `hasta`, `page` y `size` (1-100; predeterminado 10). Fechas `YYYY-MM-DD`, inclusivas en America/Lima. Orden descendente de fecha e ID. MVC siempre usa 10 registros por página. Errores: `codigo`, `mensaje`, `fecha`; estados HTTP 400, 404 y 409 según corresponda.

La idempotencia persiste una huella SHA-256 normalizada y una clave única; el bloqueo transaccional PostgreSQL serializa peticiones con la misma clave entre instancias. `@Version` protege solicitudes de escrituras obsoletas. Estado e historial se guardan en una transacción; los dos observadores se ejecutan después de COMMIT. El historial durable se conserva incluso si un observador falla. No se implementa reintento durable de notificaciones externas: el notificador es simulado, como pide el enunciado.

## Hosting

El Dockerfile sirve MVC y API en el mismo proceso. `PORT` respeta el puerto del proveedor. Definir DB_URL con URL JDBC de PostgreSQL persistente y `?sslmode=require` cuando lo exija el proveedor. Nunca usar el sistema de archivos efímero del contenedor como base de datos.

El [repositorio público](https://github.com/JDavid182004/arquitectura-software-ef-2026-soto-astocaza) está disponible y [GitHub Actions](https://github.com/JDavid182004/arquitectura-software-ef-2026-soto-astocaza/actions/runs/49027281201) pasó las 53 pruebas. La publicación HTTPS de la aplicación y las pruebas en producción están pendientes del acceso al hosting. Consultar `documentacion/hosting/README.md`. Esta aplicación académica utiliza datos ficticios y no incorpora autenticación; antes de usar datos reales se requieren control de acceso y protección de formularios.


El JAR compilado, los informes PDF y las evidencias se distribuyen en el ZIP del examen. Este repositorio contiene los fuentes y pruebas reproducibles.
