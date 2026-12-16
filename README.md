# CotizArte

Marketplace de repostería con API Spring Boot 4.2.0, Java 27, MySQL 8.4 y cliente React, TypeScript y Vite. Ejecuta los comandos desde la raíz Git que contiene pom.xml (directorio backend del espacio local). Usa Node 22.22 o posterior, npm, Docker y Python 3.

## Entorno de demostración

El dump crea y selecciona CotizArte e incluye DROP TABLE. Utiliza exclusivamente una instancia nueva y vacía. Esta secuencia importa el dump solo si se crea un contenedor nuevo. No reutilices una base existente.

```bash
export DB_PASSWORD="$(openssl rand -hex 24)"
export DB_USERNAME=cotizarte
export DB_URL='jdbc:mysql://localhost:3307/CotizArte?allowPublicKeyRetrieval=true&useSSL=false'
export JWT_SECRET="$(openssl rand -base64 48)"
export JWT_EXPIRATION_MINUTES=120
export CORS_ALLOWED_ORIGINS=http://localhost:5173
(
 set -e
 docker run -d --name cotizarte-demo -p 127.0.0.1:3307:3306 \
   -e MYSQL_RANDOM_ROOT_PASSWORD=yes -e MYSQL_DATABASE=CotizArte \
   -e MYSQL_USER="$DB_USERNAME" -e MYSQL_PASSWORD="$DB_PASSWORD" mysql:8.4
 for i in {1..90}; do
   if docker exec cotizarte-demo sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysql -h127.0.0.1 -u"$MYSQL_USER" -e "SELECT 1"'; then
     docker exec -i cotizarte-demo sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysql -u"$MYSQL_USER"' < docs/demo/cotizarte_bigint.sql
     exit 0
   fi
   sleep 2
 done
 exit 1
)
```

Tras verificar que la importación terminó correctamente, en la misma terminal ejecuta los siguientes comandos. Spring Boot no carga .env automáticamente. Para usar un archivo local de confianza basado en .env.example, entrecomilla las URL y ejecuta antes `set -a && source .env && set +a`. JWT_SECRET requiere al menos 32 caracteres.

```bash
./mvnw clean test
./mvnw clean package
./mvnw spring-boot:run
```

En otra terminal, desde la misma raíz, inicia la interfaz. Abre http://localhost:5173. El cliente usa sesión por pestaña. Puedes cambiar el servidor con VITE_API_BASE_URL sin el sufijo /api.

```bash
cd frontend
npm install
npm test
npm run build
VITE_API_BASE_URL=http://localhost:8080 npm run dev -- --strictPort
```

## Recorrido

1. En Ingresar o registrarme selecciona Registro de administrador. Para cargar datos de ejemplo registra demo-admin@example.com con una contraseña local propia y ejecuta una vez desde la raíz Git la siguiente instrucción.

   ```bash
   docker exec -i cotizarte-demo sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysql -u"$MYSQL_USER" CotizArte' < docs/demo/seed.sql
   ```
2. Recarga Mis reposterías. También puedes crear una repostería manualmente y completar categorías, tamaños, inventario, recetas, productos, variantes y disponibilidad. Cada variante exige receta activa y tamaño o peso directo.
3. En una ventana privada registra un cliente, agrega una dirección y busca La Miga. Compra dos tortas familiares, elige una franja y confirma. El servidor calcula 70 000 COP, reserva la franja y genera la factura. Puedes cancelar un pendiente sin pagar. La franja cancelada queda bloqueada por la restricción única del pedido.
4. En Operaciones inicia producción. El stock inicial de 10 000 g debe bajar a 8 800 g con merma del 10 %. Marca pago manual, listo y completado. Abre el detalle del pedido del cliente para ver la factura interna. No hay pasarela ni facturación electrónica.

## API y pruebas

Consulta [cuentas y catálogo](docs/ACCOUNTS-CATALOG.md) y la [colección Postman](postman/CotizArte-flujo-integracion.json). Ejecuta la colección en orden sobre la instancia aislada. Las respuestas contienen message, status y data. Las listas paginadas usan data.content desde page=0. El JWT de data.token se envía con Authorization Bearer. Las cuentas solo administran su propio perfil.

| Método | Ruta | Función |
|---|---|---|
| GET, POST, PUT | /api/bakeries/{bakeryId}/ingredients y /recipes | Inventario y recetas. PUT usa /{id}, PATCH agrega /activate o /deactivate |
| GET, POST, PUT, DELETE | /api/bakeries/{bakeryId}/availability-slots | PUT y DELETE usan /{id}. El cliente consulta ?status=AVAILABLE |
| POST, GET | /api/bakeries/{bakeryId}/orders | Compra del cliente y listado del administrador |
| GET | /api/orders y /api/orders/{id} | Pedidos propios y detalle autorizado |
| PATCH | /api/bakeries/{bakeryId}/orders/{id}/status | Producción, listo, completado o cancelación |
| GET | /api/orders/{id}/invoice | Factura |
| PATCH | /api/bakeries/{bakeryId}/orders/{id}/invoice/pay | Registro de pago |

Con la API local levantada y la base desechable ejecuta `python3 scripts/demo_flow.py`. Crea cuentas y datos nuevos para verificar permisos, duplicados, concurrencia, stock insuficiente, estado tras fallo, precio histórico, producción y pago. La receta se vuelve a leer al producir. Las escrituras se coordinan con bloqueo pesimista por repostería y aislamiento READ COMMITTED.

## Verificación local de la integración

- Compilaron fuentes y pruebas Java con un POM temporal externo usando los módulos OAuth disponibles en caché (Boot 4.1.2 y Security 7.1.2 para OAuth). El POM del proyecto conserva Boot 4.2.0. JUnit Platform ejecutó cuatro pruebas de dominio correctamente.
- Tres pruebas del carrito pasaron con el runtime Node integrado de Postman. Se transpilaron siete archivos TS/TSX con el compilador de VS Code. Falta comprobar tipos con las dependencias reales de React.
- Maven Wrapper no pudo resolver el starter OAuth 4.2.0 sin red. Quedan pendientes clean test, clean package y arranque con las versiones declaradas. Sin npm, acceso a Docker ni conexiones locales, quedaron pendientes el build Vite, MySQL, la prueba HTTP, Postman y el navegador. Mantener la integración en feature/inventory-orders hasta completar la verificación.

## Historial local de integración antes de esta documentación

```text
6536434 feat: cuentas, JWT, direcciones, reposterias y catalogo (sprints 1 y 2)
aa3ec12 fix: restrict global account access and refresh reads after bakery locks
c287983 feat: manage ingredients, recipes and availability slots
1bb2926 feat: process orders, inventory consumption and manual invoicing
8449ff3 feat: add bakery operations dashboard
385d083 fix: use Spring Data core property exception
14e67d4 feat: connect authenticated catalog management to bakery dashboard
666cd75 feat: implement JWT login, marketplace, cart and customer portal
cb1226a test: cover concurrent checkout, historical pricing and inventory rollback
4b8c6e3 test: enforce single bakery and checkout payload in cart
```
