# Yrelis CoffeeBar - Backend

API de pedidos y pagos para la tablet de Yrelis CoffeeBar (Spring Boot 3.5.3, Java 21, MySQL, Swagger).

## Pila técnica

- **Spring Boot 3.5.3** (Java 21): Web, Data JPA, Validation, Actuator
- **MySQL 8** (producción) / **H2** (perfil local de desarrollo)
- **springdoc-openapi 2.8.9**: Swagger UI en `/swagger-ui.html`
- **JaCoCo**: umbral de cobertura de línea ≥ 60% validado en `mvn verify`
- **SonarQube** (vía `sonar-maven-plugin`)
- **Jenkins**: pipeline en `Jenkinsfile`
- **Docker / Docker Compose**: `Dockerfile` + `docker-compose.yml`

## Requisitos

- JDK 21
- Maven 3.9+ (o usar `./mvnw`)

## Ejecutar en desarrollo (H2, sin MySQL)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Consola H2: http://localhost:8080/h2-console (JDBC `jdbc:h2:mem:coffeebar`)
- Health: http://localhost:8080/actuator/health

Al arrancar, `DataSeeder` siembra el menú completo (18 categorías, 106 productos).

## Ejecutar con MySQL (perfil `prod`)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod \
  -DDB_URL="jdbc:mysql://localhost:3306/yrelis_coffeebar?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima" \
  -DDB_USERNAME=root -DDB_PASSWORD=root
```

O directamente con Docker:

```bash
docker compose up -d --build
```

## Pagos Izipay

Por defecto el sistema usa **modo simulado** (`izipay.mock-enabled=true`), que aprueba
toda transacción (Yape, Plin y Visa) sin credenciales. Para usar la API real:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod \
  -DIZIPAY_MOCK_ENABLED=false \
  -DIZIPAY_BASE_URL="https://sandbox-api.izipay.pe" \
  -DIZIPAY_USERNAME=... -DIZIPAY_PASSWORD=...
```

## Endpoints principales

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/categories` | Categorías del menú |
| GET | `/api/products` | Productos activos |
| GET | `/api/products/category/{code}` | Productos por categoría |
| GET | `/api/products/{code}` | Producto por código |
| POST | `/api/orders` | Registrar pedido desde la tablet |
| GET | `/api/orders` | Listar pedidos |
| GET | `/api/orders/{orderNumber}` | Detalle de un pedido |
| PATCH | `/api/orders/{orderNumber}/status?status=PREPARING` | Avanzar estado |
| POST | `/api/orders/{orderNumber}/payments` | Procesar pago |
| POST | `/api/payments/notify` | Webhook de Izipay |

## Tests y calidad

```bash
mvn verify        # compila, corre tests y valida cobertura (≥ 60%)
mvn sonar:sonar   # análisis SonarQube (definir sonar.token y sonar.host.url)
```

## Estructura

```
src/main/java/com/yrelis/coffeebar
├── config      # OpenAPI, CORS, IzipayProperties
├── controller  # Category, Product, Order, Payment, PaymentWebhook
├── dto         # Records de entrada/salida
├── entity      # Category, Product, CustomerOrder, OrderItem, PaymentResult
├── enums       # PaymentMethod, PaymentStatus, OrderStatus
├── exception   # ApiError + manejadores
├── repository  # Repositorios Spring Data JPA
└── service     # ProductService, OrderService, PaymentGateway (mock/real), DataSeeder
```
