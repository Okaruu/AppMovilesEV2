# MPAZ Ticket

Aplicación móvil Android para la **gestión de solicitudes de mantención** de la Escuela Escritora Marcela Paz (San Bernardo).
Proyecto de la asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles** (Duoc UC).

> Prototipo académico: todos los usuarios, reportes, teléfonos, correos y mensajes son **ficticios**.
> La aplicación **no reemplaza los procedimientos de emergencia** de la escuela.

## Integrantes

- Carlos Miranda
- Sergio Torres
- Franco Fernández

## Problema y solución

Hoy los problemas de infraestructura, mobiliario y tecnología se informan de forma verbal, sin registro ni seguimiento.
MPAZ Ticket centraliza los reportes: cada funcionario registra el problema (categoría, ubicación, descripción, gravedad y fotos),
recibe un número de ticket (`MP-0001`) y puede seguir su estado. El encargado de TI prioriza, asigna, pide más información
y revisa estadísticas; el personal responsable actualiza el avance hasta cerrar el ticket.

## Funcionalidades implementadas

**General**
- Barra superior (azul marino `#062451` / dorado `#B88A00`) con menú lateral y notificaciones.
- Barra inferior: Inicio · Reportes · Cuenta.
- Vistas de registro, inicio de sesión y cierre de sesión. Menú desplegable con cuentas de demostración.
- Formularios validados por campo con íconos de error/válido y mensajes de ayuda.
- Animaciones: transiciones entre pantallas, contenido animado, barras de estadísticas, listas animadas.

**Cuenta (todos los perfiles)**
- **Editar perfil**: nombre, cargo y teléfono, con validación por campo. El correo no se puede cambiar porque es el identificador de acceso.
- **Recuperar contraseña** desde el inicio de sesión (`¿Olvidaste tu contraseña?`). Es una **simulación**: no se envía correo ni código de verificación.

**Funcionario**
- Inicio con resumen de la app y creación de reporte en la misma página (pide login/registro al enviar).
- **Prioridad automática**: se calcula según la subcategoría (ej. *Puertas y ventanas* → Media) y palabras clave de la descripción (ej. *vidrios rotos*, *cables pelados*, *inundación* → Alta). El funcionario puede subirla, no bajarla, y TI la confirma.
- Mis reportes con selector Pendientes / Revisados y edición de reportes activos (detalles, gravedad, fotos).
- Respuesta a solicitudes de información de TI con plazo (Alta 2 h · Media 6 h · Baja 8 h).
- Contactar a un administrador por correo, teléfono o mensaje interno.

**Administrador**
- Inicio con resumen mensual (reportes, pendientes, resueltos y prioridades más frecuentes).
- Ver reportes: activos con resumen de 3 líneas, botón Entrar, filtros e historial.
- Revisar y priorizar, asignar/reasignar, cambiar estado, solicitar más información.
- Panel de administrador: resumen mensual y semestral (por bimestres) con descarga en PDF.
- Mensajes agrupados por funcionario: responder, llamar, cerrar y borrar historial de cerrados.

**Responsable de la solución**
- Tickets asignados: iniciar trabajo, comentar, pedir materiales, adjuntar evidencia y marcar solucionado.

**Director (solo lectura)**
- Ve todos los reportes, el panel de resumen y los PDF.
- No crea reportes, no asigna, no comenta ni cambia estados.

## Tecnologías y arquitectura

- Kotlin + Jetpack Compose + **Material 3**
- **MVVM**: `ui/screens` (vistas) → `AppViewModel` (estado) → repositorios con `StateFlow` (`data/`)
- Navigation Compose
- **Retrofit + Gson + OkHttp** para la comunicación con el backend (`ApiClient.kt`)
- Persistencia local: `SharedPreferences` + JSON (`LocalStore.kt`)
- Backend: microservicio **Spring Boot** con base de datos **SQLite** (`backend/`)
- Validaciones centralizadas en `Validators` (`data/Models.kt`), separadas de la interfaz
- Reglas de permisos por rol en `TicketRules` y motor de prioridad en `PriorityEngine`

```
app/src/main/java/com/fabiancg/bottomappbar/
├── data/         Modelos, reglas, repositorios, almacenamiento local, estadísticas y PDF
├── ui/
│   ├── components/   Barras, menú y componentes reutilizables
│   ├── screens/      Pantallas de la app
│   ├── theme/        Colores y tema Material 3
│   ├── AppNavigation.kt
│   └── AppViewModel.kt
└── MainActivity.kt
backend/          Microservicio Spring Boot (tickets) con SQLite
```

## Sincronización con el backend

- Los reportes se guardan primero en el teléfono, así la app funciona **sin conexión**.
- Cada reporte queda marcado como *pendiente* hasta que el backend confirma la recepción.
- Al **abrir la app** con conexión, se envían los pendientes y se descargan los tickets del servidor.
- Un reporte creado sin conexión no se borra al sincronizar: se conserva y se reintenta el envío.
- La sincronización ocurre al iniciar la app, no en el instante en que vuelve internet.
- Usuarios, sesión y perfil se guardan solo en el teléfono.

## Backend (Spring Boot)

1. Abrir una terminal en la carpeta `backend/`.
2. Crear la carpeta de la base de datos (Git no sube carpetas vacías): `mkdir data`
3. Ejecutar: `.\mvnw.cmd spring-boot:run`
4. Debe aparecer `Started BackendApplication`. Dejar la terminal abierta mientras se usa la app.
5. Probar en el navegador: `http://localhost:8080/api/tickets`

URL base que usa la app (`ApiClient.kt`):

| Dónde corre la app | URL |
|---|---|
| Emulador de Android Studio | `http://10.0.2.2:8080/` |
| Teléfono real (mismo WiFi que el PC) | `http://IP-DEL-PC:8080/` (ver con `ipconfig`, Dirección IPv4) |

## Recursos nativos

| Recurso | Uso | Permiso |
|---|---|---|
| Cámara (`TakePicture`) | Foto del problema y evidencia | No requiere (usa la app de cámara del sistema) |
| Galería (Photo Picker) | Adjuntar imágenes | No requiere |
| Selector de archivos | Cargar PDF / Word | No requiere |
| `PdfDocument` / `PdfRenderer` | Generar y ver informes PDF | No requiere |
| MediaStore Descargas | Guardar PDF en el teléfono | No requiere (Android 10+) |
| Teléfono (`ACTION_DIAL`) y correo (`mailto:`) | Contactar a un administrador | No requiere |

Los archivos se guardan en el almacenamiento privado de la app y se comparten solo mediante `FileProvider`.

## Cómo ejecutar la app

1. Clonar el repositorio y abrir la carpeta en **Android Studio**.
2. Esperar la sincronización de Gradle.
3. (Opcional, para sincronizar tickets) Levantar el backend como se indica arriba.
4. Ejecutar en un emulador o teléfono con **Android 13 (API 33) o superior**.
5. Ingresar con una cuenta de demostración (contraseña `1234`):

| Correo | Perfil |
|---|---|
| ana@demo.cl | Funcionario |
| luis@demo.cl | Funcionario |
| tomas@demo.cl | Administrador (Encargado TI) |
| carla@demo.cl | Administradora |
| jorge@demo.cl | Responsable |
| marta@demo.cl | Responsable |
| patricia@demo.cl | Director (solo lectura) |

Para volver a los datos iniciales: **Restablecer datos de demostración** (pantalla de inicio de sesión).

## Pruebas

29 pruebas unitarias en `app/src/test/`: `ValidatorsTest`, `PriorityEngineTest` y `ModelosNegocioTest`.

- Android Studio: clic derecho sobre la carpeta `test` → **Run Tests**.
- Terminal: `.\gradlew.bat testDebugUnitTest`

## APK firmado

- Se genera en Android Studio: **Build → Generate Signed App Bundle / APK → APK → release**.
- El keystore (`.jks`) y sus contraseñas **no** se incluyen en el repositorio.
- 
## API externa

- `GET https://api.open-meteo.com/v1/forecast?latitude=-33.59&longitude=-70.70&current=temperature_2m`
- Muestra la temperatura de San Bernardo en el inicio. Datos: Open-Meteo.com