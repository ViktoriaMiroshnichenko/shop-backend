# shop-backend

Server side of the platform: a simple shop built with **Spring Boot** (Java 21).

Product catalog + order placement, with data stored in memory
(kept alive while the application is running). No database required.

## How to run

```bash
./mvnw spring-boot:run      # app on http://localhost:8080
./mvnw test                 # run the tests
```

No need to install Maven — the Maven Wrapper (`./mvnw`) is used.

## Package layout (package-by-feature)

```
com.shop
├── ShopBackendApplication     entry point
├── common                     shared, feature-agnostic pieces
│   ├── ApiError               unified error response format
│   ├── NotFoundException      entity not found      -> 404
│   ├── BusinessException      business rule violated -> 409
│   ├── GlobalExceptionHandler turns exceptions into HTTP responses
│   └── AppConfig              shared beans (Clock)
├── product                    "product catalog" feature
│   ├── Product                domain entity
│   ├── ProductRepository      storage interface
│   ├── InMemoryProductRepository  in-memory implementation
│   ├── ProductService         business logic
│   ├── ProductController      REST /api/products
│   └── dto                    ProductRequest / ProductResponse
└── order                      "orders" feature
    ├── Order, OrderItem       domain entities
    ├── OrderRepository        storage interface
    ├── InMemoryOrderRepository in-memory implementation
    ├── OrderService           order placement, stock deduction
    ├── OrderController        REST /api/orders
    └── dto                    OrderRequest / OrderItemRequest / OrderResponse
```

Within each feature the layers go top to bottom:
**controller → service → repository**, exposing DTOs to the outside rather than domain objects.

## API

Product catalog:

| Method | Path                 | Purpose                 |
|--------|----------------------|-------------------------|
| GET    | `/api/products`      | list products           |
| GET    | `/api/products/{id}` | single product          |
| POST   | `/api/products`      | create a product (201)  |
| PUT    | `/api/products/{id}` | update a product        |
| DELETE | `/api/products/{id}` | delete a product (204)  |

Orders:

| Method | Path               | Purpose                             |
|--------|--------------------|-------------------------------------|
| GET    | `/api/orders`      | list orders                         |
| GET    | `/api/orders/{id}` | single order                        |
| POST   | `/api/orders`      | place an order (201), deducts stock |

### Examples

```bash
# list products
curl http://localhost:8080/api/products

# place an order
curl -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"items":[{"productId":1,"quantity":2},{"productId":3,"quantity":1}]}'
```

An order first checks that every line item is available and only then deducts
stock — a failure on one item never leaves the stock in a partially changed state.
