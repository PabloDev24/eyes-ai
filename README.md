<div align="center">

# 🌌 SPACE AI EYES
### **Futuristic Android Robotic Assistant Experience**

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Architecture](https://img.shields.io/badge/Arch-MVVM%20+%20Clean-FF4081?style=for-the-badge)](https://developer.android.com/topic/architecture)

---

**Space AI Eyes** es un asistente robótico interactivo diseñado para Android, optimizado para orientación horizontal. Ofrece una interfaz visual inmersiva con animaciones dinámicas que simulan una conversación fluida con una inteligencia artificial.

[Explorar Características](#-características) • [Arquitectura](#-arquitectura) • [Instalación](#-instalación)

</div>

## 📖 Descripción

Este proyecto explora las capacidades de **Jetpack Compose Canvas** para crear interfaces robóticas vivas. Al interactuar con el rostro del robot, se inicia un flujo local que recorre estados de escucha, pensamiento y respuesta, todo acompañado de una estética futurista basada en partículas holográficas y formas de onda dinámicas.

> [!NOTE]
> Actualmente, el proyecto implementa el **Frontend y la Lógica Local Simulada**. No realiza peticiones a APIs externas ni captura audio real, sirviendo como una base visual robusta para futuras integraciones.

---

## ✨ Características

- 🎨 **Interfaz Declarativa:** Construida al 100% con Jetpack Compose y Material 3.
- 🤖 **Rostro Interactivo:** Ojos, boca y visor animados mediante Canvas con reacciones en tiempo real.
- 🌌 **Ambiente Futurista:** Fondo dinámico con partículas holográficas y efectos visuales.
- 🌊 **Audio Visualizer:** Forma de onda animada que reacciona a los estados de la conversación.
- 📱 **Landscape Optimized:** Diseño pensado específicamente para una experiencia panorámica.
- 🏗️ **Solid Foundation:** Inyección de dependencias con Hilt y navegación con Navigation Compose.

---

## 🛠️ Stack Tecnológico

| Categoría | Tecnologías |
| :--- | :--- |
| **Core** | Kotlin `2.2.10`, Coroutines, StateFlow |
| **UI / UX** | Jetpack Compose, Material 3, Canvas API |
| **Arquitectura** | MVVM, Clean Architecture, Hilt DI |
| **Navegación** | Navigation Compose `2.9.8` |
| **Testing** | JUnit 4, Compose UI Test, Espresso |
| **Build System** | Gradle `9.4.1`, AGP `9.2.1`, KSP |

---

## 🏗️ Arquitectura

El proyecto sigue los principios de **Clean Architecture** para garantizar escalabilidad y mantenibilidad.

```mermaid
graph TD
    subgraph Presentation
        UI[Compose UI Screens] --> VM[AssistantViewModel]
    end
    
    subgraph Domain
        VM --> UC[Use Cases]
        UC --> REPO_INT[Repository Interface]
    end
    
    subgraph Data
        REPO_INT --> REPO_IMPL[AssistantRepositoryImpl]
        REPO_IMPL --> LOCAL[Local DataSource]
        REPO_IMPL -.-> REMOTE[Future Remote API]
    end
    
    style UI fill:#e1f5fe,stroke:#01579b
    style Domain fill:#f3e5f5,stroke:#4a148c
    style Data fill:#fff3e0,stroke:#e65100
```

### Capas del Proyecto
- **`presentation`**: Gestión de UI, estados (`AssistantUiState`), eventos y animaciones complejas.
- **`domain`**: Reglas de negocio puras, modelos de dominio y casos de uso.
- **`data`**: Implementación de repositorios y fuentes de datos (simuladas actualmente).
- **`di`**: Configuración de módulos Hilt para la inyección de dependencias.

---

## 🚦 Estados del Asistente

El flujo de interacción se gestiona mediante el enum `AssistantStatus`:

| Estado | Indicador Visual | Comportamiento |
| :--- | :--- | :--- |
| `Idle` | 🟢 Listo | El robot espera interacción en reposo. |
| `Listening` | 🔵 Escuchando | Activación de Waveform (3s simulados). |
| `Thinking` | 🟡 Pensando | Procesamiento de datos (2s simulados). |
| `Speaking` | 🟣 Respondiendo | Animación de voz y boca (4s simulados). |
| `Error` | 🔴 Error | Fallo de conexión o proceso con opción a reintento. |

---

## 🚀 Instalación

### Requisitos Previos
- Android Studio Ladybug o superior.
- JDK 21.
- SDK de Android 37 (API Level 37).

### Pasos
1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/lattice-systems/eyes-ai.git
   ```
2. **Importar en Android Studio:**
   Selecciona el archivo `settings.gradle.kts`.
3. **Ejecutar:**
   Selecciona un dispositivo (API 24+) y presiona `Run`.

---

## 🔒 Seguridad y Buenas Prácticas

- **Sin Secretos:** No se incluyen API Keys en el código. Se recomienda usar un backend intermediario.
- **Arquitectura Segura:** Separación clara entre datos sensibles y la UI.
- **Permisos:** La app solicita solo lo mínimo necesario para su funcionamiento simulado.

---

<div align="center">

Desarrollado con ❤️ por **Lattice Systems**  
[GitHub Profile](https://github.com/PabloDev24) • [Reportar Error](https://github.com/lattice-systems/eyes-ai/issues)

</div>
