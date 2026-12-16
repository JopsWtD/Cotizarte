# CotizArte — rama `feature/accounts-catalog` (sprints 1 y 2)

Cuentas, autenticación JWT, autorización, direcciones, reposterías y catálogo
(categorías, tamaños, productos y variantes). El esquema de referencia es el dump
`cotizarte_bigint.sql` (17 tablas). **No existen `branches` ni `delivery_areas`.**

## 1. Configuración

Variables de entorno (ver `.env.example`, que no contiene secretos):

| Variable | Uso |
|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | MySQL |
| `JWT_SECRET` | Obligatoria, **mínimo 32 caracteres** (HS256). Ej.: `openssl rand -base64 48` |
| `JWT_EXPIRATION_MINUTES` | Opcional, por defecto 120 |
| `CORS_ALLOWED_ORIGINS` | Opcional, por defecto `http://localhost:5173` (separar con comas) |

Dependencia añadida: `spring-boot-starter-security-oauth2-resource-server`
(JWT oficial de Spring Security con Nimbus; evita implementar criptografía propia).

## 2. Contratos compartidos con `feature/inventory-orders`

Conservar **una sola definición** de cada clase al integrar.

| Contrato | Ubicación en esta rama |
|---|---|
| `Actor(Long id, Role role)` | `domain.model.Actor` (record, con `isCustomer()` / `isBakeryAdmin()`) |
| `CurrentUserPort.current()` | `application.port.out.CurrentUserPort` |
| Implementación JWT | `infrastructure.security.CurrentUserAdapter` (único bean). Toma el `sub` del JWT, consulta la BD, exige cuenta activa; sin sesión o cuenta inactiva → `CotizArteUnauthorizedException` (401) |
| `CotizArtePageResponse<T>` | `application.response.CotizArtePageResponse` — `content, number, size, totalElements, totalPages, first, last`; `CotizArtePageResponse.from(page, mapper)` |
| Excepciones base | `domain.exception`: `CotizArteBadRequestException` (400), `CotizArteUnauthorizedException` (401), `CotizArteForbiddenException` (403), `CotizArteNotFoundException` (404), `CotizArteConflictException` (409) |
| Manejo de excepciones | `GlobalExceptionHandler` maneja las bases anteriores. **Eliminar `CotizArteExceptionHandler`** al integrar, o el mismo tipo tendría dos handlers |
| `ApiResponse<T>` | Sin cambios: builder con `message`, `status`, `data` |
| `Role` | `CUSTOMER`, `BAKERY_ADMIN` (sin cambios) |

Si sus excepciones tienen otros nombres, basta con que extiendan estas bases.

### Puertos de salida consumibles

| Puerto | Métodos | Modelo (getters) |
|---|---|---|
| `BakeryRepositoryPort` | `findById(Long)`, `findByIdForUpdate(Long)` → `Optional<Bakery>` | `getId()`, `getAdminId()`, `isActive()`, `getName()`… |
| `ProductRepositoryPort` | `findById(Long)` → `Optional<Product>` | `getId()`, `getBakeryId()`, `getCategoryId()`, `getName()`, `isActive()` |
| `ProductVariantRepositoryPort` | `findById(Long)` → `Optional<ProductVariant>` | `getId()`, `getProductId()`, `getRecipeId()`, `getSizeId()`, `getName()`, `getWeight()`, `getPrice()`, `getUnits()`, `isActive()` |
| `SizeRepositoryPort` | `findById(Long)` → `Optional<Size>` | `getId()`, `getBakeryId()`, `getWeight()`, `isActive()` |
| `AddressRepositoryPort` | `findById(Long)`, `findByIdAndCustomerId(Long, Long)` → `Optional<Address>` | `getId()`, `getCustomerId()`, `getRawAddress()` |
| `CustomerRepositoryPort` | `findById(Long)` → `Optional<Customer>` | `getUser()` |

`findByIdForUpdate` ejecuta `SELECT ... FOR UPDATE` (`PESSIMISTIC_WRITE`) dentro de la
transacción llamante. **Todas** las escrituras del catálogo (bakery, categorías, tamaños,
productos y variantes) toman ese bloqueo antes de leer o modificar datos, mediante
`AccessValidator.lockOwnedBakery(bakeryId)`, que también verifica la propiedad.
`AccessValidator` (`application.usecases.common`) está disponible para los módulos de
inventario y pedidos: `requireCustomer()`, `requireBakeryAdmin()`, `lockOwnedBakery(id)`,
`getOwnedBakery(id)`, `getActiveBakery(id)`.

### Recetas

Las variantes validan su `recipeId` mediante `RecipeReferencePort.existsActiveRecipeInBakery`,
que usa una consulta nativa de solo lectura sobre `recipes`, sin entidad propia, para no
duplicar `Recipe`. Si se prefiere, al integrar puede implementarse con el
`RecipeRepositoryPort` de la otra rama.

## 3. Seguridad

Un solo `SecurityFilterChain`, sin estado, con JWT Bearer. El token lleva
`sub` = ID del usuario, `role`, `email` e `iss = cotizarte-backend`.
CORS: orígenes configurables; métodos GET, POST, PUT, PATCH, DELETE y OPTIONS; cabeceras
`Authorization` y `Content-Type`; sin credenciales.

| Ruta | Acceso |
|---|---|
| `POST /api/auth/login`, `POST /api/customers`, `POST /api/bakery-admins` | Público |
| `GET /api/catalog/**` | Público |
| `/api/users/me/**` | Autenticado |
| `/api/customers/me/**` | `CUSTOMER` |
| `GET /api/bakery-admins/me` | `BAKERY_ADMIN` |
| `/api/users/**`, `GET /api/customers[/{id}]`, `GET /api/bakery-admins[/{id}]` | `BAKERY_ADMIN` |
| Resto (`/api/bakeries/**`, `/api/orders/**`…) | Autenticado; rol y propiedad se validan en los casos de uso |

## 4. Endpoints

Todas las respuestas usan `{message, status, data}`. Las páginas aceptan `page` (desde 0), `size` y `sort`.

### Autenticación y cuentas
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/login` | `{email, password}` → `{token, tokenType, expiresAt, user}` |
| POST | `/api/customers` | Registro de cliente (201) |
| POST | `/api/bakery-admins` | Registro de administrador de repostería (201) |
| GET / PUT | `/api/users/me` | Ver / actualizar datos personales (conserva ID, contraseña, rol y estado) |
| PATCH | `/api/users/me/password` | `{currentPassword, newPassword}` |
| PATCH | `/api/users/me/deactivate` | Desactivar la cuenta propia |
| GET | `/api/customers/me`, `/api/bakery-admins/me` | Perfil del rol |
| GET | `/api/users?email=&firstName=&middleName=&surname=&secondSurname=&phone=&role=&active=` | Búsqueda (admin) |
| GET | `/api/users/{id}`, `/api/customers`, `/api/customers/{id}`, `/api/bakery-admins`, `/api/bakery-admins/{id}` | Consultas (admin) |
| PATCH | `/api/users/{id}/activate`, `/api/users/{id}/deactivate` | Admin: solo cuentas de clientes o la propia |

### Direcciones (cliente autenticado)
| Método | Ruta |
|---|---|
| GET, POST | `/api/customers/me/addresses` |
| GET, PUT, DELETE | `/api/customers/me/addresses/{id}` |

`{"rawAddress":"Calle 10 # 5-20","alias":"Casa","landmark":"Frente al parque"}`.
DELETE es físico (la tabla no tiene estado); si un pedido la referencia → 409.

### Reposterías (administrador propietario)
| Método | Ruta |
|---|---|
| POST, GET | `/api/bakeries` (`GET` lista solo las propias; filtros `name`, `active`) |
| GET, PUT | `/api/bakeries/{id}` |
| PATCH | `/api/bakeries/{id}/activate`, `/api/bakeries/{id}/deactivate` |

`{"name":"Dulce Hogar","phone":"3001234567","address":"Cúcuta","logo":null,"description":"..."}`

### Catálogo (administrador propietario)
| Recurso | Rutas |
|---|---|
| Categorías | `GET, POST /api/bakeries/{bakeryId}/categories` · `GET, PUT, DELETE …/{id}` |
| Tamaños | `GET, POST /api/bakeries/{bakeryId}/sizes?active=` · `GET, PUT …/{id}` · `PATCH …/{id}/activate`, `…/{id}/deactivate` |
| Productos | `GET, POST /api/bakeries/{bakeryId}/products?categoryId=&name=&active=` · `GET, PUT …/{id}` · `PATCH …/{id}/activate`, `…/{id}/deactivate` |
| Variantes | `GET, POST /api/bakeries/{bakeryId}/products/{productId}/variants?active=` · `GET, PUT …/{id}` · `PATCH …/{id}/activate`, `…/{id}/deactivate` |

Ejemplos:
- Categoría: `{"name":"Tortas"}`
- Tamaño: `{"name":"Mediana","weight":1500.00}`
- Producto: `{"categoryId":1,"name":"Torta de chocolate","description":"...","imageUrl":null}`
- Variante con tamaño: `{"sizeId":1,"recipeId":1,"name":"Mediana","units":1,"price":45000}`
- Variante sin tamaño: `{"recipeId":1,"name":"Caja x6","weight":480.00,"units":6,"price":18000}`

### Marketplace público
| Método | Ruta |
|---|---|
| GET | `/api/catalog/bakeries?name=` |
| GET | `/api/catalog/bakeries/{bakeryId}` |
| GET | `/api/catalog/bakeries/{bakeryId}/categories` |
| GET | `/api/catalog/bakeries/{bakeryId}/products?categoryId=&name=` |
| GET | `/api/catalog/products/{productId}` → `{product, variants[]}` (solo variantes activas) |

## 5. Decisiones del prototipo

- **Registro de administradores público.** Un administrador solo controla sus propias reposterías.
- **Sin rol de plataforma.** El ENUM de `users.role` solo tiene `CUSTOMER` y `BAKERY_ADMIN`. Un administrador puede consultar usuarios y activar o desactivar cuentas de clientes y la suya; nunca la de otro administrador.
- **Tokens y cuentas desactivadas.** Las rutas que usan `CurrentUserPort` rechazan cuentas desactivadas aunque el token siga vigente. El cierre de sesión consiste en descartar el token en el cliente.
- **Variantes y peso.** Con `sizeId`, `weight` debe ser `null`, porque el peso lo da el tamaño. Sin `sizeId`, `weight` es obligatorio y mayor que 0 (`chk_productvariants_correct_weight`). El tamaño debe estar activo y pertenecer a la misma repostería, y la receta también.
- **Sin eliminación física en catálogo.** Productos, variantes, tamaños y reposterías se activan o desactivan. Las categorías no tienen estado: se eliminan solo si ningún producto las usa (409 en caso contrario).
- **Nombres únicos por repostería.** Categorías, tamaños y productos no repiten nombre dentro de la repostería, y las variantes no lo repiten dentro del producto. Se valida antes de guardar y además lo respalda el `UNIQUE` (409). Con la collation `utf8mb4_0900_ai_ci`, la comparación no distingue mayúsculas ni tildes.
- **Valores históricos.** Cambiar precios o pesos no altera los pedidos existentes, que guardan sus valores en `order_details`.

## 6. Verificación realizada y pendiente

Realizada en el entorno de desarrollo (sin acceso a Maven Central):
- Compilación con `javac` sin dependencias: no hay errores de sintaxis y no queda ninguna referencia sin resolver entre clases del proyecto. Los únicos errores son los tipos de Spring, Jakarta y Lombok, que no estaban disponibles.
- Verificación automática de que cada getter, setter y builder de Lombok usado corresponde a un campo real.
- Verificación automática de las 9 entidades JPA contra el SQL: tablas, columnas, nulabilidad y columnas `TEXT`.

Pendiente en el equipo local:
- `./mvnw clean compile` y `./mvnw spring-boot:run` contra MySQL con `ddl-auto=validate`.
- Probar con Postman: login, 401 sin token, 403 al tocar la repostería de otro administrador, 409 por duplicados y el flujo del marketplace.
