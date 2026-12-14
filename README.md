# CIM UC - Gestión de Solicitudes y Proyectos I+D

## 1. Nombre del Proyecto
Aplicación Móvil **CIM UC** (Centro de Innovación en Madera UC) integrada con Microservicio REST en Spring Boot y API Externa.

## 2. Integrantes
* Rainer Gómez
* Yerone Silva
* Sección: DSY1105-009V

## 3. Funcionalidades
* **Catálogo y Detalle de Proyectos I+D:** Navegación completa en Jetpack Compose con estado reactivo bajo arquitectura MVVM (`CimUcViewModel`).
* **Gestión CRUD en Tiempo Real:** Creación (`POST`), listado (`GET`), aprobación (`PUT`) y eliminación (`DELETE`) de solicitudes técnicas conectadas a base de datos H2 en Spring Boot.
* **Consumo de API Externa:** Consulta en vivo del valor diario de la UF desde `mindicador.cl` mediante Retrofit sin interferir con el microservicio propio.
* **Pruebas Unitarias:** Suite automatizada con JUnit y Coroutines Test sobre `CimUcViewModel` y `SolicitudesRepository` (>80% de cobertura lógica).

## 4. Endpoints Utilizados
* **API Externa (Mindicador.cl):**
  * `GET [https://mindicador.cl/api](https://mindicador.cl/api)` — Obtiene el valor diario de la UF en CLP.
* **Microservicio Propio (`solicitudes-service` - Spring Boot Puerto 8080):**
  * `GET /api/solicitudes` — Lista todas las solicitudes registradas en BD.
  * `POST /api/solicitudes` — Crea una nueva solicitud.
  * `PUT /api/solicitudes/{id}` — Actualiza el estado de una solicitud a "Aprobada".
  * `DELETE /api/solicitudes/{id}` — Elimina una solicitud por su ID.

## 5. Pasos para Ejecutar
1. **Levantar Microservicio Spring Boot:** Entrar a `solicitudes-service` y ejecutar `./mvnw spring-boot:run` (puerto `8080`, consola H2 en `/h2-console`).
2. **Conectar puente de red con Emulador Android:** Ejecutar `adb reverse tcp:8080 tcp:8080`.
3. **Ejecutar App Android:** Abrir `AppEvaluacion` en Android Studio y presionar **Run (`app`)** o instalar `entregables_apk/app-release.apk`.

## 6. Captura del APK Firmado, Keystore (.jks) y Trello
* **APK Firmado:** `entregables_apk/app-release.apk`
* **Keystore (.jks):** `entregables_apk/cimuc-release.jks` (Alias: `app_key`)
* **Tablero Trello:**(https://trello.com/invite/b/6b11f88b5aafe3ca7376d613/ATTI84747d00180962064e3319c93e25fa2fCC508355/proyecto-cim-uc-dsy1105)

![Evidencia APK y JKS](evidencias/apk_jks.png)
![Evidencia Trello](evidencias/trello.png)
