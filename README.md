# SDK Bancario Seguro & App de Demostración Android

SDK nativo modular en Kotlin para soluciones financieras en Android, acompañado de una aplicación de demostración (`:sample-app`). Diseñado bajo estrictos estándares de seguridad bancaria, aislamiento de sesión, criptografía mediante `AndroidKeyStore` y arquitectura sin dependencias de terceros inyectadas.

---

## 🏗️ Arquitectura Modular

El proyecto está estructurado en 4 subproyectos Gradle independientes:

```mermaid
graph TD
    App[":sample-app (Demo App)"] --> Auth[":sdk-auth (Autenticación & Lockout)"]
    App --> Account[":sdk-account (Saldo & Movimientos)"]
    App --> Core[":sdk-core (Criptografía & SessionManager)"]
    Auth --> Core
    Account --> Core
```

- **`:sdk-core`**: Contratos públicos, modelos de dominio (`AccountBalance`, `Transaction`, `UserSession`), `SessionManager`, `SessionGuard`, `KeyStoreCrypto` (AES-256-GCM), `PasswordHasher` (PBKDF2WithHmacSHA256) y utilidades monetarias (`MoneyUtils`).
- **`:sdk-auth`**: Autenticación simulada, `LockoutManager` cifrado con umbral de 5 intentos, `InactivityTimerManager` (timeout 5 min) y pantalla Compose `LoginScreen`.
- **`:sdk-account`**: `DelimitedTransactionParser`, `AccountServiceImpl` con ordenamiento (ISO 8601 DESC -> ID DESC) y truncado estricto a 50 items, y pantalla Compose `AccountScreen`.
- **`:sample-app`**: Aplicación de demostración con AndroidX `SplashScreen`, navegación reactiva y `allowBackup="false"`.

---

## 🛡️ Pilares de Seguridad

1. **Inyección de Dependencias Manual en el SDK**:
   - Componentes internos encapsulados con visibilidad `internal` y `explicitApi()`. Evita colisiones de Dagger/Hilt/Koin con la aplicación anfitriona.
2. **Criptografía Directa con `AndroidKeyStore`**:
   - Encriptación simétrica AES-256-GCM directamente respaldada por el hardware KeyStore del dispositivo (`AndroidKeyStore`). *Se prohíbe el uso de `EncryptedSharedPreferences` debido a fallos de corrupción conocidos.*
3. **Hashing de Credenciales con PBKDF2**:
   - `PBKDF2WithHmacSHA256` con salt aleatorio de 16 bytes y un mínimo de 10,000 iteraciones.
4. **Protección de Sesión & Prevención de Fugas (Session Leak Prevention)**:
   - Estado de sesión atado a la tupla `(userId, sessionId)`.
   - Componente `SessionGuard` para filtrado y descarte automático de respuestas cruzadas en vuelo (cross-session response discarding).
   - Invalidation de Jobs y borrado inmediato de cachés ante logout o expiración.
5. **Bloqueo de Cuenta por Intentos Fallidos**:
   - Contadores de intentos fallidos cifrados y persistidos en `LockoutManager`. Bloqueo temporal automático al alcanzar 5 intentos.
6. **Temporizador de Inactividad (5 Minutos)**:
   - `InactivityTimerManager` reinicia el conteo ante interacción del usuario y cierra la sesión automáticamente a los 5 minutos de inactividad.
7. **Protección Visual `FLAG_SECURE` & Manifest Hardening**:
   - Vistas sensibles Compose configuradas con `FLAG_SECURE` para impedir capturas de pantalla o previews en la vista de aplicaciones recientes.
   - Manifest configurado con `android:allowBackup="false"` para prevenir extracción de datos vía ADB.
8. **Precisión Financiera en Centavos (`Long`)**:
   - Saldos y montos procesados estrictamente en centavos (`Long`) para evitar errores de redondeo de punto flotante IEEE 754.

---

## 📊 Esquema de Datos Delimitado

El parser seguro `DelimitedTransactionParser` procesa datos de transacciones en formato delimitado:

```text
id|dateIso|description|amountInCents|currency|type
tx_001|2025-01-15T10:30:00Z|Compra Supermercado|1550|USD|CHARGE
tx_002|2025-01-15T11:00:00Z|Depósito Nomina|500000|USD|CREDIT
```

### Reglas de Negocio en Movimientos:
- **Ordenamiento Estricto**: `dateIso` Descendente $\rightarrow$ `id` Descendente.
- **Truncado**: Límite máximo e inmutable de **50 items**.

---

## 👤 Usuarios de Prueba (Mock Credentials)

| Usuario (`username`) | Contraseña (`password`) | ID de Usuario (`userId`) | Moneda & Saldo Simulado |
| :--- | :--- | :--- | :--- |
| `user123` | `SecurePass123!` | `usr_user123` | `$15,432.50 USD` (65 movimientos, truncado a 50) |
| `user456` | `SecurePass456!` | `usr_user456` | `€8,250.75 EUR` (30 movimientos en euros) |

---

## 🚀 Comandos de Compilación y Pruebas

### 🛠️ Compilación general:
```bash
./gradlew assembleDebug
```

### 🧪 Ejecución de Pruebas Unitarias:
```bash
./gradlew test
```

### 📱 Ejecución de Pruebas Instrumentadas (UI):
```bash
./gradlew connectedAndroidTest
```

### 🔍 Inspección de Calidad (Lint):
```bash
./gradlew lintDebug
```
