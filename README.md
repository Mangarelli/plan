# PLAN

Plataforma web para descubrir y difundir eventos y actividades en Uruguay. Proyecto final de la carrera Analista en Tecnologías de la Información, Universidad ORT Uruguay.

## Diseño previsto

El proyecto está en desarrollo. Los siguientes mockups muestran el diseño previsto, que incluye funciones todavía no implementadas; los eventos, los organizadores y las cantidades son de ejemplo.

Inicio y ficha del evento:

<img src="docs/img/mockup-inicio-ficha.png" alt="Mockup de la pantalla de inicio, con los eventos del departamento, y de la ficha de un evento" width="600">

Panel del organizador:

<img src="docs/img/mockup-panel-organizador.png" alt="Mockup del panel del organizador, con sus métricas y la lista de sus eventos" width="800">

### Estados de un evento

```mermaid
stateDiagram-v2
    [*] --> Activo : el organizador lo publica
    Activo --> Inactivo : el organizador lo inactiva
    Inactivo --> Activo : el organizador lo reactiva
    Activo --> Oculto : el administrador lo oculta o suspende la cuenta
    Oculto --> Activo : se reactiva la cuenta del organizador
    Activo --> Finalizado : pasa su fecha de fin
    Inactivo --> Finalizado : pasa su fecha de fin
    Oculto --> Finalizado : pasa su fecha de fin
    Activo --> [*] : se elimina
    Inactivo --> [*] : se elimina
    Oculto --> [*] : el administrador lo elimina
    Finalizado --> [*] : se elimina
```

### Modelo de datos

<details>
<summary>Ver el modelo entidad-relación</summary>

```mermaid
erDiagram
    DEPARTAMENTO ||--o{ USUARIO : "es referencia de"
    USUARIO ||--o| PERFIL_ORGANIZADOR : tiene
    PERFIL_ORGANIZADOR ||--o{ EVENTO : publica
    CATEGORIA ||--o{ EVENTO : clasifica
    DEPARTAMENTO ||--o{ EVENTO : ubica
    EVENTO ||--o{ IMAGEN : tiene
    EVENTO ||--o{ ENLACE_EXTERNO : tiene
    USUARIO ||--o{ ME_GUSTA : marca
    EVENTO ||--o{ ME_GUSTA : recibe
    USUARIO ||--o{ EVENTO_AGENDADO : agenda
    EVENTO ||--o{ EVENTO_AGENDADO : figura
    USUARIO ||--o{ SEGUIMIENTO : sigue
    PERFIL_ORGANIZADOR ||--o{ SEGUIMIENTO : "es seguido"
    USUARIO ||--o{ REPORTE : realiza
    EVENTO ||--o{ REPORTE : recibe
    EVENTO |o--o{ DESTACADO : tiene
    TARIFA_DESTACADO ||--o{ DESTACADO : define
    DESTACADO ||--o{ PAGO : registra
    USUARIO ||--o{ NOTIFICACION : recibe
    USUARIO {
        int id PK
        string nombre
        string correo UK
        string contrasena_hash
        int departamento_id FK
        string rol
        string estado
    }
    PERFIL_ORGANIZADOR {
        int id PK
        int usuario_id FK
        string nombre_publico
        string whatsapp
    }
    DEPARTAMENTO {
        int id PK
        string nombre
    }
    CATEGORIA {
        int id PK
        string nombre
    }
    EVENTO {
        int id PK
        int organizador_id FK
        int categoria_id FK
        int departamento_id FK
        string titulo
        datetime fecha_inicio
        datetime fecha_fin
        decimal precio
        decimal latitud
        decimal longitud
        string estado
        int visitas
        int contactos_whatsapp
    }
    IMAGEN {
        int id PK
        int evento_id FK
        string url
        boolean es_portada
    }
    ENLACE_EXTERNO {
        int id PK
        int evento_id FK
        string url
    }
    ME_GUSTA {
        int usuario_id PK
        int evento_id PK
        datetime fecha
    }
    EVENTO_AGENDADO {
        int usuario_id PK
        int evento_id PK
        boolean recordatorio_enviado
    }
    SEGUIMIENTO {
        int usuario_id PK
        int organizador_id PK
        datetime fecha
    }
    REPORTE {
        int id PK
        int usuario_id FK
        int evento_id FK
        string motivo
        string estado
        datetime fecha
        datetime fecha_resolucion
    }
    TARIFA_DESTACADO {
        int id PK
        int duracion_dias
        decimal precio
    }
    DESTACADO {
        int id PK
        int evento_id FK
        int tarifa_id FK
        datetime fecha_inicio
        datetime fecha_fin
        string estado
    }
    PAGO {
        int id PK
        int destacado_id FK
        string id_mercado_pago
        decimal importe
        string estado
    }
    NOTIFICACION {
        int id PK
        int usuario_id FK
        string tipo
        string mensaje
        boolean leida
    }
```

</details>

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
