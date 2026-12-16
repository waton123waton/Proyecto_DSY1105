# CORPALIV – Alba Lab

Aplicación Android desarrollada para la asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles**.

La aplicación presenta información de **CORPALIV y Alba Lab**, sus programas de inclusión social y laboral, productos, impacto social y alternativas de colaboración. Se conecta a cinco microservicios propios y a una API externa.

## Integrantes

- Sebastián Sellao
- Enzo Muñoz

## Funcionalidades

- **Inicio, Nosotros y Colaboraciones:** información de CORPALIV y Alba Lab.
- **Programas, Catálogo e Impacto social:** contenido leído de los microservicios. Coordinadores y administradores pueden crear, editar y eliminar.
- **Feriados:** feriados de Chile obtenidos de una API externa, en la pantalla Programas.
- **Contacto:** formulario que envía la solicitud a un microservicio.
- **Solicitudes recibidas:** revisión y cambio de estado según el rol.
- **Cuentas:** registro, inicio de sesión, recuperación de contraseña y edición de perfil.
- **Usuarios y roles:** administración de cuentas.
- **Foto de perfil:** con cámara o galería, distinta para cada cuenta.
- **Formularios:** cada campo muestra un ícono y un mensaje cuando hay un error.

## Roles

| Rol | Permisos |
|---|---|
| Usuario | Ver contenido, enviar solicitudes y editar su perfil |
| Voluntario | Además, revisar solicitudes y cambiar su estado |
| Coordinador | Además, gestionar programas, productos e indicadores |
| Administrador | Además, eliminar solicitudes y administrar cuentas y roles |

Toda cuenta nueva comienza como Usuario. `ms-usuarios` crea cuentas de demostración; sus datos están en
`backend/ms-usuarios/src/main/java/cl/corpaliv/msusuarios/DatosDemo.java`.

## Arquitectura

La aplicación usa **MVVM**:

`Pantalla Compose → ViewModel → Repository → Retrofit (microservicios) o Room (teléfono)`

| Carpeta | Contenido |
|---|---|
| `ui` | Pantallas y componentes |
| `viewmodel` | Estado de cada pantalla |
| `validacion` | Reglas de los formularios |
| `repository` | Acceso a los datos |
| `network` | Servicios Retrofit y manejo de errores de red |
| `data` | Base de datos Room y archivos de fotos |
| `model` | Clases del negocio |

## Herramientas utilizadas

- **Kotlin**, **Jetpack Compose** y **Material Design 3**.
- **Navigation Compose**, **ViewModel** y **corrutinas**.
- **Retrofit** y **Gson** para las API.
- **Room** para guardar la sesión y la foto de cada cuenta.
- **JUnit**, **MockK** y **Kover** para las pruebas y su cobertura.
- **Spring Boot**, **JPA** y **H2** en los microservicios.
- **Docker Compose** para ejecutarlos.
- **Git y GitHub** para el control de versiones.

Las contraseñas se guardan solo en `ms-usuarios`, como un hash. El teléfono nunca las almacena.

## Microservicios

| Microservicio | Puerto | Ruta | Operaciones |
|---|---|---|---|
| `ms-vinculacion` | 8080 | `/api/solicitudes` | GET, POST, PUT, DELETE y PATCH `/{id}/estado` |
| `ms-usuarios` | 8081 | `/api/usuarios` | GET, PUT, DELETE, POST `/registro`, `/login`, `/recuperar`, PUT `/{id}/perfil` y `/{id}/rol` |
| `ms-catalogo` | 8082 | `/api/productos` | GET, POST, PUT, DELETE |
| `ms-programas` | 8083 | `/api/programas` | GET, POST, PUT, DELETE |
| `ms-impacto` | 8084 | `/api/indicadores` | GET, POST, PUT, DELETE |

**API externa:** [Nager.Date](https://date.nager.at/), feriados públicos de Chile.

## Recursos nativos del dispositivo

- **Cámara:** toma la fotografía de perfil. Solicita el permiso al usarla.
- **Galería:** permite elegir una imagen del dispositivo.

## Cómo ejecutar el proyecto

Requisitos: Android Studio, Docker Desktop y un emulador.

1. Clonar el repositorio:

```
git clone https://github.com/waton123waton/Proyecto_DSY1105.git
```

2. Abrir Docker Desktop y, en la carpeta del proyecto, iniciar los microservicios. Los puertos 8080 a 8084 deben estar libres:

```
docker compose up -d --build
```

3. Abrir la carpeta **Proyecto_DSY1105** en Android Studio y esperar la sincronización de **Gradle**.
4. Seleccionar un emulador y presionar **Run**.

La aplicación usa la dirección `10.0.2.2`, que representa al computador desde el emulador. En un teléfono físico los microservicios no estarán disponibles con esa dirección.

## Pruebas unitarias

```
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:koverHtmlReportDebug
```

- Resultado: **61 pruebas** y **96,2 % de cobertura de líneas** en la lógica (`model`, `network`, `repository`, `validacion` y `viewmodel`).
- No se incluyen en la medición las pantallas Compose ni el paquete `data`, que dependen de Android.
- Informe: `app/build/reports/kover/htmlDebug/index.html`.

Los microservicios tienen sus propias pruebas, en la carpeta `src/test` de cada uno.

## APK firmado

- **APK:** [`app/release/app-release.apk`](app/release/app-release.apk)
- **Archivo de firma:** `corpaliv.jks`
- **Configuración:** bloque `signingConfigs` de `app/build.gradle.kts`
- **Package Name:** `com.example.proyecto_dsy1105`
- **Versión:** `1.0` (`versionCode: 1`)
- **Compatibilidad:** Android 8.0 (API 26) o superior.

### Generar el APK

1. Copiar `keystore.properties.example` como `keystore.properties`.
2. Completar las contraseñas y el alias. Este archivo **no se sube al repositorio**.
3. Ejecutar:

```
.\gradlew.bat :app:assembleRelease
```

El resultado queda en `app/build/outputs/apk/release/app-release.apk`.

### Instalar el APK

1. Arrastrar `app-release.apk` sobre un emulador en ejecución o copiarlo al dispositivo.
2. Si el sistema lo solicita, habilitar **Instalar aplicaciones de origen desconocido**.
3. Si ya está instalada una versión con otra firma, desinstalarla primero.

### Evidencia de la firma

Imagen de verificacion de firma digital

<img width="963" height="616" alt="image" src="https://github.com/user-attachments/assets/2ec837c0-e75c-4e74-8867-158dcc419cad" />

Y jks

<img width="83" height="94" alt="image" src="https://github.com/user-attachments/assets/3848e3a5-9c57-4179-a6ee-b5854d049968" />
