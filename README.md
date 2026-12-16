# Activa Corp

**Activa Corp** es una aplicación móvil nativa para Android diseñada para detectar, organizar y dar seguimiento a oportunidades de activación corporativa (ferias, jornadas de beneficios y actividades municipales) desde un solo lugar. Provee una plataforma centralizada con **persistencia local**, que funciona sin conexión, para que ejecutivos comerciales, supervisores y equipos de marketing gestionen organizaciones, eventos y el embudo comercial.

## 🚀 Características Principales

* **Autenticación, Roles y Sesión Persistente:** Registro e inicio de sesión con persistencia local mediante **Preferences DataStore** (`SessionDataStore`). Asignación automática de roles (`Ejecutivo`, `Supervisor`, `Marketing`) según el dominio del correo electrónico, habilitando dinámicamente las pestañas correspondientes en la pantalla de Cuenta.

* **Dashboard de Gestión:** Panel analítico con contadores en tiempo real (oportunidades pendientes, de prioridad alta y confirmadas), alertas de oportunidades que requieren atención y asignaciones del usuario.

* **Gestión de Organizaciones y Contactos (CRUD):** Administración de entidades por tipo, rubro, comuna y sitio web, vinculadas a sus eventos y contactos comerciales (cargo, área, correo, teléfono, estado y observaciones).

* **Gestión de Eventos y Eventos Remotos (CRUD + API):** Planificación local de eventos (fechas, horarios, aforo, costos referenciales y requisitos) con búsqueda por nombre, además de consulta de eventos publicados desde una API externa (**Cloud Firestore REST**) mediante **Retrofit**.

* **Escáner QR Integrado:** Registro rápido de eventos escaneando códigos QR en formato JSON utilizando **CameraX** y **Google ML Kit**.

* **Oportunidades, Seguimiento e Historial:** Control del embudo comercial desde la detección hasta la confirmación o descarte, registro de acciones comerciales con próximos pasos, notificaciones locales al seguir una oportunidad y bitácora de actividad filtrable por tipo.

* **Datos Pre-cargados (Seeders):** La base de datos se inicializa con un catálogo completo de regiones, comunas, usuarios, organizaciones, contactos, eventos, oportunidades, seguimientos y resultados de prueba para uso inmediato.

## 🛠️ Tecnologías Utilizadas

* **Lenguaje:** [Kotlin](https://kotlinlang.org/)

* **Interfaz de Usuario:** [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material Design 3)

* **Arquitectura:** MVVM (Model-View-ViewModel) + Patrón Repositorio + Inyección de dependencias manual (`AppContainer`)

* **Persistencia Local:** [Room](https://developer.android.com/training/data-storage/room) (SQLite, versión 7, 10 tablas relacionales) y [Preferences DataStore](https://developer.android.com/topic/libraries/architecture/datastore)

* **Consumo de API:** [Retrofit](https://square.github.io/retrofit/) + Gson (conectado a Cloud Firestore REST)

* **Asincronía y Reactividad:** Corrutinas de Kotlin y flujos de estado (`StateFlow`, `Flow`)

* **Navegación:** Navigation Compose (único `NavHost` con resolución de pestañas por rol)

* **Cámara y Visión:** [CameraX](https://developer.android.com/training/camerax) y [Google ML Kit Barcode Scanning](https://developers.google.com/ml-kit/vision/barcode-scanning)

* **Testing:** JUnit 5, MockK, Kotlinx Coroutines Test y Compose UI Test

## 🏗️ Arquitectura y Estructura del Proyecto

El proyecto prioriza la **persistencia local**: todas las operaciones principales funcionan sin conexión sobre Room, y la red se utiliza únicamente para consultar eventos remotos.

```text
com.example.activacorp
│
├── data/
│   ├── local/
│   │   ├── dao/                  # DAOs de Room
│   │   ├── entity/               # Entidades (10 tablas relacionales)
│   │   ├── seed/                 # Datos ficticios de precarga inicial
│   │   ├── AppDatabase.kt        # Configuración de Room (v7)
│   │   ├── AppContainer.kt       # Contenedor manual de dependencias
│   │   └── SessionDataStore.kt   # Persistencia de sesión con DataStore
│   ├── remote/                   # ApiService y RetroFitInstance (Retrofit)
│   └── repository/
│       ├── *Repository.kt        # Interfaces de repositorio
│       └── offlineRepositories/  # Implementaciones locales sobre Room
├── model/
│   ├── enums/                    # Roles, estados de oportunidad y tipos de acción
│   └── uiStates/                 # Data classes de estado para cada pantalla
├── navigation/                   # AppNavigation (NavHost y rutas)
├── ui/
│   ├── screen/                   # Pantallas principales (listados, formularios, detalle)
│   │   └── tab/                  # Pestañas dinámicas de la pantalla Cuenta
│   └── theme/                    # Paleta de colores, tipografía y formas (Material 3)
├── utils/                        # Gestión de permisos de cámara y analizador de QR
└── viewmodel/                    # ViewModels con lógica de negocio y StateFlow
```

El flujo de datos de cada pantalla es:

```text
Pantalla (Compose) ➔ ViewModel ➔ Repositorio (interfaz) ➔ DAO ➔ Room
                                                       └➔ ApiService ➔ API externa
```

Los ViewModels reciben sus repositorios por constructor desde `AppNavigation`, lo que desacopla la lógica de la fuente de datos y permite probarlos con repositorios simulados (MockK).

### Modelo de Datos y Flujo Comercial

La base de datos `app_database` (v7) relaciona **Regiones, Comunas, Organizaciones, Contactos, Eventos, Oportunidades, Seguimientos, Resultados, Usuarios e Historial**.

```mermaid
erDiagram
    REGION ||--o{ COMUNA : tiene
    COMUNA ||--o{ ORGANIZACION : ubica
    COMUNA ||--o{ EVENTO : ubica
    ORGANIZACION ||--o{ EVENTO : organiza
    ORGANIZACION ||--o{ CONTACTO : tiene
    EVENTO ||--o{ OPORTUNIDAD : origina
    OPORTUNIDAD ||--o{ SEGUIMIENTO : registra
    USUARIO ||--o{ SEGUIMIENTO : realiza
    RESULTADO ||--o{ SEGUIMIENTO : "se asocia a"
    USUARIO ||--o{ HISTORIAL : genera
```

El ciclo de vida de cada **Oportunidad** sigue el flujo:
`Evento identificado` ➔ `Contacto pendiente` ➔ `Contacto realizado` ➔ `Propuesta enviada` ➔ `En espera de respuesta` ➔ `Participación confirmada` *(o `Oportunidad descartada`)*.

## 🌐 Consumo de API

La aplicación consume una **API externa** con Retrofit para listar eventos publicados:

* **Definición:** `ApiService` declara el endpoint (`GET eventos`) y `RetroFitInstance` configura la URL base y el conversor Gson.

* **Respuesta:** **Cloud Firestore REST** entrega cada documento con sus campos tipados (`stringValue`, `integerValue`). `EventoPostViewModel` transforma esa respuesta en objetos `EventoPost`.

* **Asincronía:** La llamada es una función `suspend` ejecutada en `viewModelScope`, por lo que no bloquea el hilo principal.

<!-- Agrega aquí la sección del microservicio Spring Boot: enlace al repositorio, cómo levantarlo, URL base configurada en la app y tabla de endpoints. -->

## 📷 Formato del Código QR

Para registrar un evento mediante el escáner, el código QR debe contener una estructura **JSON** como la siguiente (los campos omitidos toman valores por defecto; `comuna` y `organizacion` deben corresponder a IDs válidos en la base local):

```json
{
  "nombre": "Feria de Bienestar 2026",
  "tipo": "Feria empresarial",
  "fechaInicio": "10/12/2026",
  "fechaTermino": "11/12/2026",
  "horario": "10:00 - 18:00",
  "direccion": "Av. Ejemplo 123",
  "comuna": 1,
  "organizacion": 1,
  "cantAsistentes": 500,
  "requisitos": "Inscripción previa",
  "costosReferenciales": 150000,
  "observaciones": "Evento de prueba"
}
```

## ⚙️ Instalación y Uso

### Requisitos Previos

* **Android Studio:** Narwhal o superior (compatible con AGP `8.11` y Gradle `8.13`).

* **JDK:** 17 o superior.

* **Android SDK:** `compileSdk 36` · `minSdk 24` (Android 7.0 o superior).

* **Dispositivo o Emulador:** Con cámara habilitada para probar el escáner QR y conexión a internet para sincronizar Gradle y consultar eventos remotos.

### Pasos para Compilar y Ejecutar

1. Clona el repositorio:

   ```bash
   git clone https://github.com/Luka-Duoc/ActivaCorp.git
   ```

2. Abre el proyecto en **Android Studio** y espera a que Gradle descargue las dependencias.

3. Selecciona tu emulador o dispositivo físico y presiona **Run** (`Shift + F10`).

4. En la pantalla de inicio, selecciona **"Crea tu cuenta gratuita"** y regístrate con uno de los dominios permitidos.

### Roles y Dominios de Prueba

El sistema valida el dominio del correo durante el registro para asignar el rol y las pestañas visibles en **Cuenta**:

| Rol | Dominios Permitidos | Pestañas Habilitadas |
| ----- | ----- | ----- |
| **Ejecutivo Comercial** | `@ejecutivo.cl`, `@comercial.cl` | Cuenta, Eventos, Oportunidades, Organizaciones, Contacto |
| **Supervisor Comercial** | `@supervisor.cl` | Cuenta, Oportunidades, Ejecutivos, Contacto, Historial |
| **Marketing y Comunicaciones** | `@marketing.cl` | Cuenta, Eventos, Oportunidades |

*(Ejemplo: `ana@ejecutivo.cl` o `luis@supervisor.cl`. Cualquier otro dominio será rechazado en el registro).*

### Permisos de la Aplicación

* `CAMERA`: Lectura de códigos QR para ingreso rápido de eventos (opcional en el dispositivo).

* `INTERNET`: Consulta de eventos remotos desde Cloud Firestore REST.

* `POST_NOTIFICATIONS`: Alertas locales al hacer seguimiento a una oportunidad (Android 13+).

## 🧪 Pruebas

* **Pruebas Unitarias** (`app/src/test` — ViewModels, repositorios offline y Retrofit con JUnit 5 y MockK):

  ```bash
  ./gradlew testDebugUnitTest
  ```

* **Pruebas Instrumentadas** (`app/src/androidTest` — Flujos de login y registro con Compose UI Test; requiere dispositivo/emulador activo):

  ```bash
  ./gradlew connectedDebugAndroidTest
  ```

## ℹ️ Información Extra

* **Base de datos:** Room usa `fallbackToDestructiveMigration()`, por lo que al subir la versión del esquema se borran los datos locales y se vuelven a cargar los de ejemplo.

* **Fechas:** Se almacenan como texto en formato `dd/MM/yyyy`.

* **Datos de prueba:** Todos son ficticios; no se usan RUT, correos, teléfonos ni nombres reales.

## 👥 Equipo de Desarrollo

* **Lucas Ortiz**

* **Ignacio Battistoni**

**Asignatura:** Desarrollo de Aplicaciones Móviles (`DSY1105`) · Sección `007D`

**Docente:** Vicente Julio Zapata Valenzuela
