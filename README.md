# SyncPass

## Integrantes

- Ignacio Flores
- Renato Fuentes

## Caso

SyncPass es una aplicacion Android para consultar eventos, crear eventos y tomar asistencia mediante la lectura de codigos QR, pensada para optimizar la toma de asistencia y tener un mejor feedback de eventos como cursos en unidades vecinales, etc.

Esta desarrollada en Kotlin con Jetpack Compose. Registro y login usan
`registro-service`, mientras que la consulta y creación de eventos usan
`actividades-service`.

## Funcionalidades Implementadas

- Registro e inicio de sesion de docentes, estudiantes y asistentes.
- Lista de eventos con fecha, lugar, inscritos y cupos.
- Lectura de códigos QR mediante el uso de la camara.
- Navegacion entre Eventos, Escaner y Pendientes

## Cosas a tomar en cuenta
Al Proyecto al le faltan pantallas para estar al 100% terminado.

## Como ejecutar el proyecto

1. Abre la carpeta del proyecto en un IDE como Android Studio.
2. Espera que termine la sincronizacion de Gradle.
3. Inicia un emulador o conecta un dispositivo con Android 8.0 o superior.
4. Selecciona la configuracion 'app' y pulsa **run**
5. Registra un usuario para iniciar sesion y prueba las funcionalidades disponibles!

## Registro y login durante el desarrollo

Inicia `registro-service` en el PC que atenderá las solicitudes. El servicio
debe arrancar correctamente y tener acceso a la base de datos PostgreSQL
configurada en `registro-service/src/main/resources/application.properties`.

La URL de la API se lee desde `registroBaseUrl` en `local.properties` al
compilar. Ese archivo es local a cada PC y no se sube a Git. Si no se define,
la app usa `http://10.0.2.2:8080/`, que sirve para el emulador de Android
Studio cuando el servicio corre en el mismo PC.

Para probar en un teléfono físico por Wi-Fi:

1. Conecta el teléfono y el PC que ejecuta el servicio a la misma red.
2. Averigua la IP local del PC (por ejemplo, `192.168.1.50`).
3. Agrega a `syncpass/local.properties` la línea
   `registroBaseUrl=http://192.168.1.50:8080/`, reemplazando la IP del ejemplo.
4. Vuelve a compilar e instalar la app en el teléfono. Permite el puerto 8080
   en el firewall del PC si está bloqueado.

Cada integrante puede usar su propia IP en su `local.properties`. Para que
ambos teléfonos funcionen desde redes distintas sin depender de un PC local,
el microservicio necesita una dirección pública y la app debe usar esa URL.

Si el teléfono está conectado por USB para depuración, otra opción es ejecutar
`adb reverse tcp:8080 tcp:8080` y configurar
`registroBaseUrl=http://127.0.0.1:8080/`. La redirección se debe repetir al
reconectar el dispositivo. Esto también permite probar una compilación antigua
que ya tenga `127.0.0.1` fijo.

Para comprobar el servicio desde el PC, ejecuta:

```sh
curl -i -X POST http://localhost:8080/api/autenticacion/registro \
  -H 'Content-Type: application/json' \
  -d '{"nombreUsuario":"prueba","contrasena":"prueba123","rol":"ESTUDIANTE"}'
```

Una respuesta HTTP indica que el servicio es accesible; `201` significa que
se creó el usuario. Si se repite la solicitud, el usuario ya existente puede
producir un error. También se puede abrir `http://IP_DEL_PC:8080/` desde el
navegador del teléfono para comprobar la conexión: incluso un `403` o `404`
indica que se alcanzó el servidor.

## Eventos desde actividades-service

Inicia `actividades-service` con acceso a la misma base de datos que usa
`registro-service`. El servicio escucha en el puerto 8081 y la app consulta
`GET /api/eventos` al iniciar sesión. Al crear un evento, envía
`POST /api/eventos` con el ID del docente autenticado.

La URL se configura en `syncpass/local.properties`:

```properties
actividadesBaseUrl=http://192.168.1.50:8081/
```

Reemplaza la IP por la del PC que ejecuta el servicio. Si no se configura,
la app usa `http://10.0.2.2:8081/` para el emulador. Para un teléfono
conectado por USB también puedes ejecutar `adb reverse tcp:8081 tcp:8081` y
usar `actividadesBaseUrl=http://127.0.0.1:8081/`. La URL debe terminar en `/`.

La lista de Eventos muestra únicamente los datos del servicio. Si la consulta
falla, permite reintentar. Los eventos nuevos se crean en el servidor; una
respuesta fallida no crea un evento local. Al actualizar la app, se borran una
sola vez los eventos antiguos guardados en Room.
