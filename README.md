<p align="right">
  <a href="README.pt-BR.md">Leia em português 🇧🇷</a>
</p>

# Inventory API

A REST API for product and inventory management, built with Java 21 and Spring Boot. It provides product CRUD operations, stock management, product searches, and inventory value calculation.

## Technologies

- Java 21
- Spring Boot 4.2.0
- Spring Web MVC
- Spring Data JPA and Hibernate
- PostgreSQL
- Jakarta Bean Validation
- Maven and Maven Wrapper
- JUnit 5, Mockito, MockMvc, and Testcontainers
- OpenAPI 3 and Swagger UI

## Features

- Create, retrieve, update, and delete products.
- Search products by name or price.
- Identify out-of-stock products.
- Add and remove stock with quantity validation.
- Calculate the total inventory value based on product prices and quantities.
- Validate request data and separate API payloads from persistence entities.

## Architecture

The application follows a layered architecture:

| Layer | Responsibility |
| --- | --- |
| Controller | HTTP requests, responses, and request validation |
| Service | Business rules and transaction management |
| Repository | Database access using Spring Data JPA |
| Entity | Persistent product model |
| DTO | Request and response data structures |
| Mapper | Conversion between entities and DTOs |

## Getting Started

### Prerequisites

- JDK 21 or a compatible newer JDK
- PostgreSQL running locally or on an accessible server
- Docker running if you intend to run the integration tests

The Maven Wrapper is included, so a global Maven installation is not required.

### Database configuration

Create a PostgreSQL database named `inventory_db` and a database user with permissions to access it and manage the application tables.

Create a local configuration file at `src/main/resources/application-local.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/inventory_db
spring.datasource.username=YOUR_DATABASE_USER
spring.datasource.password=YOUR_DATABASE_PASSWORD
spring.jpa.hibernate.ddl-auto=update
```

Adjust the host and port to match your PostgreSQL installation. This is a local development configuration; do not commit real database credentials.

### Run the application

From the project root, execute:

**Windows (PowerShell):**

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

**Linux/macOS:**

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The API is available at `http://localhost:8080` by default.

## API Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/products` | List all products |
| GET | `/products/{id}` | Find a product by ID |
| POST | `/products` | Create a new product |
| PUT | `/products/{id}` | Update an existing product |
| DELETE | `/products/{id}` | Delete a product |
| GET | `/products/search?name=Teclado` | Search products by name |
| GET | `/products/price?minPrice=100` | Find products priced above the specified value |
| GET | `/products/out-of-stock` | List out-of-stock products |
| GET | `/products/stock-value` | Calculate the total stock value |
| PATCH | `/products/{id}/add-stock?quantity=5` | Add units to stock |
| PATCH | `/products/{id}/remove-stock?quantity=5` | Remove units from stock |

### Example: Create a product

`POST /products`

```json
{
  "name": "Keyboard",
  "description": "Mechanical keyboard",
  "price": 149.90,
  "quantity": 10
}
```

A successful creation returns HTTP `201 Created` and the saved product.

## API Documentation

Once the application is running, use:

- [Swagger UI](http://localhost:8080/swagger-ui/index.html) — interactive documentation and API exploration.
- [OpenAPI JSON](http://localhost:8080/v3/api-docs) — machine-readable API specification.

## Testing

The automated test suite includes:

- Service unit tests with Mockito.
- Controller tests with MockMvc.
- Integration tests with Spring Boot, MockMvc, and a real PostgreSQL instance managed by Testcontainers.

The six integration tests cover database connectivity, product creation and persistence, retrieval, update, deletion, and stock addition. The integration tests use a temporary database named `inventory_test`, separate from the development database.

With Docker running, execute the tests:

**Windows (PowerShell):**

```powershell
.\mvnw.cmd test
```

**Linux/macOS:**

```bash
./mvnw test
```

The last validated full test run completed with **35 tests, 0 failures, 0 errors, and 0 skipped tests**.

## Author

Felipe Barzilai
