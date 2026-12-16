# CotizArte

Marketplace de reposterías. Los clientes consultan productos, eligen presentaciones y horarios, hacen pedidos y revisan facturas. Cada administrador gestiona su catálogo, ingredientes, recetas, disponibilidad, pedidos y pagos.

## Arquitectura y estructura

- `backend/` contiene la API REST con Java 27, Spring Boot 4.2.0 y Maven. La arquitectura hexagonal separa el dominio, los casos de uso y puertos de aplicación, y los adaptadores de infraestructura para HTTP, seguridad JWT y persistencia.
- `frontend/` contiene HTML5, CSS3 y módulos de JavaScript nativo. Usa Fetch para la API, navegación por hash y almacenamiento de sesión por pestaña.
- `database/` contiene el esquema MySQL 8.4 de 17 tablas y los datos opcionales de ejemplo.
- `docs/postman/` contiene la colección de integración.

## MySQL

En una **instancia nueva** importa el esquema desde la raíz del proyecto. El archivo crea la base `CotizArte` y elimina las tablas existentes antes de recrearlas. Si ya tienes la base configurada, omite la importación.

```sh
mysql -u USUARIO -p < database/cotizarte_bigint.sql
```

## Configuración del backend

Define las variables en el entorno de la terminal o en la configuración de ejecución de IntelliJ IDEA. Consulta `backend/.env.example` como referencia. Mantén los valores privados fuera del repositorio.

| Variable | Configuración |
| --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/CotizArte` para MySQL local |
| `DB_USERNAME` | Usuario con acceso a CotizArte |
| `DB_PASSWORD` | Contraseña del usuario |
| `JWT_SECRET` | Secreto aleatorio de al menos 32 caracteres, por ejemplo generado con `openssl rand -base64 48` |
| `JWT_EXPIRATION_MINUTES` | Opcional, 120 por defecto |
| `CORS_ALLOWED_ORIGINS` | Opcional, `http://localhost:5500` y `http://127.0.0.1:5500` por defecto |

En IntelliJ IDEA, configura **BackendApplication** en **Run → Edit Configurations** con JDK 27 y las variables anteriores de `backend/.env`. Ejecuta esa clase y espera a que la API responda en `http://localhost:8080/api`.

## Frontend

1. Abre la carpeta `frontend` e instala la extensión **Live Server**.
2. En la configuración de VS Code, establece **Live Server › Settings: Port** en `5500`.
3. Haz clic derecho en `index.html` y selecciona **Open with Live Server**.

El backend acepta `http://localhost:5500` y `http://127.0.0.1:5500`. Usa el mismo origen durante toda la sesión. El frontend consulta la API mediante Fetch.

## Datos de prueba opcionales

En una base de demostración, registra primero un administrador con el correo `demo-admin@example.com` desde la interfaz. El archivo requiere esa cuenta activa. Cárgalo una sola vez para agregar La Miga, su catálogo, inventario, receta y horarios.

```sh
mysql -u USUARIO -p CotizArte < database/seed.sql
```
