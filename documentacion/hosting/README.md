# Despliegue: pendiente de acceso del estudiante

Estado real: aplicación compilada y verificada localmente con PostgreSQL. No hay despliegue público realizado. El estudiante informó que tiene GitHub y hosting, pero actualmente no recuerda el proveedor ni dispone del enlace/acceso. No se inventan URLs ni capturas de producción.

## Publicación con el hosting Java/Docker disponible

1. Crear un repositorio GitHub y subir el contenido de `01_Proyecto` (sin `.env`, contraseñas, target ni bases locales). Registrar el enlace aquí. El archivo `.gitignore` ya excluye esos elementos.
2. Crear o seleccionar una base PostgreSQL persistente en el proveedor. Obtener host, puerto, base, usuario y contraseña desde el panel privado.
3. Crear un servicio web Docker conectado al repositorio. El Dockerfile compila Java 21 y ejecuta Spring Boot. Si el proveedor admite Java nativo: build `sh mvnw -Dmaven.test.skip=true package`, start `java -jar target/soporte-ef-1.0.0.jar`.
4. Definir DB_URL=`jdbc:postgresql://HOST:PUERTO/BASE?sslmode=require`, DB_USER, DB_PASSWORD y DEMO_ENABLED=true si se desea cargar el conjunto demo en la base vacía. No guardar secretos en GitHub.
5. Habilitar HTTPS y comprobar `/`, `/solicitudes` y `/api/dashboard`. El servicio utiliza el PORT asignado por el hosting. `render.yaml` es una plantilla opcional, no un despliegue ejecutado; revisar plan/costo en la cuenta.
6. Importar la colección y el entorno Postman de `04_Pruebas`. Definir baseUrl con la URL HTTPS pública sin `/api` y ejecutar en orden. Exportar resultados y capturas. Newman: `npx newman run 04_Pruebas/Soporte_EF.postman_collection.json --env-var baseUrl=https://SU-DOMINIO --reporters cli,json --reporter-json-export 04_Pruebas/newman-produccion.json` (desde la raíz de la entrega).
7. Abrir en la web el registro creado por API. Reiniciar SOLO el servicio Spring Boot; comprobar que el ID, estado, versión e historial siguen presentes. Repetir la clave con idéntico cuerpo: debe seguir devolviendo el mismo ID. Guardar evidencia con URL pública visible.

## Completar antes de entregar

- URL HTTPS web: PENDIENTE.
- URL API: PENDIENTE (`URL_WEB/api`).
- Repositorio accesible al docente: PENDIENTE.
- Fecha/proveedor del despliegue: PENDIENTE.
- Resultados Postman en producción y reinicio: PENDIENTES.

Los reportes `newman-local.json` y `persistencia-reinicio-local.json` acreditan el entorno local únicamente. No satisfacen por sí solos los puntos de hosting del examen.
