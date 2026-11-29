# PLAN

Plataforma web para descubrir y difundir eventos y actividades en Uruguay. Proyecto final de la carrera Analista en Tecnologías de la Información, Universidad ORT Uruguay.

## Estructura

| Carpeta | Contenido |
|---|---|
| `api/` | Servidor en Java con Spring Boot (API REST y tareas programadas) |
| `web/` | Aplicación web en React |
| `docs/` | Documento del proyecto |
| `capacitacion/` | Pruebas de concepto de la capacitación, independientes del producto |

## Ejecución local

Requisitos: Java 21, Maven, Node 22 y MySQL 8.

Servidor (queda en http://localhost:8080; la documentación de la API, en http://localhost:8080/api/docs/ui):

```bash
cd api
mvn spring-boot:run
```

La conexión a la base se configura con las variables de entorno `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` (por defecto, `jdbc:mysql://localhost:3306/plan` con el usuario `plan`). La clave con la que se firman los tokens de sesión se carga desde `JWT_CLAVE`, con al menos 32 caracteres; en el entorno local puede omitirse, y entonces se genera una al azar en cada arranque y las sesiones abiertas se pierden al reiniciar. Las imágenes que suben los usuarios se guardan en la carpeta `api/archivos` (se puede cambiar con `ARCHIVOS_CARPETA`); en AWS se guardarán en S3. Al iniciar, el servidor aplica en orden los scripts de `api/src/main/resources/db/migration` que la base todavía no tenga, de modo que basta con crear la base vacía.

Aplicación web (queda en http://localhost:5173 y deriva las solicitudes a `/api` al servidor):

```bash
cd web
npm install
npm run dev
```

Pruebas del servidor con informe de cobertura (en `api/target/site/jacoco/index.html`):

```bash
cd api
mvn verify
```

## Forma de trabajo

- La rama `main` contiene siempre una versión que funciona.
- Cada elemento del backlog se desarrolla en una rama propia, nombrada según el tipo de cambio y el caso de uso (por ejemplo `funcionalidad/cu-19-publicar-evento` o `correccion/fechas-evento`), y se integra mediante una solicitud de integración.
- Las tareas se siguen en el tablero del proyecto y cada sprint es un hito (milestone).
- Al cierre de cada sprint, `main` se etiqueta con un número de versión (v0.1, v0.2, …).
- Las contraseñas y claves no se guardan en el repositorio: se cargan como variables de entorno.
