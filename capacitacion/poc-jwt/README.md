# Prueba de concepto: JWT, roles y pruebas

Capacitación del Sprint 0 (issue #3). Es un proyecto aparte, sin base de datos, para entender el mecanismo antes de implementarlo en el servidor en el Sprint 1 (#6, #7 y #8).

## Cómo funciona un JWT

1. El usuario inicia sesión con correo y contraseña. El servidor compara la contraseña con la guardada, cifrada con BCrypt.
2. Si coincide, el servidor devuelve un token: un texto con tres partes separadas por puntos (encabezado, datos y firma). Los datos dicen quién es el usuario, su rol y hasta cuándo vale el token. La firma se calcula con una clave que solo conoce el servidor.
3. La aplicación web guarda el token y lo envía en cada solicitud, en el encabezado `Authorization: Bearer <token>`.
4. En cada solicitud, Spring Security recalcula la firma. Si alguien modificó el token (por ejemplo, para cambiarse el rol) o si venció, la solicitud se rechaza con 401. Si el token es válido pero el rol no alcanza, se rechaza con 403.

El servidor no guarda sesiones: todo lo necesario viaja en el token. Los datos del token no están cifrados, solo firmados, así que nunca deben incluir información sensible. Se pueden inspeccionar pegando un token en https://jwt.io.

## Qué hace cada clase

| Clase | Qué muestra |
|---|---|
| `SeguridadConfig` | Qué rutas son públicas, cuáles exigen token y cuáles el rol de administrador; BCrypt; la clave de firma |
| `TokenService` | Cómo se arma y se firma el token |
| `CuentaService` | Las reglas de registro e inicio de sesión |
| `CuentaController` | `POST /api/registro` y `POST /api/login` (públicos) |
| `PruebaController` | `GET /api/perfil` (con token) y `GET /api/admin/resumen` (solo administrador) |

## Pruebas

```bash
mvn verify
```

- `CuentaServiceTest`: pruebas unitarias con JUnit y Mockito. Las dependencias se simulan, de modo que se prueba solo la lógica de la clase.
- `FlujoJwtTest`: pruebas de integración con MockMvc, que recorren el flujo completo por HTTP con la seguridad activa.
- El informe de cobertura de JaCoCo queda en `target/site/jacoco/index.html`.

## Probarla a mano

Arrancarla (queda en http://localhost:8081). Para probar también el rol de administrador, definir antes en la misma terminal una contraseña a elección en `POC_ADMIN_CLAVE`, que crea el usuario `admin@plan.uy`:

```powershell
$env:POC_ADMIN_CLAVE = "<contraseña de prueba>"
mvn spring-boot:run
```

En otra terminal de PowerShell:

```powershell
$datos = '{"correo": "ana@ejemplo.com", "clave": "clave1234"}'
Invoke-RestMethod http://localhost:8081/api/registro -Method Post -ContentType application/json -Body $datos
$token = (Invoke-RestMethod http://localhost:8081/api/login -Method Post -ContentType application/json -Body $datos).token
$token
Invoke-RestMethod http://localhost:8081/api/perfil -Headers @{ Authorization = "Bearer $token" }
Invoke-RestMethod http://localhost:8081/api/admin/resumen -Headers @{ Authorization = "Bearer $token" }
```

La última solicitud falla con 403 porque Ana no es administradora. Repitiendo el inicio de sesión con `admin@plan.uy` sí responde.

## Qué cambia en el proyecto

- Los usuarios se leen de la tabla `usuario` de MySQL en lugar de la memoria.
- La clave de firma se carga desde la variable de entorno `JWT_CLAVE`, con al menos 32 caracteres.
- La sesión vence tras siete días sin actividad, por lo que el token se renueva mientras el usuario la use.
- Las cuentas suspendidas no pueden iniciar sesión (RF-90).
