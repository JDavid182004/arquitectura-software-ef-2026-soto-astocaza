# Repositorio publicado y despliegue pendiente

Estado real: código publicado en un repositorio público y comprobado con 53 pruebas aprobadas en GitHub Actions con PostgreSQL 16. La aplicación sigue ejecutándose localmente; aún no se ha desplegado en un hosting público. Render muestra la pantalla de inicio de sesión y su integración no está habilitada en este chat.

Repositorio: https://github.com/JDavid182004/arquitectura-software-ef-2026-soto-astocaza

Ejecución CI aprobada: https://github.com/JDavid182004/arquitectura-software-ef-2026-soto-astocaza/actions/runs/49027281201

Commit del código verificado: `2fbe8805705c50d878c5940c2deb26bc39e2ec07`.

## Publicación con el hosting Java/Docker disponible

1. COMPLETADO: el contenido fuente de `01_Proyecto` está en la raíz de [https://github.com/JDavid182004/arquitectura-software-ef-2026-soto-astocaza](https://github.com/JDavid182004/arquitectura-software-ef-2026-soto-astocaza), junto con los diagramas editables y Postman. No se publicaron credenciales, bases locales, target ni el JAR distribuido en el ZIP.
2. Crear o seleccionar una base PostgreSQL persistente en el proveedor. Obtener host, puerto, base, usuario y contraseña desde el panel privado.
3. Crear un servicio web Docker conectado al repositorio. El Dockerfile compila Java 21 y ejecuta Spring Boot. Si el proveedor admite Java nativo: build `sh mvnw -Dmaven.test.skip=true package`, start `java -jar target/soporte-ef-1.0.0.jar`.
4. Definir DB_URL=`jdbc:postgresql://HOST:PUERTO/BASE?sslmode=require`, DB_USER, DB_PASSWORD y DEMO_ENABLED=true si se desea cargar el conjunto demo en la base vacía. No guardar secretos en GitHub.
5. Habilitar HTTPS y comprobar `/`, `/solicitudes` y `/api/dashboard`. El servicio utiliza el PORT asignado por el hosting. `render.yaml` es una plantilla opcional, no un despliegue ejecutado; revisar plan/costo en la cuenta.
6. Importar la colección y el entorno Postman de `04_Pruebas`. Definir baseUrl con la URL HTTPS pública sin `/api` y ejecutar en orden. Exportar resultados y capturas. Newman: `npx newman run 04_Pruebas/Soporte_EF.postman_collection.json --env-var baseUrl=https://SU-DOMINIO --reporters cli,json --reporter-json-export 04_Pruebas/newman-produccion.json` (desde la raíz de la entrega).
7. Abrir en la web el registro creado por API. Reiniciar SOLO el servicio Spring Boot; comprobar que el ID, estado, versión e historial siguen presentes. Repetir la clave con idéntico cuerpo: debe seguir devolviendo el mismo ID. Guardar evidencia con URL pública visible.

## Completar antes de entregar

- URL HTTPS web: PENDIENTE.
- URL API: PENDIENTE (`URL_WEB/api`).
- Repositorio accesible al docente: https://github.com/JDavid182004/arquitectura-software-ef-2026-soto-astocaza (público, verificado).
- Fecha/proveedor del despliegue: PENDIENTE.
- Resultados Postman en producción y reinicio: PENDIENTES.

Los reportes `newman-local.json` y `persistencia-reinicio-local.json` acreditan el entorno local únicamente. No satisfacen por sí solos los puntos de hosting del examen.

