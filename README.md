# Enciclopedia de Maderas

Aplicación móvil Android (Kotlin + Jetpack Compose) conectada a tres microservicios propios en Spring Boot.
Proyecto semestral de **DSY1105 – Desarrollo de Aplicaciones Móviles** (Duoc UC).

---

## 1. Contexto y problemática

Al construir o reparar una vivienda, elegir la madera adecuada no es simple: cada especie tiene un
comportamiento distinto frente a la humedad, la carga o el uso en terminaciones, y la información suele
estar dispersa. Además, hay que saber **dónde comprarla** y llevar una lista de lo que se necesita cotizar.

**Enciclopedia de Maderas** resuelve esto en una sola app:

- Catálogo de maderas usadas en construcción en Chile (Pino Insigne, Roble Pellín, Eucalyptus, Coigüe, Raulí),
  con su tipo, recomendaciones de uso, búsqueda y filtros.
- Registro e inicio de sesión de usuarios.
- Directorio de proveedores / aserraderos.
- Lista de cotización y calculadora de cantidades.

Los datos se guardan en microservicios propios, de modo que el catálogo, los usuarios y los proveedores
se pueden **crear, editar y eliminar** desde la app.

---

## 2. Arquitectura general

```
┌──────────────────────── App Android (MVVM) ─────────────────────────┐
│  UI (Compose)  ──►  ViewModel (StateFlow)  ──►  Repository  ──►  Retrofit │
└──────────────────────────────────────┬──────────────────────────────┘
                                       │ HTTP / JSON
        ┌───────────────┬──────────────┼──────────────┬─────────────────────┐
        ▼               ▼              ▼              ▼                     ▼
  maderas-api     usuarios-api   proveedores-api   jsonplaceholder     DataStore + archivos
  :8090 (H2)      :8091 (H2)     :8092 (H2)        (API externa)       (almacenamiento local)
```

### 2.1 App móvil – patrón MVVM

| Capa | Responsabilidad |
|---|---|
| **View** (`ui/screens`) | Pantallas Compose. Solo muestran el estado y avisan las acciones del usuario. |
| **ViewModel** (`viewmodels`) | Guarda el estado con `StateFlow`, valida formularios y llama a los repositorios. Sobrevive a la rotación. |
| **Model** (`data`, `models`, `repository`) | Modelos de datos y repositorios que acceden a los microservicios, la API externa y el almacenamiento local. |

### 2.2 Paquetes de la app (`app/src/main/java/com/duoc/madera`)

```
├── MainActivity.kt          Punto de entrada: tema + Scaffold + AppNavigation
├── navigation/              Screen (rutas), NavigationEvent y AppNavigation (NavHost)
├── data/
│   ├── model/               Madera, Usuario, Proveedor, Post (datos que viajan por la red)
│   └── remote/              Interfaces Retrofit y configuración (RetrofitInstance, MicroservicioRetrofit)
├── models/                  Estado de formularios (UiState + Errores) y datos locales (Registro, Login)
├── repository/              Acceso a datos: microservicios, API externa, DataStore y fotos
├── viewmodels/              Lógica de presentación de cada pantalla
└── ui/
    ├── screens/             Pantallas (Login, Registro, Catálogo, Detalle, Proveedores, Posts, ...)
    ├── components/          Componentes reutilizables (botones animados, mensajes)
    └── theme/               Colores, tipografía y tema Material 3
```

### 2.3 Microservicios (`backend/`)

Los tres siguen la misma estructura por capas:

```
controller/   @RestController: recibe las peticiones HTTP y responde con el código adecuado
service/      Lógica de negocio
repository/   Interfaz JpaRepository (Spring Data genera las consultas)
model/        @Entity JPA = tabla de la base de datos
```

| Microservicio | Puerto | Entidad | Base de datos |
|---|---|---|---|
| `maderas-api` | 8090 | `Madera` (id, nombre, tipo, descripcion) | H2 en archivo `./data/maderasdb` |
| `usuarios-api` | 8091 | `Usuario` (id, nombre, apellido, correo, user, contrasenia) | H2 en archivo `./data/usuariosdb` |
| `proveedores-api` | 8092 | `Proveedor` (id, nombre, ciudad, telefono) | H2 en archivo `./data/proveedoresdb` |

Cada microservicio tiene su propia base de datos (H2 guardada en archivo, persiste al reiniciar) y una
consola web para revisarla: `http://localhost:<puerto>/h2-console`
(JDBC URL `jdbc:h2:file:./data/<nombre>db`, usuario `sa`, sin contraseña).

---

## 3. Endpoints

### maderas-api (`http://localhost:8090`)
| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/maderas` | 200 – lista de maderas |
| GET | `/api/maderas/{id}` | 200, o 404 si no existe |
| POST | `/api/maderas` | 201 – madera creada |
| PUT | `/api/maderas/{id}` | 200, o 404 si no existe |
| DELETE | `/api/maderas/{id}` | 204, o 404 si no existe |

### usuarios-api (`http://localhost:8091`)
| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/usuarios` | 200 – lista de usuarios |
| GET | `/api/usuarios/{id}` | 200, o 404 |
| POST | `/api/usuarios` | 201 registrado, o **409** si el nombre de usuario ya existe |
| POST | `/api/usuarios/login` | 200 si usuario y contraseña coinciden, o **401** |
| PUT | `/api/usuarios/{id}` | 200, o 404 |
| DELETE | `/api/usuarios/{id}` | 204, o 404 |

### proveedores-api (`http://localhost:8092`)
| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/proveedores` | 200 – lista de proveedores |
| GET | `/api/proveedores/{id}` | 200, o 404 |
| POST | `/api/proveedores` | 201 – proveedor creado |
| PUT | `/api/proveedores/{id}` | 200, o 404 |
| DELETE | `/api/proveedores/{id}` | 204, o 404 |

### Integración en la app

| Pantalla | Microservicio | Operaciones |
|---|---|---|
| Login | usuarios-api | `POST /login` |
| Registro | usuarios-api | `POST /api/usuarios` |
| Catálogo y detalle | maderas-api | GET, POST, PUT, DELETE |
| Proveedores | proveedores-api | GET, POST, PUT, DELETE |

---

## 4. Consumo de API externa

La pantalla **Posts** consume la API pública `https://jsonplaceholder.typicode.com/posts` con Retrofit
(Guía 14): `ApiService` (interfaz con `@GET`), `RetrofitInstance` (singleton con la URL base y el conversor
Gson), `PostRepository` y `PostViewModel`.

**Diferencia con los microservicios:** la API externa es de un tercero, solo se puede leer y no
controlamos sus datos ni su disponibilidad. Los microservicios son propios: definimos sus entidades,
endpoints y base de datos, y la app puede insertar, actualizar y eliminar información en ellos.

---

## 5. Funcionalidades de la app

| Requisito | Implementación |
|---|---|
| Diseño Material 3 | Tema propio (colores, tipografía), `Scaffold`, `TopAppBar`, `Card`, `OutlinedTextField`, `AlertDialog`, `FloatingActionButton` |
| Formularios validados | Login, Registro, Madera y Proveedor. Validación en el ViewModel con `UiState` + `Errores`, mostrada con `isError` y `supportingText` |
| Navegación | `NavHost` + `Screen` (sealed class) + `NavigationEvent` emitidos desde `MainViewModel` |
| Gestión de estado | `MutableStateFlow` privado / `StateFlow` público, observado con `collectAsState()` |
| Almacenamiento local | DataStore Preferences (usuarios y sesión) + foto de perfil guardada como PNG en el almacenamiento interno |
| Recursos nativos (2) | **Cámara** (`TakePicturePreview`, Intent del sistema) y **galería** (`PickVisualMedia`), ambos en el registro y sin permisos especiales |
| API externa | jsonplaceholder con Retrofit |
| Microservicios | 3 microservicios Spring Boot con CRUD y persistencia |

**Permiso de red local:** Android 17 (API 37) exige el permiso `ACCESS_LOCAL_NETWORK` para conectarse a
la red local, donde corren los microservicios. La app lo solicita al abrirse (aparece como "Dispositivos
cercanos") y debe aceptarse. También se habilita `usesCleartextTraffic` porque los microservicios locales
usan HTTP.

---

## 6. Requisitos y ejecución

### Requisitos
- Android Studio (proyecto con AGP 9.3, `compileSdk`/`targetSdk` 37, `minSdk` 24).
- **JDK 21** para los microservicios (`C:\Program Files\Java\jdk-21`).
- Emulador Android (probado en Pixel 7 Pro, API 37).

### Paso 1 – Levantar los microservicios
Abrir una terminal por microservicio:

```powershell
cd backend\maderas-api
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"; .\mvnw spring-boot:run
```
```powershell
cd backend\usuarios-api
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"; .\mvnw spring-boot:run
```
```powershell
cd backend\proveedores-api
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"; .\mvnw spring-boot:run
```

Verificar que respondan: `http://localhost:8090/api/maderas`, `http://localhost:8091/api/usuarios`,
`http://localhost:8092/api/proveedores`.

`maderas-api` carga 5 maderas iniciales la primera vez (si su tabla está vacía).

### Paso 2 – Ejecutar la app
1. Abrir el proyecto en Android Studio y sincronizar Gradle.
2. Iniciar el emulador y presionar **Run ▶**.
3. Aceptar el permiso de red local.
4. Registrarse (o iniciar sesión con un usuario existente en `usuarios-api`).

> Desde el emulador, la app llega al `localhost` del computador mediante la dirección `10.0.2.2`
> (configurada en `MicroservicioRetrofit`).

---

## 7. Pruebas unitarias

### App (`app/src/test`) – Kotest + MockK + kotlinx-coroutines-test (JUnit 5)
| Prueba | Qué valida | Qué se mockea |
|---|---|---|
| `PostViewModelTest` | La lista de posts se carga | Subclase falsa del ViewModel (sin internet) |
| `PostRepositoryTest` | El repositorio entrega lo que devuelve la API | `ApiService` con MockK |
| `MaderaRepositoryTest` | Listar, crear y eliminar en el microservicio | `MaderaApiService` con MockK |
| `MaderasViewModelTest` | Validación del formulario y llamadas POST / PUT / DELETE | `MaderaRepository` con MockK |

Ejecutar: clic derecho en `app/src/test/java` → **Run 'Tests in…'**, o `.\gradlew testDebugUnitTest`.

### Prueba de UI (`app/src/androidTest`) – Compose UI Test
- `PostScreenTest`: verifica que los títulos de los posts aparecen en pantalla (requiere emulador).

### Microservicio (`backend/maderas-api/src/test`) – JUnit 5 + Mockito
- `MaderaServiceTest`: listar, crear, actualizar (incluye id inexistente) y eliminar (incluye id inexistente),
  con `MaderaRepository` mockeado. Ejecutar: `.\mvnw test`.

**Aporte de las pruebas:** verifican la lógica sin depender de la red ni de la base de datos (gracias a los
mocks), detectan errores antes de ejecutar la app y protegen el comportamiento al hacer cambios.
Por ejemplo, si se cambia la validación del nombre de la madera, la prueba correspondiente falla.

---

## 8. Generación del APK firmado

1. Android Studio → **Build → Generate Signed App Bundle or APK…** → **APK** → Next.
2. **Create new…** keystore: ruta fuera del proyecto (ej. `C:\Users\<usuario>\keystores\madera-release.jks`),
   contraseña, alias `madera`, validez 25 años y datos del certificado (nombre, organización Duoc UC, país CL).
3. Seleccionar la variante **release** → **Create**.
4. El APK queda en `app/release/app-release.apk`.
5. Verificar la firma:
   ```powershell
   & "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.0.0\apksigner.bat" verify --print-certs app\release\app-release.apk
   ```

El keystore (`*.jks`) **no se sube al repositorio** (está en `.gitignore`): con él y su contraseña cualquiera
podría firmar versiones falsas de la app. Las actualizaciones deben firmarse siempre con la misma clave.

En `build.gradle.kts` la optimización R8 del build release está desactivada, porque con ella el APK se
cerraba al iniciar (`IllegalAccessError`).

---

## 9. Trabajo colaborativo

- Control de versiones con GitHub: una rama por funcionalidad (`fix/build`, `feature/api-externa`,
  `feature/microservicio`, `feature/crud-maderas`, `feature/galeria`, `feature/tests`,
  `feature/microservicios`, `feature/apk-release`, `feature/cambio-de-estilo-y-nuevas-funcionalidades`,
  `feature/integracion-estilo`) integradas a `main` mediante Pull Requests.
- Planificación de tareas en Trello (Por hacer / En curso / Finalizado).

**Integrantes (usuarios de GitHub):** kristian-c94 / Christian, lobosz / Diego Lobos Ortiz, camicoptero, SJ- Alumno.
