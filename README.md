<div align="center">

# SPACE AI

### Asistente robótico para Android con una experiencia visual futurista

Aplicación móvil nativa desarrollada con Kotlin y Jetpack Compose, optimizada para
orientación horizontal. Su interfaz presenta un rostro robótico interactivo que
simula localmente el flujo de una conversación con un asistente de inteligencia artificial.

[![Android](https://img.shields.io/badge/Android-Nativo-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Hilt](https://img.shields.io/badge/DI-Hilt-34A853?logo=android&logoColor=white)](https://dagger.dev/hilt/)
[![minSdk](https://img.shields.io/badge/minSdk-24-2EA44F)](app/build.gradle.kts)
[![Licencia](https://img.shields.io/badge/licencia-TIPO__DE__LICENCIA-lightgrey)](#licencia)



## Descripción

SPACE AI explora una interfaz conversacional en la que el propio robot funciona
como superficie de interacción. Al tocar su rostro comienza una secuencia local
que recorre los estados de escucha, procesamiento y respuesta. Los ojos, la boca,
la forma de onda y los mensajes de estado reaccionan durante la simulación.

El proyecto implementa actualmente el **frontend y la lógica local simulada**.
No realiza reconocimiento de voz, síntesis de voz ni solicitudes reales a un
servicio de inteligencia artificial.

## Características

- Interfaz construida completamente con Jetpack Compose y Material 3.
- Diseño adaptado a teléfonos en orientación horizontal.
- Rostro robótico dibujado y animado mediante Compose Canvas.
- Interacción directa al tocar cualquier parte visible del robot.
- Animaciones de ojos, boca, parpadeo, mirada y respuesta al nivel de audio.
- Forma de onda animada durante los estados de escucha y respuesta.
- Fondo futurista con partículas y elementos holográficos.
- Flujo local de conversación con estados observables.
- Opción para detener la simulación y reintentar después de un error.
- Navegación con Navigation Compose.
- Inyección de dependencias mediante Hilt.
- Separación por capas con MVVM y Clean Architecture.
- Pruebas unitarias del `ViewModel` y pruebas de interfaz con Compose UI Test.
- Puntos de extensión preparados para una API remota y una futura animación Rive.

## Tecnologías

| Tecnología | Uso en el proyecto |
| --- | --- |
| Kotlin `2.2.10` | Lenguaje principal |
| Jetpack Compose | Construcción declarativa de la interfaz |
| Material 3 | Tipografía, tema y componentes visuales |
| Compose BOM `2026.02.01` | Gestión compatible de versiones Compose |
| Android Gradle Plugin `9.2.1` | Sistema de compilación Android |
| Gradle Wrapper `9.4.1` | Automatización de compilación y pruebas |
| Coroutines `1.10.2` | Simulación asíncrona y manejo de estados |
| StateFlow / SharedFlow | Estado observable y efectos de una sola ejecución |
| Lifecycle ViewModel | Gestión del estado de presentación |
| Navigation Compose `2.9.8` | Navegación entre destinos |
| Hilt `2.60.1` + KSP | Inyección y generación de dependencias |
| JUnit 4 | Pruebas unitarias |
| Compose UI Test / Espresso | Pruebas instrumentadas de interfaz |

> Rive `11.8.0` está declarado en el catálogo de versiones, pero todavía no está
> agregado como dependencia del módulo ni utiliza un recurso `.riv`.

## Arquitectura

El proyecto sigue **MVVM + Clean Architecture** para mantener separadas la
interfaz, las reglas de negocio y las fuentes de datos.

```mermaid
flowchart LR
    UI["Compose UI<br/>Screen + Components"] --> VM["AssistantViewModel"]
    VM --> UC["Use Cases"]
    UC --> REPO["AssistantRepository"]
    REPO --> LOCAL["AssistantLocalDataSource"]
    REPO -. integración futura .-> REMOTE["AssistantRemoteDataSource"]
    REMOTE -.-> API["AssistantApiService"]
```

| Capa | Responsabilidad |
| --- | --- |
| `presentation` | Pantallas Compose, estado de UI, eventos, efectos, navegación y animaciones |
| `domain` | Modelos, contrato del repositorio y casos de uso |
| `data` | Fuentes local/remota, DTO, servicio y repositorio concreto |
| `di` | Módulos de Hilt y enlaces entre interfaces e implementaciones |
| `ui/theme` | Colores, formas, tipografía, dimensiones y tokens de animación |

El `AssistantViewModel` recibe los casos de uso por constructor, expone un
`StateFlow<AssistantUiState>` y procesa acciones mediante `AssistantUiEvent`.
La implementación activa de `AssistantRepository` usa
`AssistantLocalDataSource`, por lo que todo el flujo funciona sin conexión.

## Estructura del proyecto

```text
eyes-ai/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   └── java/org/utl/idgs901/eyes_ai/
│       │       ├── data/
│       │       │   ├── datasource/
│       │       │   ├── model/
│       │       │   ├── repository/
│       │       │   └── service/
│       │       ├── di/
│       │       ├── domain/
│       │       │   ├── model/
│       │       │   ├── repository/
│       │       │   └── usecase/
│       │       ├── presentation/
│       │       │   ├── animation/
│       │       │   ├── assistant/
│       │       │   ├── components/
│       │       │   └── navigation/
│       │       └── ui/theme/
│       ├── test/                  # Pruebas unitarias
│       └── androidTest/           # Pruebas instrumentadas de Compose
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
└── gradlew.bat
```

## Estados del asistente

La simulación se controla mediante `AssistantStatus`:

| Estado | Mensaje principal | Comportamiento |
| --- | --- | --- |
| `Idle` | `Listo para ayudarte` | El robot espera una interacción |
| `Listening` | `Te escucho...` | Activa la forma de onda y simula la escucha durante 3 segundos |
| `Thinking` | `Pensando...` | Deshabilita temporalmente la interacción durante 2 segundos |
| `Speaking` | `Respondiendo...` | Anima la respuesta y la forma de onda durante 4 segundos |
| `Error` | `No pude conectarme...` | Informa el fallo y permite reintentar |

Flujo simulado predeterminado:

```text
Idle → Listening → Thinking → Speaking → Idle
```

Los niveles de audio también son simulados mediante patrones locales actualizados
cada 120 ms. No representan amplitud capturada desde el micrófono.

## Requisitos previos

- Android Studio compatible con Android Gradle Plugin `9.2.1`.
- JDK `21`, configurado como toolchain del daemon de Gradle.
- Android SDK con plataforma de compilación API `37`.
- Dispositivo físico o emulador con Android 7.0, API `24`, o superior.
- Git para clonar el repositorio.

Configuración Android actual:

| Propiedad | Valor |
| --- | --- |
| `applicationId` | `org.utl.idgs901.eyes_ai` |
| `minSdk` | `24` |
| `targetSdk` | `36` |
| `compileSdk` | `37` |
| `versionName` | `1.0` |
| Orientación | Horizontal (`landscape`) |

## Instalación y ejecución

1. Clona el repositorio:

   ```bash
   git clone https://github.com/lattice-systems/eyes-ai.git
   cd eyes-ai
   ```

2. Abre la carpeta raíz en Android Studio.

3. Espera a que finalice la sincronización de Gradle y la descarga del SDK.

4. Selecciona la configuración `app` y un dispositivo compatible.

5. Ejecuta la aplicación desde Android Studio o instálala desde la terminal:

   **macOS / Linux**

   ```bash
   ./gradlew installDebug
   ```

   **Windows**

   ```powershell
   .\gradlew.bat installDebug
   ```

El APK de depuración se genera en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Comandos de Gradle

Ejemplos para macOS y Linux:

```bash
# Compilar el APK de depuración
./gradlew assembleDebug

# Ejecutar pruebas unitarias
./gradlew testDebugUnitTest

# Ejecutar pruebas instrumentadas en un dispositivo conectado
./gradlew connectedDebugAndroidTest

# Ejecutar Android Lint
./gradlew lintDebug

# Ejecutar compilación, pruebas unitarias y lint
./gradlew assembleDebug testDebugUnitTest lintDebug
```

En Windows reemplaza `./gradlew` por `.\gradlew.bat`.

## Integraciones futuras

### API de inteligencia artificial

El proyecto ya contiene `AssistantApiService`, `AssistantRemoteDataSource`, DTO
de solicitud/respuesta y un módulo de Hilt con una implementación remota pendiente.
Para conectar una API real:

1. Agrega un cliente HTTP, como Retrofit o Ktor, al catálogo de versiones y al módulo `app`.
2. Implementa `AssistantApiService` y configura el cliente en `DataModule`.
3. Inyecta `AssistantRemoteDataSource` en `AssistantRepositoryImpl`.
4. Mapea los DTO a modelos del dominio y devuelve errores tipados.
5. Agrega el permiso `android.permission.INTERNET` al manifiesto.
6. Conserva la fuente local como `fake` para pruebas y previews.

La app móvil no debe comunicarse directamente con un proveedor usando una clave
secreta. La arquitectura recomendada es:

```text
Aplicación Android → Backend propio autenticado → Proveedor de IA
```

### Speech-to-Text

Para incorporar reconocimiento de voz:

1. Agrega `android.permission.RECORD_AUDIO` al manifiesto.
2. Solicita el permiso en tiempo de ejecución.
3. Implementa un servicio de transcripción basado en `SpeechRecognizer` o en un backend.
4. Inicia la captura al entrar en `Listening`.
5. Envía el texto transcrito mediante `SendQuestionUseCase`.
6. Sustituye los patrones simulados por amplitud real normalizada entre `0f` y `1f`.

La captura debe detenerse al cambiar de estado, cancelar la conversación o salir
de la pantalla.

### Text-to-Speech

Una integración con `TextToSpeech` de Android puede:

1. Inicializar el motor respetando el ciclo de vida.
2. Reproducir la respuesta al entrar en `Speaking`.
3. Actualizar el estado a `Idle` al terminar la locución.
4. Detener y liberar el motor al cancelar o destruir la pantalla.
5. Comunicar errores al `ViewModel` para activar el estado `Error`.

### Rive

El proyecto incluye adaptadores de fallback:
`RiveRobotAnimationController` y `RiveRobotFace`. Para habilitar Rive:

1. Agrega `implementation(libs.rive.android)` en `app/build.gradle.kts`.
2. Coloca el archivo `robot_face.riv` en `app/src/main/res/raw/`.
3. Define una máquina de estados y entradas equivalentes a los estados del asistente.
4. Sustituye el fallback Compose dentro de `RiveRobotFace`.
5. Conecta `status`, `audioLevel`, parpadeo y mirada con las entradas de Rive.
6. Mantén la implementación Compose como respaldo y para pruebas.

## Pruebas

El proyecto contiene dos niveles de pruebas:

| Tipo | Ubicación | Cobertura funcional |
| --- | --- | --- |
| Unitarias | `app/src/test/` | Estado inicial, transiciones, cancelación, duplicados, errores, reintento y nivel de audio |
| Instrumentadas | `app/src/androidTest/` | Contenido por estado, interacción con el robot, accesibilidad básica y forma de onda |

Para las pruebas instrumentadas se requiere un emulador o dispositivo conectado:

```bash
./gradlew connectedDebugAndroidTest
```


## Roadmap

- [x] Interfaz horizontal con Jetpack Compose.
- [x] Rostro robótico animado con Canvas.
- [x] Estados `Idle`, `Listening`, `Thinking`, `Speaking` y `Error`.
- [x] Simulación local del flujo conversacional.
- [x] Arquitectura MVVM + Clean Architecture.
- [x] Inyección de dependencias con Hilt.
- [x] Pruebas unitarias y pruebas de interfaz Compose.
- [ ] Captura real de audio y Speech-to-Text.
- [ ] Integración con un backend de inteligencia artificial.
- [ ] Reproducción de respuestas con Text-to-Speech.
- [ ] Implementación del rostro mediante una máquina de estados Rive.
- [ ] Persistencia opcional del historial de conversación.
- [ ] Integración continua para compilación, lint y pruebas.

## Seguridad

- **Nunca incluyas claves de API, tokens o secretos dentro de la aplicación.**
- No almacenes secretos en `strings.xml`, `BuildConfig`, recursos, código Kotlin
  ni archivos que terminen dentro del APK.
- No subas archivos locales con credenciales al repositorio.
- Usa un backend propio para custodiar las credenciales del proveedor de IA.
- Autentica las solicitudes de la app al backend y aplica límites de uso.
- Utiliza HTTPS y valida las respuestas del servidor.
- Solicita únicamente los permisos de Android indispensables.
- Evita registrar audio, transcripciones, tokens o información personal en Logcat.
- Define políticas de retención y consentimiento antes de procesar voz real.

> Las variables locales pueden ayudar durante el desarrollo, pero no convierten
> una clave incluida en el APK en un secreto. Todo dato empacado en la app puede
> ser recuperado mediante ingeniería inversa.

## Contribución

Las contribuciones son bienvenidas. Para proponer un cambio:

1. Crea un fork del repositorio.
2. Crea una rama descriptiva:

   ```bash
   git checkout -b feature/nombre-del-cambio
   ```

3. Mantén los cambios pequeños, enfocados y acompañados por pruebas.
4. Ejecuta compilación, pruebas y lint antes de enviar el cambio.
5. Crea un commit claro y abre un Pull Request con contexto y capturas cuando aplique.

Antes de contribuir, documenta decisiones que alteren contratos entre capas y
evita introducir dependencias que no sean necesarias.




## Autor

Desarrollado por **Lattice Systems**.

- GitHub: [PabloDev24](https://github.com/PabloDev24)
- Repositorio: [lattice-systems/eyes-ai](https://github.com/lattice-systems/eyes-ai)

---

<div align="center">
  <strong>SPACE AI</strong><br />
  Una base visual y arquitectónica para construir una experiencia conversacional en Android.
</div>
