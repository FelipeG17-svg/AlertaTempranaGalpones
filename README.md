# Alerta Temprana de Galpones

Aplicación móvil Android para monitorear temperatura y humedad en galpones avícolas, con alertas tempranas ante altas temperaturas. Consume un microservicio propio (Spring Boot) y una API externa de clima.

**Asignatura:** Desarrollo de Aplicaciones Móviles (DSY1105) · Duoc UC, sede Melipilla
**Evaluación:** Parcial 4 – Encargo (integración con microservicios y API externa)
**Docente:** Fernando Sepúlveda

## 1. Nombre del proyecto
Alerta Temprana de Galpones

## 2. Integrantes
- Felipe Garrido · Sección 001D (trabajo individual, autorizado por el docente)

## 3. Funcionalidades
- Inicio de sesión con formulario validado.
- Lista de galpones con temperatura, humedad y estado (Normal, Advertencia, Crítico).
- **CRUD de galpones contra el microservicio:** listar, crear, editar y borrar, con confirmación al borrar.
- Detalle del galpón con alertas e historial de mediciones.
- Registro de acciones realizadas sobre cada alerta.
- **Clima exterior de Melipilla** (API externa) en la lista.
- Notificación y vibración ante galpones críticos.
- Room como copia local: si el servidor no responde, la app muestra los últimos datos guardados.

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
| GET | `/api/galpones` | Lista los galpones |
| GET | `/api/galpones/{id}` | Obtiene un galpón (404 si no existe) |
| POST | `/api/galpones` | Crea un galpón (valida campos, 400 si es inválido) |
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
2. **Backend:** abrir `AlertaTempranaGalpones-Backend` en IntelliJ IDEA (Java 21) y ejecutar `GalponesApplication`. Debe verse `Started GalponesApplication` en el puerto 8081. Al iniciar carga datos de ejemplo.
3. **App:** abrir `AlertaTempranaGalpones` en Android Studio, esperar la sincronización de Gradle y ejecutar en un emulador (usa `10.0.2.2:8081` para llegar al backend).
4. Al abrir la app, aceptar el permiso de **red local** (Android 17) y el de notificaciones.
5. Ingresar con un correo válido (ej. `prueba@duocuc.cl`) y una contraseña de 6 o más caracteres.

Pruebas unitarias: clic derecho en `app/src/test` → *Run Tests* (JUnit y MockK, 42 pruebas; cobertura de ViewModel y Repository sobre el 80 %).

## 6. APK firmado y llave
- APK firmado (release): `app-release.apk`, entregado en el AVA.
- Llave: `galpones.jks`, entregada en el AVA (no se sube al repositorio por seguridad).

![APK firmado y llave](capturas/apk-firmado.png)

## Tecnologías
Kotlin · Jetpack Compose · Material 3 · Navigation Compose · MVVM · Room + KSP · Retrofit + Gson · Coroutines y Flow · JUnit + MockK · Spring Boot (Java 21, JPA, H2)

## Gestión del proyecto
- Trello: https://trello.com/b/T6NgF98f/alerta-temprana-galpones
- Ramas: `main` (estable) y `develop` (trabajo diario), integradas con Pull Requests.
- Commits descriptivos con prefijos (feat, test, chore, docs).