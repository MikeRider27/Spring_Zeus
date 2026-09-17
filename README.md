# Spring-ZEUS

Sistema de compra-venta (productos, clientes, proveedores, ventas y compras) construido con **Spring Boot 3 / Java 17** y un frontend basado en la plantilla **Gentelella** (Bootstrap 5), consumiendo una API REST protegida con **Spring Security**.

## Características

- Login con sesión y roles `ADMIN` / `VENDEDOR`
- CRUD de Categorías, Productos, Clientes, Proveedores y Usuarios (gestión de usuarios solo para `ADMIN`)
- Ventas y Compras con detalle de líneas, cálculo automático de totales y **actualización de stock** (las ventas descuentan stock, las compras lo incrementan)
- Anulación de ventas/compras con reposición o descuento de stock según corresponda
- Dashboard con ventas/compras del día, alertas de stock bajo y gráfico de ventas de los últimos 6 meses
- Frontend estático (HTML + JS con `fetch`) servido por la propia aplicación Spring Boot, sin necesidad de un servidor de frontend aparte

## Stack técnico

| Capa | Tecnología |
|---|---|
| Backend | Spring Boot 3.3, Spring Data JPA, Spring Security, Bean Validation |
| Base de datos | PostgreSQL (externa) |
| Frontend | Gentelella (Bootstrap 5) servido como estático, JavaScript nativo |
| Empaquetado | Maven (jar ejecutable con Tomcat embebido) |
| Contenedores | Docker / Docker Compose |

## Estructura del backend

```
src/main/java/com/zeus/springboot/app/
├── config/          # Seed inicial de datos (usuario admin, categoría por defecto)
├── controller/      # Controladores REST (/api/**)
├── dto/             # Objetos de request/response (login, ventas, compras, dashboard)
├── exception/       # Excepciones de negocio y manejador global de errores
├── model/           # Entidades JPA
├── repository/      # Repositorios Spring Data JPA
├── security/        # Configuración de Spring Security y autenticación
└── service/         # Lógica de negocio (interfaces + implementación)
```

El frontend vive en `src/main/resources/static/` (`production/` contiene las páginas: `login.html`, `index.html` (dashboard), `productos.html`, `categorias.html`, `clientes.html`, `proveedores.html`, `ventas.html`, `compras.html`, `usuarios.html`).

## Configuración

La base de datos es **externa** (no se dockeriza). La conexión se configura vía variables de entorno, con estos valores por defecto (ver `src/main/resources/application.properties`):

| Variable | Valor por defecto |
|---|---|
| `DB_HOST` | `192.168.11.220` |
| `DB_PORT` | `5436` |
| `DB_NAME` | `spring_zeus` |
| `DB_USER` | `postgres` |
| `DB_PASSWORD` | `123` |
| `SERVER_PORT` | `8080` |

Copiá `.env.example` a `.env` si querés personalizar estos valores:

```bash
cp .env.example .env
```

Las tablas se crean automáticamente al arrancar (`spring.jpa.hibernate.ddl-auto=update`), y se siembra un usuario administrador inicial si la tabla de usuarios está vacía.

## Cómo ejecutar

### Con Docker (recomendado)

```bash
docker compose up -d --build
```

La aplicación queda disponible en `http://localhost:8080` (o el puerto que definas en `SERVER_PORT`).

Para ver logs o detenerla:

```bash
docker compose logs -f
docker compose down
```

### En local, sin Docker

Requiere JDK 17 y Maven (o usar el wrapper incluido):

```bash
./mvnw spring-boot:run
```

## Acceso

Abrí `http://localhost:8080/` (redirige al login).

Usuario administrador inicial:

- **Usuario:** `admin`
- **Contraseña:** `admin123`

> Se recomienda cambiar la contraseña del usuario `admin` (o crear otro usuario `ADMIN` y desactivar este) una vez desplegado en un entorno real.

## API

Todos los endpoints (salvo `/api/auth/**`) requieren sesión autenticada. Los más relevantes:

- `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me`
- `GET|POST /api/categorias`, `/api/productos`, `/api/clientes`, `/api/proveedores`, `/api/usuarios` (+ `PUT/DELETE /{id}`; borrado y gestión de usuarios restringidos a `ADMIN`)
- `GET|POST /api/ventas`, `POST /api/ventas/{id}/anular`
- `GET|POST /api/compras`, `POST /api/compras/{id}/anular`
- `GET /api/dashboard/resumen`

## Notas

- El origen del frontend y del backend es el mismo (misma app Spring Boot), por lo que no hay problemas de CORS.
- CSRF está deshabilitado para `/api/**` al tratarse de un panel interno servido desde el mismo origen.

## Autor

-   **Miguel Villalba**
-   📧 mike.mavc27@gmail.com

## Licencia

Este proyecto está bajo la licencia **MIT**. Ver el archivo
[LICENSE](LICENSE) para más detalles.