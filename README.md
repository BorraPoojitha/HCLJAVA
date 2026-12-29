# FakeStore Product CRUD API

A Spring Boot REST API that uses the exact product JSON shape from [FakeStore API](https://fakestoreapi.com/products), stores products with Spring Data JPA, and supports validated CRUD operations and pagination.

## Requirements

- Java 21 or newer
- Maven

## Run locally

The default profile uses an in-memory H2 database and seeds the 20 FakeStore products from `src/main/resources/fakestore-products.json` on startup.

```powershell
mvn spring-boot:run
```

The API is available at `http://localhost:8080`. The seed list has the same JSON fields as FakeStore: `id`, `title`, `price`, `description`, `category`, `image`, and nested `rating` with `rate` and `count`.

For MySQL, create a database or allow the URL to create `fakestore`, set the credentials, and start with the `mysql` profile:

```powershell
$env:DB_PASSWORD = "your-mysql-password"
mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

Optional variables are `DB_URL` and `DB_USERNAME`.

## Endpoints

| Method | Path | Result |
| --- | --- | --- |
| `GET` | `/products` | All products as a FakeStore-shaped JSON array |
| `GET` | `/products/{id}` | One product |
| `POST` | `/products` | Create a product (`201 Created`) |
| `PUT` | `/products/{id}` | Replace every editable product field |
| `PATCH` | `/products/{id}` | Update supplied fields |
| `DELETE` | `/products/{id}` | Delete and return the product |
| `GET` | `/products/pagination?page=0&size=10` | Spring Data JPA page response |

A product request body uses this shape:

```json
{
  "title": "Example product",
  "price": 24.5,
  "description": "Product description",
  "category": "electronics",
  "image": "https://example.com/product.png",
  "rating": {
    "rate": 4.2,
    "count": 12
  }
}
```

Create requests omit `id`; the database generates it. PUT requires all fields. PATCH accepts one or more fields, and a supplied `rating` must include both `rate` and `count`.

## Validation and errors

Titles, descriptions, categories, and image URLs must be nonblank. Prices must be nonnegative. Rating rates must be between 0 and 5; counts must be nonnegative. Product IDs must be positive. Page numbers are zero-based and page sizes must be at least 1.

Invalid JSON and validation failures return `400 Bad Request`. Missing products return `404 Not Found`. Error responses include a timestamp, HTTP status, error, message, and request path; validation errors include field-level details.

## Tests

Run the automated tests:

```powershell
mvn test
```

## Postman

Import `postman/FakeStore-CRUD.postman_collection.json` and `postman/FakeStore-Local.postman_environment.json`, start the application, select the `FakeStore Local` environment, and run the collection. The collection tests seeded JSON shape, GET, POST, PUT, PATCH, DELETE, pagination, validation failures, and global 404 handling.

Run the same collection from a terminal with Newman:

```powershell
npx --yes newman run postman/FakeStore-CRUD.postman_collection.json -e postman/FakeStore-Local.postman_environment.json
```