# Ale y Leo — Catálogo y Pedidos de Artesanías

Sistema compuesto por un **backend de microservicios** (Spring Boot) y una **aplicación Android nativa** (Kotlin + Jetpack Compose) para la gestión de catálogo, pedidos y usuarios de **Ale y Leo SpA**.

**Asignatura:** DSY1105 — Aplicaciones Móviles · Duoc UC (SEC008V)
**Integrantes:** Alejandra Corona Garin · Leonardo Corona Garin

---

## Contenido del repositorio

| Carpeta | Descripción |
|---|---|
| `AleYLeo back/AleYLeo/` | Backend: 6 proyectos Maven (Eureka, API Gateway y 4 microservicios) |
| `AleYLeo app movil/AleYLeo/` | Aplicación Android (Kotlin, Compose, Room, Retrofit) |

---

## Arquitectura

```
        App Android (Retrofit + JWT)
                  │  http://10.0.2.2:8090
                  ▼
            api-gateway :8090
                  │            ▲
                  │            │ registro
                  ├────────────┴──── eureka-server :9090
                  │
                  ├── /auth/**       → ms-auth       :8083 → MySQL AleYLeo_auth_db
                  ├── /catalogo/**   → ms-catalogo   :8081 → MySQL AleYLeo_catalogo_db
                  ├── /pedidos/**    → ms-pedidos    :8082 → MySQL AleYLeo_pedidos_db
                  └── /auditoria/**  → ms-auditoria  :8084 → MySQL AleYLeo_auditoria_db
```

- **Eureka Server**: registro y descubrimiento de servicios.
- **API Gateway (Spring Cloud Gateway)**: punto de entrada único; enruta por prefijo y balancea con `lb://`.
- **ms-auth**: registro, login y administración de usuarios. Emite el token **JWT**.
- **ms-catalogo**: productos, categorías, imágenes, búsqueda y consulta por código QR.
- **ms-pedidos**: solicitudes de pedido y cambio de estado.
- **ms-auditoria**: bitácora de las acciones realizadas en el sistema.
- **MySQL 8**: una base de datos por microservicio (se crean automáticamente).

---

## Requisitos

| Herramienta | Versión |
|---|---|
| JDK | 17 |
| MySQL | 8.x en el puerto **3308** |
| Android Studio | Ladybug o superior |
| Android SDK | 35 (minSdk 26) |

> MySQL debe escuchar en `localhost:3308` con usuario `root` y contraseña vacía, tal como está configurado en los `application.properties` de cada microservicio.

---

## Cómo ejecutar el backend

Abrir una terminal por cada módulo, en este orden:

```powershell
# 1) Servidor de descubrimiento
cd "AleYLeo back\AleYLeo\eureka-server"
.\mvnw.cmd spring-boot:run

# 2) Microservicios (el orden entre ellos no importa)
cd "AleYLeo back\AleYLeo\ms-auth"
.\mvnw.cmd spring-boot:run

cd "AleYLeo back\AleYLeo\ms-catalogo"
.\mvnw.cmd spring-boot:run

cd "AleYLeo back\AleYLeo\ms-pedidos"
.\mvnw.cmd spring-boot:run

cd "AleYLeo back\AleYLeo\ms-auditoria"
.\mvnw.cmd spring-boot:run

# 3) Puerta de enlace (último)
cd "AleYLeo back\AleYLeo\api-gateway"
.\mvnw.cmd spring-boot:run
```

Verificar el registro en `http://localhost:9090` y la documentación interactiva en:

- Swagger UI: `http://localhost:8090/swagger-ui/index.html`

---

## Endpoints principales (a través del gateway)

### Autenticación y usuarios — `ms-auth`

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/auth/api/usuarios/login` | Inicio de sesión (devuelve JWT) |
| POST | `/auth/api/usuarios/registro` | Registro de cliente |
| GET | `/auth/api/usuarios` | Listar usuarios (admin) |
| PUT | `/auth/api/usuarios/{id}` | Actualizar usuario |
| PUT | `/auth/api/usuarios/{id}/estado` | Activar / desactivar |
| DELETE | `/auth/api/usuarios/{id}` | Eliminar usuario |

### Catálogo — `ms-catalogo`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/catalogo/api/productos` | Listar productos |
| GET | `/catalogo/api/productos/{id}` | Detalle de producto |
| GET | `/catalogo/api/productos/qr/{codigoQr}` | Buscar por código QR |
| GET | `/catalogo/api/productos/buscar` | Búsqueda por nombre |
| POST / PUT / DELETE | `/catalogo/api/productos` | Administración de productos |
| GET / POST / DELETE | `/catalogo/api/categorias` | Administración de categorías |

### Pedidos — `ms-pedidos`

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/pedidos/api/solicitudes` | Crear solicitud de pedido |
| GET | `/pedidos/api/solicitudes` | Listar todas (admin) |
| GET | `/pedidos/api/solicitudes/usuario/{idUsuario}` | Pedidos de un cliente |
| PUT | `/pedidos/api/solicitudes/{id}/estado` | Cambiar estado |

### Auditoría — `ms-auditoria`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/auditoria/api/auditoria/ultimos` | Últimos registros de actividad |
| GET | `/auditoria/api/auditoria/usuario/{idUsuario}` | Actividad por usuario |
| GET | `/auditoria/api/auditoria/tabla/{tabla}` | Actividad por tabla |

> Todos los servicios incluyen documentación OpenAPI (springdoc) disponible desde el gateway.

---

## Aplicación móvil

**Stack:** Kotlin 2.0, Jetpack Compose (Material 3), Navigation Compose, Room, Retrofit + Gson, Coil 3, ML Kit Code Scanner (QR), ViewModel + StateFlow y corrutinas.

### Funcionalidades

- Inicio de sesión, registro y sesión persistente con **JWT**.
- Catálogo de productos con búsqueda, categorías, favoritos y galería de imágenes.
- Detalle de producto, carrito y creación de pedidos.
- Historial de pedidos del cliente y cambio de estado por parte del administrador.
- Panel de administración: productos, categorías, usuarios y auditoría.
- **Escaneo de código QR** para buscar un producto por su código.
- Persistencia local con **Room** (carrito, favoritos, cuentas recordadas).
- Auditoría de acciones del usuario.

### Configuración

La URL del backend está en:

```
app/src/main/java/com/aleyleo/app/data/remote/RetrofitClient.kt
```

```kotlin
private const val BASE_URL = "http://10.0.2.2:8090/"
```

`10.0.2.2` corresponde a `localhost` visto desde el **emulador de Android**. Para probar en un teléfono físico, reemplazar por la IP local del PC (por ejemplo `http://192.168.1.10:8090/`) y reconstruir la app.

El archivo `local.properties` no se incluye en el repositorio: Android Studio lo genera automáticamente al abrir el proyecto.

### Cuentas de demostración

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `alejandra` | `admin123` |
| Cliente | `cliente` | `cliente123` |

---

## Entregables

- **APK firmado:** `AleYLeo app movil/release/AleYLeo-release.apk` (también adjunto en [Releases](https://github.com/MrCrownn/AleYLeo/releases)).
- **Video de presentación:** _(agregar enlace)_
- **Presentación:** _(agregar enlace si corresponde)_

---

## Notas

- Los datos de conexión a MySQL y la clave `jwt.secret` están definidos en los `application.properties` de cada microservicio y corresponden a un entorno de **desarrollo académico**; en producción deben moverse a variables de entorno.
- El APK incluido apunta al backend en `10.0.2.2:8090`, por lo que está pensado para ejecutarse junto al backend local en un emulador.
