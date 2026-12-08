# Arquitectura

App Android (Kotlin + Jetpack Compose + Room) de recetas con perfiles. Un solo módulo Gradle
organizado en capas; las dependencias van siempre hacia el dominio.

```
ui  ──►  domain  ◄──  data
 │                      ▲
 └──────►  di  ─────────┘   (di conoce todo y arma las piezas)
```

| Paquete | Responsabilidad | Conoce a |
|---|---|---|
| `domain/model` | Modelos y reglas puras (`User`, `Recipe`, `RecipeDraft`, `AppNotification`) | nada |
| `domain/repository` | Contratos (`UserRepository`, `RecipeRepository`, `SessionRepository`, `AppBootstrap`) | `domain/model` |
| `domain/notification` | Generación de notificaciones (función pura) | `domain/model` |
| `data/local` | Room: `AppDatabase`, entidades, DAOs | — |
| `data/mapper` | Entidad ⇄ modelo de dominio | `data/local`, `domain` |
| `data/repository`, `data/session`, `data/seed` | Implementaciones de los contratos del dominio | `data/local`, `domain` |
| `di` | `AppContainer` (inyección manual) y fábricas de ViewModel | todo |
| `ui/theme`, `ui/components` | Tema y componentes reutilizables | `domain/model` |
| `ui/navigation` | `AppDestination`, `AppNavigator` (estado puro) y `AppNavHost` | `ui/screens` |
| `ui/shell` | Marco de la app: menú, barra superior, mensajes | `ui/navigation` |
| `ui/screens/<feature>` | Pantalla + ruta + ViewModel de cada funcionalidad | `domain`, `ui/components` |

## Convenciones

- **Una pantalla = un archivo.** Cada archivo trae su `XRoute` (obtiene estado del ViewModel) y su
  `XScreen` (sin estado, solo recibe datos y lambdas; se puede previsualizar y probar).
- **La UI nunca ve Room.** Solo usa modelos e interfaces del dominio.
- **Navegación en un solo lugar:** `AppNavigator` (Kotlin puro, con tests). Los ViewModels le
  notifican eventos (`onSignedIn`, `onRecipeDeleted`, …) y nunca tocan la UI.
- **Mensajes al usuario** por `Messenger` (canal → Snackbar); ningún ViewModel guarda un `errorMessage`.
- **Un ViewModel por funcionalidad:** `AuthViewModel`, `RecipesViewModel`, `ProfileViewModel`,
  `NotificationsViewModel`; `ShellViewModel` conserva navegación y mensajes entre rotaciones.
- Las bases de datos instaladas siguen funcionando: tablas y columnas de Room no cambiaron.

## Cómo agregar una pantalla

1. Agregar el destino a `AppDestination` (título, si muestra barra, a dónde vuelve).
2. Crear `ui/screens/<feature>/MiPantalla.kt` con `MiPantallaRoute` y `MiPantalla`.
3. Registrar la rama en `AppNavHost`.

## Tests

- JVM puro: `AppNavigatorTest`, `RecipeDraftTest`, `BuildNotificationsTest`, `FilterByQueryTest`,
  `AuthViewModelTest`, `RecipesViewModelTest` (con repositorios falsos en `testutil/Fakes.kt`).
- Robolectric: `UserDaoTest`, `RecipeDaoTest` (Room en memoria).
- Ejecutar: `./gradlew :app:testDebugUnitTest`.
