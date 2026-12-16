# Guía para la defensa

Las rutas de la app parten de `app/src/main/java/com/example/proyecto_dsy1105/`.

## 1. Levantar todo desde cero

1. Abrir **Docker Desktop** y esperar que diga *Engine running*.
2. Si los puertos 8080 u 8081 están ocupados en este computador, abrir PowerShell **como administrador**:

```powershell
Stop-Service -Name Tomcat, Apache2.4
```

3. En la carpeta del proyecto:

```powershell
docker compose up -d --build
```

4. Comprobar que hay cinco contenedores en ejecución:

```powershell
docker compose ps
```

5. Abrir en el navegador `http://localhost:8083/api/programas`. Debe mostrar los programas en JSON.
6. Iniciar el emulador (**Graphics: Software**, cámara trasera **Emulated**) y presionar **Run**.

Para detener todo sin borrar los datos: `docker compose down`. **No usar `-v`**, porque borra las bases de datos.

### Cuentas de demostración

| Correo | Rol |
|---|---|
| `usuario@corpaliv.cl` | Usuario |
| `voluntario@corpaliv.cl` | Voluntario |
| `coordinador@corpaliv.cl` | Coordinador |
| `admin@corpaliv.cl` | Administrador |

La clave está en `DatosDemo.java` de `ms-usuarios`.

### Recorrido sugerido

1. Sin cuenta: Programas y feriados (API externa).
2. Contacto: enviar vacío para mostrar los errores y luego enviar una solicitud.
3. Coordinador: crear y editar un producto.
4. Administrador: cambiar el estado de la solicitud y mostrar los roles.
5. Perfil: tomar una foto, cerrar la app y abrirla. La sesión y la foto siguen (Room).

## 2. MVVM con archivos reales

Ejemplo, guardar un programa:

1. **View:** `ui/screens/ProgramasScreen.kt` usa `ui/components/SeccionContenido.kt`. Solo dibuja y avisa lo que hizo el usuario.
2. **ViewModel:** `viewmodel/ContenidoViewModel.kt` revisa el rol, valida y publica el estado en un `StateFlow`.
3. **Repository:** `repository/ContenidoRepository.kt` decide si es POST (sin id) o PUT (con id).
4. **Network:** `network/ServiciosContenidoApi.kt` define las llamadas Retrofit.
5. La pantalla observa el `StateFlow` con `collectAsState()` y se redibuja sola.

**¿Por qué separar?** Se puede probar la lógica sin abrir la app y cambiar una parte sin tocar las demás.

### Programación orientada a objetos

| Concepto | Dónde |
|---|---|
| Abstracción | `model/ElementoContenido.kt`, `validacion/Validador.kt` |
| Herencia | `Programa`, `Producto` e `Indicador` heredan de `ElementoContenido` |
| Polimorfismo | `encabezado()` y `detalle()` entregan un texto distinto en cada subclase |
| Encapsulamiento | `_uiState` es privado; la pantalla solo lee `uiState` |

### Room

- **Entidad:** `data/Cuenta.kt`, la tabla `cuentas`.
- **DAO:** `data/CuentaDao.kt`, las consultas.
- **Base de datos:** `data/CorpalivDatabase.kt`, una sola instancia para toda la app.
- **Uso:** `repository/SesionRepository.kt`.

Guarda la sesión y el nombre del archivo de la foto. **Nunca guarda la contraseña.** Para verla: Android Studio → **View → Tool Windows → App Inspection → Database Inspector**.

### Errores de red

`network/Conexion.kt` captura cada excepción (tiempo agotado, servidor apagado, sin Internet, error HTTP, JSON inválido) y la convierte en un mensaje. **Demostración:** `docker compose stop ms-programas`, abrir Programas, ver el mensaje, `docker compose start ms-programas` y presionar **Reintentar**.

## 3. Endpoints y pantallas

| Microservicio | Endpoint | Pantalla |
|---|---|---|
| ms-vinculacion (8080) | `POST /api/solicitudes` | Contacto |
| | `GET /api/solicitudes`, `PATCH /{id}/estado`, `DELETE /{id}` | Solicitudes recibidas |
| | `GET /{id}`, `PUT /{id}` | Sin pantalla; completan el CRUD |
| ms-usuarios (8081) | `POST /api/usuarios/registro` | Registro |
| | `POST /login` | Iniciar sesión |
| | `POST /recuperar` | Recuperar contraseña |
| | `PUT /{id}/perfil` | Editar mis datos |
| | `GET`, `PUT /{id}/rol`, `DELETE /{id}` | Usuarios y roles |
| | `GET /{id}`, `PUT /{id}` | Sin pantalla |
| ms-catalogo (8082) | `GET`, `POST`, `PUT`, `DELETE /api/productos` | Catálogo |
| ms-programas (8083) | `GET`, `POST`, `PUT`, `DELETE /api/programas` | Programas |
| ms-impacto (8084) | `GET`, `POST`, `PUT`, `DELETE /api/indicadores` | Impacto social |
| API externa | `https://date.nager.at/api/v3/PublicHolidays/{año}/CL` | Programas (feriados) |

Cada microservicio tiene su propia base de datos H2, guardada en un volumen de Docker.

## 4. Prueba unitaria en vivo

Archivo: `app/src/test/java/com/example/proyecto_dsy1105/viewmodel/AuthViewModelTest.kt`
Prueba: **`login correcto guarda el usuario en el estado`**

Ejecutarla con la flecha verde junto a la prueba, o en la terminal:

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "*AuthViewModelTest*"
```

- **Qué simula (mock):** `UsuarioRepository` y `SesionRepository`. No usa red, servidor ni base de datos.
- **Preparar:** `every { repository.iniciarSesion(...) } returns ana` define la respuesta falsa.
- **Actuar:** llama a `viewModel.iniciarSesion(...)`.
- **Comprobar:** el usuario queda en el estado, `cargando` vuelve a `false` y `verify` confirma que la sesión se guardó.
- **`ReglaMainDispatcher`:** reemplaza el hilo principal de Android, que no existe en estas pruebas.

**Si piden que falle:** cambiar `assertEquals(ana, estado.usuario)` por `assertNull(estado.usuario)`, ejecutar, leer el error y deshacer.

Cobertura (96,2 % de líneas de la lógica; no mide pantallas ni el paquete `data`):

```powershell
.\gradlew.bat :app:koverHtmlReportDebug
```

## 5. Ejercicios de modificación en vivo

Practicar sin guardar en GitHub. Los tres se hicieron en una copia del proyecto: compilan y pasan las pruebas.

### A. Campo nuevo de punta a punta: duración en semanas de un programa

**Backend**, en `backend/ms-programas/src/main/java/cl/corpaliv/msprogramas/`:

1. `model/Programa.java`, debajo de `activo`:

```java
@Min(1)
private Integer semanas;

public Integer getSemanas() { return semanas; }
public void setSemanas(Integer semanas) { this.semanas = semanas; }
```

2. `controller/ProgramaController.java`, en el PUT, debajo de `p.setActivo(...)`:

```java
p.setSemanas(datos.getSemanas());
```

3. Reconstruir. La columna se crea sola porque `ddl-auto=update`:

```powershell
docker compose up -d --build ms-programas
```

**App:**

4. `model/ElementoContenido.kt`, último parámetro de `Programa` (agregar una coma después de `activo`):

```kotlin
val semanas: Int? = null
```

Y para mostrarlo, al final de su `detalle()`:

```kotlin
+ "\nDuración: ${semanas ?: "sin definir"} semanas"
```

5. `viewmodel/ContenidosViewModels.kt`, en `ProgramasViewModel`, tres líneas. Poner una coma al final de la línea anterior en cada lugar:

```kotlin
// En campos
CampoFormulario("semanas", "Duración en semanas", ValidadorNumero("Debes ingresar la duración.", 1, 52), esNumero = true)

// En valoresDe
"semanas" to (elemento.semanas ?: 1).toString()

// En construir
semanas = valores.getValue("semanas").toInt()
```

El formulario dibuja y valida el campo sin tocar la pantalla, porque recorre la lista `campos`.

6. `ContenidoViewModelTest.kt`: las pruebas detectan el cambio. Agregar `, 4` después de `false` en el `Programa` de ejemplo y `"semanas"` en la lista de campos esperados.

**Orden para recordarlo:** entidad → controlador → Docker → modelo → ViewModel → prueba.

### B. Formulario nuevo con validaciones: Inscripción

1. Crear `viewmodel/InscripcionViewModel.kt`:

```kotlin
package com.example.proyecto_dsy1105.viewmodel

import androidx.lifecycle.ViewModel
import com.example.proyecto_dsy1105.validacion.ValidadorCorreo
import com.example.proyecto_dsy1105.validacion.ValidadorNumero
import com.example.proyecto_dsy1105.validacion.ValidadorTexto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class InscripcionUiState(
    val errorNombre: String = "",
    val errorCorreo: String = "",
    val errorEdad: String = "",
    val enviado: Boolean = false
)

class InscripcionViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(InscripcionUiState())
    val uiState: StateFlow<InscripcionUiState> = _uiState

    fun enviar(nombre: String, correo: String, edad: String) {
        val errorNombre = ValidadorTexto("Debes ingresar tu nombre.", 3, "Mínimo 3 caracteres.").validar(nombre)
        val errorCorreo = ValidadorCorreo().validar(correo)
        val errorEdad = ValidadorNumero("Debes ingresar tu edad.", 18, 99).validar(edad)

        _uiState.value = InscripcionUiState(
            errorNombre = errorNombre,
            errorCorreo = errorCorreo,
            errorEdad = errorEdad,
            enviado = errorNombre.isEmpty() && errorCorreo.isEmpty() && errorEdad.isEmpty()
        )
    }
}
```

2. Crear `ui/screens/InscripcionScreen.kt`:

```kotlin
package com.example.proyecto_dsy1105.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyecto_dsy1105.ui.components.CampoTexto
import com.example.proyecto_dsy1105.viewmodel.InscripcionViewModel

@Composable
fun InscripcionScreen(inscripcionViewModel: InscripcionViewModel = viewModel()) {
    val estado by inscripcionViewModel.uiState.collectAsState()
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var edad by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Text("Inscripción", style = MaterialTheme.typography.headlineSmall)
        CampoTexto(nombre, { nombre = it }, "Nombre", estado.errorNombre)
        CampoTexto(correo, { correo = it }, "Correo", estado.errorCorreo, KeyboardType.Email)
        CampoTexto(edad, { edad = it }, "Edad", estado.errorEdad, KeyboardType.Number)
        Button(onClick = { inscripcionViewModel.enviar(nombre, correo, edad) }) { Text("Inscribirme") }
        if (estado.enviado) Text("Inscripción correcta.")
    }
}
```

3. `navigation/AppNavigation.kt`, dos líneas:

```kotlin
// En opcionesMenu
OpcionMenu("inscripcion", "Inscripción", Icons.Default.Edit),

// Antes de composable("nosotros")
composable("inscripcion") { InscripcionScreen() }
```

### C. Card y LazyColumn en "Quiénes somos"

En `ui/screens/NosotrosScreen.kt`, antes del último `Spacer` de `NosotrosScreen`:

```kotlin
Text("Nuestros valores", style = MaterialTheme.typography.titleLarge)

val valores = listOf("Inclusión", "Autonomía", "Respeto", "Colaboración")
LazyColumn(
    modifier = Modifier.height(240.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
) {
    items(valores) { valor ->
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(valor, modifier = Modifier.padding(16.dp))
        }
    }
}
```

Imports:

```kotlin
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
```

**Cuidado:** esa pantalla ya se desplaza con `verticalScroll`. Una `LazyColumn` sin `height` dentro de ella **cierra la app**, porque su altura sería infinita.

**¿Diferencia con `Column`?** `Column` crea todos los elementos. `LazyColumn` crea solo los visibles, por eso sirve para listas largas.

## 6. APK firmado

1. La firma está en `corpaliv.jks`. Identifica a quien publica la app.
2. Los datos están en `keystore.properties`, que no se sube a GitHub. `app/build.gradle.kts` los lee en `signingConfigs`.
3. Generar el APK:

```powershell
.\gradlew.bat :app:assembleRelease
```

4. Queda en `app/build/outputs/apk/release/app-release.apk`. La copia entregada está en `app/release/`.
5. Instalarlo arrastrándolo al emulador. Si la app ya está instalada desde **Run**, desinstalarla primero, porque tiene otra firma.

**Debug y release:** debug usa una firma automática para desarrollar; release usa la firma propia.

**`networkSecurityConfig`:** Android bloquea HTTP. `res/xml/network_security_config.xml` lo permite solo hacia `10.0.2.2`, los microservicios locales.

## 7. Preguntas probables

- **¿Por qué `10.0.2.2`?** Es el computador visto desde el emulador. `localhost` sería el propio emulador.
- **¿Cómo se guardan las contraseñas?** En `ms-usuarios`, como hash PBKDF2. No se pueden leer.
- **¿Para qué `Dispatchers.IO`?** Para hacer red y base de datos fuera del hilo principal y no congelar la pantalla.
- **¿Qué es un `StateFlow`?** Un valor observable: cuando cambia, la pantalla se actualiza.
- **¿La seguridad está completa?** No. El servidor exige la contraseña de un administrador solo para cambiar roles. Los demás permisos los controla la app; una versión real los validaría en el backend, por ejemplo con JWT.
- **¿Y si cambian mi rol con la sesión abierta?** La app lo actualiza al volver a iniciar sesión.

## 8. Si algo falla

- **Gradle muestra un error extraño de caché o de `ksp`:** **Build → Clean Project** y volver a ejecutar.
- **Docker dice que un puerto está en uso:** repetir el paso 2 de la sección 1.
- **La app dice que no se pudo conectar:** revisar `docker compose ps`.
- **El emulador se reinicia al abrir la cámara:** poner **Graphics: Software** y hacer **Cold Boot**.
