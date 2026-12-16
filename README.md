# CotizArte

Marketplace de repostería con API Spring Boot 4.2.0 y cliente React, TypeScript y Vite. Ejecuta los comandos en la raíz del monorepositorio.

| Directorio | Contenido |
|---|---|
| backend/ | Maven, Java 27, arquitectura hexagonal y pruebas JUnit |
| frontend/ | Marketplace, panel de cliente y administración |
| database/ | Dump definitivo de 17 tablas y DML de demostración |
| docs/ | Contratos y colección Postman |
| scripts/ | Arranque, comprobación del esquema y pruebas de API |

## Requisitos y arranque habitual

Usa JDK 27, Maven 3.10, MySQL 8.4, Node 26.15 y npm 11.21.3. La verificación aislada utiliza Docker, Bash, OpenSSL y Python 3. Si usas fnm, activa Node con `eval "$(fnm env --shell bash)"` y `fnm use 26.15.0`.

Para una base existente con el esquema instalado, comprueba que el servidor MySQL esté en ejecución. **No importes el dump en una instancia con datos**. Hibernate valida el esquema al arrancar. Las escrituras de la aplicación sí modifican los datos.

Si no existe backend/.env, copia backend/.env.example con `cp -n backend/.env.example backend/.env` y completa estos valores. El script de arranque carga el archivo como Bash y da prioridad a sus valores. Usa únicamente archivos locales de confianza y entrecomilla los valores que contengan caracteres especiales.

| Variable | Valor |
|---|---|
| DB_URL | JDBC de la instancia elegida, por ejemplo jdbc:mysql://localhost:3306/CotizArte |
| DB_USERNAME, DB_PASSWORD | Cuenta MySQL con permisos sobre esa base |
| JWT_SECRET | Genera un secreto local de al menos 32 caracteres con `openssl rand -hex 48` |
| JWT_EXPIRATION_MINUTES | 120 por defecto |
| CORS_ALLOWED_ORIGINS | http://localhost:5173 por defecto, varios orígenes separados por comas |
| VITE_API_BASE_URL | Variable del frontend en frontend/.env.local. Por defecto http://localhost:8080 sin /api |

Terminal de la API en el puerto 8080

```bash
./scripts/backend.sh clean compile
./scripts/backend.sh
```

El segundo comando ejecuta `mvn spring-boot:run` en backend. Con las variables ya exportadas puedes usar `mvn -f backend/pom.xml spring-boot:run`.

Terminal del frontend

```bash
cd frontend
npm ci
npm run dev -- --strictPort
```

Abre http://localhost:5173. El JWT se guarda en la sesión de la pestaña. El cliente agrega /api y la cabecera Bearer a las solicitudes autenticadas.

## IntelliJ IDEA

1. Abre backend/pom.xml como proyecto Maven para conservar backend/.idea. En File → Project Structure → Project elige SDK 27. Revisa también el SDK de Modules → backend.
2. En Settings → Build, Execution, Deployment → Build Tools → Maven configura Maven local o el wrapper. En Importing elige JDK 27 para el importador y en Runner selecciona Project JDK. Desactiva el modo sin conexión cuando tengas acceso a Maven Central.
3. En la ventana Maven ejecuta Reload All Maven Projects. En External Libraries busca spring-security-oauth2-jose y spring-security-oauth2-resource-server. El primero contiene jwt y jose.jws. Si faltan, vincula backend/pom.xml con Add Maven Projects y vuelve a sincronizar.
4. En Settings → Build, Execution, Deployment → Compiler → Annotation Processors habilita Enable annotation processing en el perfil de backend. Comprueba que el plugin Lombok esté habilitado. Para usar el compilador de Maven activa Delegate IDE build/run actions to Maven en Maven → Runner.
5. Si aparece **CotizArte Maven** en Run → Edit Configurations, revisa el JDK, las variables y ejecuta ese perfil. Es una configuración privada local con una copia de las variables. Actualízala si cambian. Para recrearla elige + → Maven, working directory backend, comando spring-boot:run y las seis variables del servidor. Otra opción es ejecutar `../scripts/backend.sh` en la terminal de IDEA desde backend.
6. Para una configuración Application usa com.cotizarte.backend.BackendApplication, módulo backend, directorio backend, JDK 27 y las mismas variables, incluido JWT_SECRET. Si IDEA sigue marcando errores después de sincronizar, usa Build → Rebuild Project.

## Pruebas

- `python3 scripts/check_schema.py` compara nombres de tablas y columnas sin ejecutar SQL. La validación de tipos, restricciones y transacciones requiere MySQL.
- `./scripts/backend.sh -Dtest=OrderTransitionServiceTest,RecipeCalculationServiceTest,WorkflowTest test` ejecuta dominio y MockMvc con repositorios en memoria. WorkflowTest usa el filtro JWT, CORS, controladores y casos de uso reales.
- `./scripts/backend.sh clean package` incluye la prueba de contexto con la base configurada.
- `(cd frontend && npm ci && npm test && npm run build)` comprueba carrito, tipos y build.
- `./scripts/verify-demo.sh` crea un contenedor MySQL nuevo, importa el esquema solo allí, ejecuta Maven y arranca el JAR en un puerto dinámico. Comprueba el flujo de compra y los errores mediante HTTP, incluidas reservas concurrentes y stock insuficiente. Detiene solo sus propios procesos y el contenedor temporal al salir. Requiere acceso a Docker y a los puertos locales.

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
     docker exec -i cotizarte-demo sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysql -u"$MYSQL_USER"' < database/cotizarte_bigint.sql
     exit 0
   fi
   sleep 2
 done
 exit 1
)
```

Tras verificar la importación, conserva las variables exportadas en esa terminal y usa Maven directamente para que el archivo local de otra base no las sustituya. Spring Boot no carga .env automáticamente. Para usar un archivo local de confianza basado en .env.example, entrecomilla las URL y ejecuta antes `set -a && source .env && set +a`. JWT_SECRET requiere al menos 32 caracteres.

```bash
mvn -f backend/pom.xml clean package
mvn -f backend/pom.xml spring-boot:run
```

En otra terminal, desde la raíz, inicia la interfaz. Abre http://localhost:5173. El cliente usa sesión por pestaña. Puedes cambiar el servidor con VITE_API_BASE_URL sin el sufijo /api.

```bash
cd frontend
npm ci
npm test
npm run build
VITE_API_BASE_URL=http://localhost:8080 npm run dev -- --strictPort
```

## Recorrido

1. En Ingresar o registrarme selecciona Registro de administrador. Para cargar datos de ejemplo registra demo-admin@example.com con una contraseña local propia y ejecuta una vez desde la raíz Git la siguiente instrucción.

   ```bash
   docker exec -i cotizarte-demo sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysql -u"$MYSQL_USER" CotizArte' < database/seed.sql
   ```
2. Recarga Mis reposterías. También puedes crear una repostería manualmente y completar categorías, tamaños, inventario, recetas, productos, variantes y disponibilidad. Cada variante exige receta activa y tamaño o peso directo.
3. En una ventana privada registra un cliente, agrega una dirección y busca La Miga. Compra dos tortas familiares, elige una franja y confirma. El servidor calcula 70 000 COP, reserva la franja y genera la factura. Puedes cancelar un pendiente sin pagar. La franja cancelada queda bloqueada por la restricción única del pedido.
4. En Operaciones inicia producción. El stock inicial de 10 000 g debe bajar a 8 800 g con merma del 10 %. Marca pago manual, listo y completado. Abre el detalle del pedido del cliente para ver la factura interna. No hay pasarela ni facturación electrónica.

## API y pruebas

Consulta [cuentas y catálogo](docs/ACCOUNTS-CATALOG.md) y la [colección Postman](docs/postman/CotizArte-flujo-integracion.json). Ejecuta la colección en orden sobre la instancia aislada. Las respuestas contienen message, status y data. Las listas paginadas usan data.content desde page=0. El JWT de data.token se envía con Authorization Bearer. Las cuentas solo administran su propio perfil.

| Método | Ruta | Función |
|---|---|---|
| GET, POST, PUT | /api/bakeries/{bakeryId}/ingredients y /recipes | Inventario y recetas. PUT usa /{id}, PATCH agrega /activate o /deactivate |
| GET, POST, PUT, DELETE | /api/bakeries/{bakeryId}/availability-slots | PUT y DELETE usan /{id}. El cliente consulta ?status=AVAILABLE |
| POST, GET | /api/bakeries/{bakeryId}/orders | Compra del cliente y listado del administrador |
| GET | /api/orders y /api/orders/{id} | Pedidos propios y detalle autorizado |
| PATCH | /api/bakeries/{bakeryId}/orders/{id}/status | Producción, listo, completado o cancelación |
| GET | /api/orders/{id}/invoice | Factura |
| PATCH | /api/bakeries/{bakeryId}/orders/{id}/invoice/pay | Registro de pago |

Solo con una API de pruebas en 8080 y una base desechable ejecuta `python3 scripts/demo_flow.py`. Crea cuentas y datos nuevos para verificar permisos, duplicados, concurrencia, stock insuficiente, estado tras fallo, precio histórico, producción y pago. La receta se vuelve a leer al producir. Las escrituras se coordinan con bloqueo pesimista por repostería y aislamiento READ COMMITTED.
