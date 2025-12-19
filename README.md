# InvierteApp - Aplicación de Finanzas
# Desarrollada por: Benjamín Pinto, Oscar Sepulveda y Nicolas Alvarado
## Descripción
InvierteApp es una aplicación Android para gestionar inversiones en el mercado de valores. Permite a los usuarios registrarse, iniciar sesión y crear inversiones en diferentes acciones del mercado.

## Características

### 🏠 Página de Inicio
- Logo de la aplicación
- Botón "Registrarse" para nuevos usuarios
- Botón "Iniciar Sesión" para usuarios existentes

### 📝 Registro de Usuario
- Formulario con validación de campos:
  - **Correo electrónico**: Validación de formato
  - **Nombre completo**: Campo requerido
  - **Contraseña**: Mínimo 4 caracteres
  - **Saldo inicial**: Monto en dólares (debe ser mayor a 0)
- Registro automático en el backend
- Navegación directa a la pantalla de inversiones tras registro exitoso

### 🔐 Inicio de Sesión
- Ingreso con correo y contraseña
- Validación de credenciales con el backend
- Mensajes de error claros en caso de credenciales incorrectas

### 💰 Pantalla de Inversiones
- **Barra superior** muestra:
  - Título "Mis Inversiones"
  - Saldo disponible del usuario
- **Lista de inversiones** muestra para cada inversión:
  - Símbolo del stock (ej: MSFT, AAPL)
  - Dinero invertido
  - Precio actual del stock (obtenido de Alpha Vantage API)
  - Valor actual de la inversión
  - Ganancia/pérdida
- **Botón flotante (+)** para crear nueva inversión
- **Actualización automática** de precios en tiempo real

### ➕ Crear Inversión
- Diálogo modal con:
  - Campo para el símbolo del stock (ej: MSFT, AAPL, GOOGL)
  - Campo para el monto a invertir
  - Validación de saldo disponible
- Verificación automática de saldo suficiente
- Actualización del listado tras crear la inversión

## Requisitos Técnicos

### Backend
- Spring Boot en puerto 8080
- Base de datos H2
- Endpoints REST (ver BACKEND_INSTRUCTIONS.md)

### API Externa
- **Alpha Vantage**: Para obtener precios de acciones en tiempo real
- API Key incluida: `ISN7DXPTCADYUXC7`

### Android
- Mínimo SDK: 24 (Android 7.0)
- Target SDK: 36
- Jetpack Compose para la UI
- Retrofit para llamadas HTTP
- Navigation Component para navegación

## Estructura del Proyecto

```
app/src/main/java/com/example/invierteapp/
├── api/
│   ├── BackendApi.kt           # Interface para backend
│   ├── AlphaVantageApi.kt      # Interface para Alpha Vantage
│   └── RetrofitClient.kt       # Configuración de Retrofit
├── model/
│   ├── Usuario.kt              # Modelo de usuario
│   ├── Inversion.kt            # Modelo de inversión
│   └── AlphaVantageResponse.kt # Respuesta de Alpha Vantage
├── repository/
│   └── InvierteRepository.kt   # Lógica de negocio
├── viewmodel/
│   └── InvierteViewModel.kt    # ViewModel con estados
├── ui/
│   ├── screens/
│   │   ├── HomeScreen.kt       # Pantalla de inicio
│   │   ├── RegisterScreen.kt   # Pantalla de registro
│   │   ├── LoginScreen.kt      # Pantalla de login
│   │   └── InversionesScreen.kt# Pantalla de inversiones
│   └── theme/                  # Tema de la app
├── navigation/
│   └── Screen.kt               # Rutas de navegación
└── MainActivity.kt             # Activity principal
```

## Configuración

### 1. Backend
Sigue las instrucciones en `BACKEND_INSTRUCTIONS.md` para configurar el backend de Spring Boot.

### 2. Emulador Android
- El emulador usa `10.0.2.2` para conectarse a `localhost` de tu máquina
- Asegúrate de que el backend esté corriendo en `http://localhost:8080`

### 3. Dispositivo Físico
Si usas un dispositivo físico, actualiza la URL del backend en:
```kotlin
// api/RetrofitClient.kt
private const val BACKEND_BASE_URL = "http://TU_IP_LOCAL:8080/"
```

## Uso de la Aplicación

### Primer Uso
1. Abre la aplicación
2. Presiona "Registrarse"
3. Completa el formulario con tus datos
4. Ingresa un saldo inicial (ej: 10000)
5. Presiona "Registrarse"

### Crear una Inversión
1. En la pantalla de inversiones, presiona el botón (+)
2. Ingresa el símbolo del stock (ej: MSFT, AAPL, GOOGL, IBM)
3. Ingresa el monto a invertir
4. Presiona "Crear Inversión"
5. La inversión aparecerá en la lista con su precio actualizado

### Símbolos de Stock Comunes
- **MSFT**: Microsoft
- **AAPL**: Apple
- **GOOGL**: Google
- **AMZN**: Amazon
- **TSLA**: Tesla
- **IBM**: IBM
- **META**: Meta (Facebook)
- **NVDA**: NVIDIA

## Validaciones Implementadas

### Registro
- ✅ Correo debe ser válido
- ✅ Nombre no puede estar vacío
- ✅ Contraseña mínimo 4 caracteres
- ✅ Saldo inicial debe ser mayor a 0
- ✅ Correo no puede estar duplicado

### Login
- ✅ Ambos campos requeridos
- ✅ Credenciales verificadas en backend

### Crear Inversión
- ✅ Símbolo del stock requerido
- ✅ Monto debe ser mayor a 0
- ✅ Usuario debe tener saldo suficiente

## Características Técnicas

### Arquitectura
- **MVVM** (Model-View-ViewModel)
- **Repository Pattern** para acceso a datos
- **StateFlow** para gestión de estados
- **Coroutines** para operaciones asíncronas

### Seguridad
- Permisos de Internet en AndroidManifest
- Tráfico HTTP permitido para desarrollo local
- Validación en cliente y servidor

### UI/UX
- Material Design 3
- Compose UI moderna y reactiva
- Indicadores de carga
- Mensajes de error claros
- Validación en tiempo real

## Troubleshooting

### Error de conexión al backend
- Verifica que el backend esté corriendo en puerto 8080
- Si usas emulador, usa `10.0.2.2` en lugar de `localhost`
- Si usas dispositivo físico, usa la IP local de tu máquina

### Precios de stock no cargan
- Verifica tu conexión a Internet
- La API de Alpha Vantage tiene límite de 5 llamadas por minuto
- Algunos símbolos pueden no estar disponibles

### Error al crear inversión
- Verifica que tengas saldo suficiente
- El símbolo del stock debe ser válido
- El backend debe estar funcionando correctamente

## Notas de Desarrollo

- Este es un proyecto educativo
- En producción, implementar:
  - Encriptación de contraseñas
  - Autenticación JWT
  - Manejo de tokens de sesión
  - Caché de precios de stocks
  - Persistencia de sesión

## Licencia
Proyecto educativo - InvierteApp 2024

