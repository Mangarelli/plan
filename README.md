# PLAN

Plataforma web para descubrir y difundir eventos y actividades en Uruguay. Proyecto final de la carrera Analista en Tecnologías de la Información, Universidad ORT Uruguay.

## Estructura

| Carpeta | Contenido |
|---|---|
| `api/` | Servidor en Java con Spring Boot (API REST y tareas programadas) |
| `web/` | Aplicación web en React |
| `docs/` | Documento del proyecto |

## Forma de trabajo

- La rama `main` contiene siempre una versión que funciona.
- Cada elemento del backlog se desarrolla en una rama propia, nombrada según el tipo de cambio y el caso de uso (por ejemplo `funcionalidad/cu-19-publicar-evento` o `correccion/fechas-evento`), y se integra mediante una solicitud de integración.
- Las tareas se siguen en el tablero del proyecto y cada sprint es un hito (milestone).
- Al cierre de cada sprint, `main` se etiqueta con un número de versión (v0.1, v0.2, …).
- Las contraseñas y claves no se guardan en el repositorio: se cargan como variables de entorno.
