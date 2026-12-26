# Online Shopping Microservices

A Java 21 / Spring Boot 3.4.5 sample online shopping backend made from six independently buildable Spring Boot applications. Services use separate MySQL schemas. Eureka provides discovery, the reactive Spring Cloud Gateway exposes the APIs on one port, and Order Service calls Product Service through Spring Cloud OpenFeign.

## Architecture

```mermaid
flowchart LR
    C[Client] --> G[API Gateway :8080]
    G --> E[Eureka :8761]
    G --> P[Product Service :8081]
    G --> U[User Service :8082]
    G --> O[Order Service :8083]
    G --> Y[Payment Service :8084]
    O -->|OpenFeign product lookup| P
    P --> PDB[(productdb)]
    U --> UDB[(userdb)]
    O --> ODB[(orderdb)]
    Y --> YDB[(paymentdb)]
```

```text
Client ──> API Gateway :8080 ──> Eureka-discovered services
                                  ├── product-service :8081 ── productdb
                                  ├── user-service    :8082 ── userdb
                                  ├── order-service   :8083 ── orderdb
                                  │      └── OpenFeign ───────> product-service
                                  └── payment-service :8084 ── paymentdb

Eureka Discovery Server :8761
MySQL 8 :3306
```

The service projects are independent Maven JARs; there is no parent reactor. Each business service owns its entity classes and database schema. Order placement looks up product price and stock, computes the total, and writes an order to `orderdb`. The stock check does not reserve or decrement inventory. Payment processing is a local success simulation and has no gateway integration.

## Technology

- Java 21, Maven, Spring Boot 3.4.5
- Spring Cloud 2024.0.3 BOM, Eureka, OpenFeign, reactive Spring Cloud Gateway, LoadBalancer
- Spring Web, Spring Data JPA, Jakarta Validation
- MySQL 8
- JUnit 5, Mockito, Spring Boot Test
- Docker and Docker Compose

## Folder structure

```text
product-service/     Product REST API, entity, service and repository
user-service/        User REST API, entity, service and repository
order-service/       Order REST API and Feign ProductClient
payment-service/     Simulated payment REST API
discovery-server/    Eureka registry
api-gateway/         Reactive gateway routes
docker/mysql/init/   Creates four business schemas and grants application access
postman/              Postman collection for gateway requests
docs/                 Architecture diagram source
screenshots/          Place for screenshots captured from actual runs
docker-compose.yml   Local multi-container setup
```

Each business service uses `controller`, `service`, `repository`, `entity`, and `exception` packages. Order Service also has `client` and `dto` packages.

## Prerequisites

For local Maven runs: JDK 21, Maven 3.9 or newer, and MySQL 8. For containers: Docker Engine/Desktop with the Compose plugin. Maven and Docker are not required on the host when using Compose; Docker builds each application with a Java 21 Maven builder image.

## Database setup

Each business application uses its own schema:

| Service | Schema | Local JDBC URL |
| --- | --- | --- |
| Product | `productdb` | `jdbc:mysql://localhost:3306/productdb` |
| User | `userdb` | `jdbc:mysql://localhost:3306/userdb` |
| Order | `orderdb` | `jdbc:mysql://localhost:3306/orderdb` |
| Payment | `paymentdb` | `jdbc:mysql://localhost:3306/paymentdb` |

For a local MySQL installation, create the four schemas with `mysql -u root -p < docker/mysql/init/01-create-business-databases.sql`. Create a local application account and grant access (replace the password placeholder locally):

```sql
CREATE USER 'ecommerce'@'localhost' IDENTIFIED BY '<local-password>';
GRANT ALL PRIVILEGES ON productdb.* TO 'ecommerce'@'localhost';
GRANT ALL PRIVILEGES ON userdb.* TO 'ecommerce'@'localhost';
GRANT ALL PRIVILEGES ON orderdb.* TO 'ecommerce'@'localhost';
GRANT ALL PRIVILEGES ON paymentdb.* TO 'ecommerce'@'localhost';
```

Set `DB_USERNAME=ecommerce` and `DB_PASSWORD` to the password you chose when starting the applications. The password is required from the environment; no password fallback is stored in the application properties. The JDBC URL and Eureka URL can be overridden with `DB_URL` and `EUREKA_URL`.

## Environment variables

`DB_USERNAME` and `DB_PASSWORD` configure the four business services. Set both before launching a service locally. `DB_URL` overrides the JDBC URL for a service, and `EUREKA_URL` overrides its registry URL. Local application URL defaults use `localhost` and the ports listed above.

Compose reads `MYSQL_ROOT_PASSWORD`, `DB_USERNAME`, and `DB_PASSWORD` from the environment or a root `.env` file. Compose uses a non-root MySQL application account. Copy `.env.example` to `.env` and replace every `REPLACE_...` placeholder before starting Compose. `DB_USERNAME` must be a non-root MySQL username. Never use the placeholder values as production credentials. `MYSQL_PORT` optionally changes the host port mapping.

Compose creates `productdb`, `userdb`, `orderdb`, and `paymentdb` in one MySQL 8 container, grants the configured application user access, and uses the service name `mysql` inside the Docker network.

## Build each application

From the workspace root, build applications independently:

```bash
mvn -f product-service/pom.xml clean verify
mvn -f user-service/pom.xml clean verify
mvn -f order-service/pom.xml clean verify
mvn -f payment-service/pom.xml clean verify
mvn -f discovery-server/pom.xml clean verify
mvn -f api-gateway/pom.xml clean verify
```

Run the tests for the four business services:

```bash
mvn -f product-service/pom.xml test
mvn -f user-service/pom.xml test
mvn -f order-service/pom.xml test
mvn -f payment-service/pom.xml test
```

## Start locally

Start MySQL first and make the four schemas available. Then start the applications in this order, each in a separate terminal:

1. `discovery-server` — Eureka on `8761`.
2. `product-service` and `user-service` — on `8081` and `8082`.
3. `order-service` and `payment-service` — on `8083` and `8084`.
4. `api-gateway` — on `8080`.

In each PowerShell terminal used for a business service, set database credentials before launching it:

```powershell
$env:DB_USERNAME = 'ecommerce'
$env:DB_PASSWORD = '<your-local-password>'
```

For example:

```bash
mvn -f discovery-server/pom.xml spring-boot:run
mvn -f product-service/pom.xml spring-boot:run
mvn -f user-service/pom.xml spring-boot:run
mvn -f order-service/pom.xml spring-boot:run
mvn -f payment-service/pom.xml spring-boot:run
mvn -f api-gateway/pom.xml spring-boot:run
```

## API endpoints

Call through the gateway at `http://localhost:8080`. Direct service ports are also exposed for local debugging.

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/products` | Create product |
| GET | `/api/products` | List products |
| GET | `/api/products/{id}` | Get product |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Delete product |
| POST | `/api/users` | Register user |
| GET | `/api/users` | List users |
| GET | `/api/users/{id}` | Get user |
| PUT | `/api/users/{id}` | Update user |
| DELETE | `/api/users/{id}` | Delete user |
| POST | `/api/orders` | Place order (checks product stock through Feign) |
| GET | `/api/orders` | List orders |
| GET | `/api/orders/{id}` | Get order |
| PUT | `/api/orders/{id}/status` | Update order status |
| POST | `/api/payments` | Simulate successful payment |
| GET | `/api/payments/{id}` | Get payment |

### Sample requests

Create a product:

```bash
curl -X POST http://localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{"name":"Notebook","description":"A5 ruled notebook","price":5.50,"quantity":25}'
```

Register a user:

```bash
curl -X POST http://localhost:8080/api/users \
  -H 'Content-Type: application/json' \
  -d '{"name":"Ada Lovelace","email":"ada@example.com","phone":"+15551234567"}'
```

Place an order. The server obtains product price and stock, calculates `totalAmount`, and assigns `PENDING`; supplied total/status fields are not part of the request contract:

```bash
curl -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"userId":1,"productId":1,"quantity":2}'
```

Update an order status:

```bash
curl -X PUT http://localhost:8080/api/orders/1/status \
  -H 'Content-Type: application/json' \
  -d '{"status":"SHIPPED"}'
```

Simulate a payment (no card, CVV, bank credentials, or external gateway is used):

```bash
curl -X POST http://localhost:8080/api/payments \
  -H 'Content-Type: application/json' \
  -d '{"orderId":1,"amount":11.00}'
```

## Eureka and gateway

- Eureka dashboard: `http://localhost:8761`
- API Gateway: `http://localhost:8080`
- Gateway routes forward the four `/api/...` paths through Eureka-backed `lb://` destinations.

## Postman collection

Import `postman/Online-Shopping-Microservices.postman_collection.json` into Postman. Its requests use the `gatewayUrl` collection variable (`http://localhost:8080`) and include product, user, order, payment, and gateway-routed requests. Create requests save returned IDs into collection variables for later requests. Run the create-product and create-user requests before placing an order.

## Docker Compose

```bash
cp .env.example .env
# Edit .env values for your local setup.
docker compose up --build
```

Compose starts MySQL, waits for database health, starts Eureka, then starts the business services and gateway. Application images have health checks; the gateway waits for the service containers to become healthy. Published ports are `3306`, `8080`–`8084`, and `8761`. Stop containers with `docker compose down`. MySQL data persists in the `mysql_data` volume, and the initialization script runs only when that volume is first created.

## Tests and verification notes

The business service tests use Mockito for repository and Feign collaborators and MockMvc for endpoint status and validation behavior; they do not require a live MySQL server or payment provider. Run them using the Maven commands above. Container health checks verify that the applications respond after startup; they do not replace integration tests.

Order inventory is checked during order creation but is not reserved or decremented, so concurrent orders can exceed stock. Payment behavior is a deterministic success simulation. User/order/payment cross-service workflows, authentication, and distributed transactions are not implemented.

## Screenshots

The `screenshots/` directory contains capture instructions only. Add screenshots after you run the applications and execute requests in Postman; no execution screenshots are included or represented as real.
