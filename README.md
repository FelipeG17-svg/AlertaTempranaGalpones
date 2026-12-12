# Alerta Temprana de Galpones

Aplicación móvil Android para monitorear temperatura y humedad en galpones avícolas, con alertas tempranas ante altas temperaturas. Consume un microservicio propio (Spring Boot) con usuarios y roles, y una API externa de clima.

**Asignatura:** Desarrollo de Aplicaciones Móviles (DSY1105) · Duoc UC, sede Melipilla
**Evaluación:** Evaluación Final Transversal (EFT) – Encargo
**Docente:** Fernando Sepúlveda

## 1. Nombre del proyecto
Alerta Temprana de Galpones

## 2. Integrante
- Felipe Garrido · Sección 001D (trabajo individual, autorizado por el docente)

## 3. Funcionalidades
- **Inicio de sesión real** contra el microservicio, con validación por campo y mensajes de error. La sesión queda guardada en el dispositivo.
- **Registro de usuarios** (nombre, correo, contraseña y repetición), con validación por campo e ícono de error. Toda cuenta nueva entra como Operario.
- **Recuperación de contraseña:** el servidor entrega una contraseña temporal para el correo indicado.
- **Perfil:** muestra correo, rol y privilegios; permite cambiar el nombre y la contraseña, y cerrar sesión.
- **4 roles con privilegios diferenciados** (ver tabla más abajo).
- **CRUD de galpones** contra el microservicio: listar, crear, editar y borrar (con confirmación).
- Detalle del galpón con alertas e historial de mediciones.
- Registro de acciones realizadas sobre cada alerta.
- **Recurso nativo 1 – Cámara:** foto del galpón, guardada en el almacenamiento interno de la app.
- **Recurso nativo 2 – Notificaciones y vibración** ante galpones en estado crítico.
- **Clima exterior de Melipilla** (API externa) en la lista.
- **Persistencia local:** Room guarda una copia de los galpones; si el servidor no responde, se muestran los últimos datos guardados. La sesión se guarda en preferencias y las fotos en archivos internos.
- Navegación jerárquica con transiciones y animaciones (mensajes de error, carga, aparición de la foto).

### Roles y privilegios
| Rol | Editar galpones (crear, editar, borrar) | Registrar acciones y tomar fotos | Gestionar usuarios |
|---|---|---|---|
| Administrador | Sí | Sí | Sí |
| Supervisor | Sí | Sí | No |
| Operario | No | Sí | No |
| Veterinario | No | No | No |

Los roles se modelan con una clase abstracta `Rol` y cuatro subclases (herencia y polimorfismo). La interfaz muestra u oculta botones según el rol.

### Estados de un galpón
| Estado | Temperatura |
|---|---|
| Normal | menos de 28 °C |
| Advertencia | 28 °C o más, menos de 32 °C |
| Crítico | 32 °C o más |

## 4. Endpoints utilizados

### Microservicio propio (Spring Boot, puerto 8081)
Repositorio: https://github.com/FelipeG17-svg/AlertaTempranaGalpones-Backend

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/auth/registro` | Registra un usuario (201; 409 si el correo ya existe) |
| POST | `/api/auth/login` | Inicia sesión (200; 401 si las credenciales son incorrectas) |
| POST | `/api/auth/recuperar` | Entrega una contraseña temporal (404 si no existe el correo) |
| GET | `/api/usuarios/{id}` | Obtiene un usuario |
| PUT | `/api/usuarios/{id}` | Actualiza nombre y, opcionalmente, contraseña |
| GET | `/api/usuarios` | Lista usuarios (solo Administrador) |
| PUT | `/api/usuarios/{id}/rol?rol=X` | Cambia el rol de un usuario (solo Administrador) |
| GET | `/api/galpones` | Lista los galpones |
| GET | `/api/galpones/{id}` | Obtiene un galpón (404 si no existe) |
| POST | `/api/galpones` | Crea un galpón (400 si los datos son inválidos) |
| PUT | `/api/galpones/{id}` | Actualiza un galpón |
| DELETE | `/api/galpones/{id}` | Borra un galpón (204) |
| GET | `/api/galpones/{id}/mediciones` | Historial de mediciones |
| POST | `/api/galpones/{id}/mediciones` | Registra una medición y actualiza el galpón |

### API externa (Open-Meteo, sin clave)
| Método | Endpoint | Uso |
|---|---|---|
| GET | `https://api.open-meteo.com/v1/forecast?latitude=-33.6833&longitude=-71.2167&current=temperature_2m,relative_humidity_2m` | Clima actual de Melipilla |

## 5. Pasos para ejecutar
1. Clonar los dos repositorios (app y backend).
2. **Backend:** abrir `AlertaTempranaGalpones-Backend` en IntelliJ IDEA (Java 21) y ejecutar `GalponesApplication`. Debe verse `Started GalponesApplication` en el puerto 8081. Al iniciar carga galpones y usuarios de ejemplo. Para volver a los datos originales, detener el backend, borrar la carpeta `data` y ejecutarlo de nuevo.
3. **App:** abrir `AlertaTempranaGalpones` en Android Studio, esperar la sincronización de Gradle y ejecutar en un emulador (usa `10.0.2.2:8081` para llegar al backend). También se puede instalar el APK de `app/release/app-release.apk` arrastrándolo al emulador.
4. Al abrir la app, aceptar el permiso de **red local** y el de notificaciones.
5. Ingresar con una cuenta de ejemplo o crear una desde "Crear una cuenta".

### Cuentas de ejemplo
| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@galpones.cl` | `Admin123` |
| Supervisor | `supervisor@galpones.cl` | `Super123` |
| Operario | `operario@galpones.cl` | `Opera123` |
| Veterinario | `vet@galpones.cl` | `Vet12345` |

## 6. Pruebas unitarias
Clic derecho en `app/src/test` → *Run Tests* (JUnit, MockK y coroutines-test). Hay **118 pruebas** y todas pasan.

Cobertura medida con *Run with Coverage* en la lógica de la aplicación:

| Módulo | Métodos | Líneas |
|---|---|---|
| `viewmodel` | 87 % | 89 % |
| `data.repository` | 85 % | 96 % |
| `data.model` | 100 % | 98 % |
| `util.Validaciones` | 100 % | 100 % |

Las pantallas de Compose, la navegación y `MainActivity` no se miden con pruebas unitarias, por lo que el total del proyecto es menor.

![Pruebas unitarias](capturas/tests.png)
![Cobertura](capturas/cobertura.png)

## 7. APK firmado y llave
- APK firmado (release): [`app/release/app-release.apk`](app/release/app-release.apk)
- Llave (keystore): [`app/galpones-eft.jks`](app/galpones-eft.jks), alias `galpones`.
- Configuración de la firma: [`keystore.properties`](keystore.properties) en la raíz y el bloque `signingConfigs` de [`app/build.gradle.kts`](app/build.gradle.kts).
- Para generarlo de nuevo: *Build → Generate Signed App Bundle / APK → APK → Choose existing…* con la llave anterior, variante `release`.
- La llave es exclusiva de este proyecto académico y se deja en el repositorio porque la pauta lo exige. En un proyecto real iría fuera del control de versiones.

## 8. Código fuente
- App Android: https://github.com/FelipeG17-svg/AlertaTempranaGalpones
- Microservicio Spring Boot: https://github.com/FelipeG17-svg/AlertaTempranaGalpones-Backend

## Tecnologías
Kotlin · Jetpack Compose · Material 3 · Navigation Compose · MVVM · Room + KSP · Retrofit + Gson · Coroutines y Flow · FileProvider · JUnit + MockK · Spring Boot (Java 21, JPA, H2, Bean Validation, BCrypt)

## Limitaciones conocidas
- No hay tokens (JWT): los endpoints de administración confían en el encabezado `X-Usuario-Id`, y los privilegios de cada rol se aplican en la interfaz de la app. Como mejora, se validaría el rol en el servidor con JWT y se usaría HTTPS.
- La comunicación usa HTTP, solo para desarrollo en el emulador.

## Gestión del proyecto
- Trello: https://trello.com/b/T6NgF98f/alerta-temprana-galpones
- Historial de commits: https://github.com/FelipeG17-svg/AlertaTempranaGalpones/commits/main
- Pull Requests: https://github.com/FelipeG17-svg/AlertaTempranaGalpones/pulls?q=is%3Apr
- Ramas: `main` (estable) y `develop` (trabajo diario), integradas con Pull Requests.
- Commits descriptivos con prefijos (feat, test, chore, docs).
