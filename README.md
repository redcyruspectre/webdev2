# WebDev 2 — Lab 4: Server-Rendered CRUD Interface (`week4`)

A server-rendered Spring Boot + Thymeleaf application demonstrating dynamic template rendering (`th:text`, `th:each`, `th:if`), shared layout fragments (`th:fragment` / `th:replace`), object-bound HTML forms (`th:object`, `th:field`, `th:action`), Post/Redirect/Get, and server-side binding error handling (`BindingResult` + `th:errors`).

## Tech Stack

- Java 17
- Spring Boot 4.2.0
- Spring Web (`spring-boot-starter-webmvc`)
- Thymeleaf (`spring-boot-starter-thymeleaf`)
- Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Port

The application runs on port **`8082`** (`server.port=8082` in `src/main/resources/application.properties`).

## How to Build & Run

```powershell
# Build & run tests
.\mvnw.cmd clean package

# Start the application
.\mvnw.cmd spring-boot:run
```

Then open http://localhost:8082/products in a browser.

## Endpoints & Templates

| Method | Path | Template / Action |
|---|---|---|
| `GET` | `/products` | Renders `templates/products.html` with all products (or empty-state message) |
| `GET` | `/products/{id}` | Renders `templates/product-detail.html` with product details & nested `category` fields |
| `GET` | `/products/new` | Renders `templates/product-form.html` bound to an empty `Product` object |
| `POST` | `/products` | Validates/binds form data via `BindingResult`; redisplays `product-form.html` on errors, or saves and redirects to `/products` |

## Summary of Tasks 1–5

- **Task 1 — Product List Template:** Created `templates/products.html` using `th:each` and `th:text` to display products and `th:if="${#lists.isEmpty(products)}"` for the empty-state message (`screenshot/task1-products.png`).
- **Task 2 — Product Detail Template:** Created `templates/product-detail.html` displaying `product.name`, `product.price`, and nested properties `product.category.name` and `product.category.description` (`screenshot/task2-product-detail.png`).
- **Task 3 — Shared Navigation Fragment:** Extracted the navigation bar into `templates/fragments/navbar.html` (`th:fragment="navbar"`) and included it across `products.html`, `product-detail.html`, and `product-form.html` via `th:replace="~{fragments/navbar :: navbar}"` (`screenshot/task1-products.png`, `screenshot/task2-product-detail.png`).
- **Task 4 — Create Form:** Built `templates/product-form.html` using `th:object="${product}"`, `th:field` inputs (`name`, `price`, `category.name`, `category.description`), and `th:action="@{/products}"`, redirecting to `GET /products` after saving (`screenshot/task4-form.png`, `screenshot/task4-after-submit.png`).
- **Task 5 — Binding Errors on Create Form:** Updated `POST /products` to accept `@ModelAttribute("product") Product product` immediately followed by `BindingResult result`, returning `"product-form"` on `result.hasErrors()` and rendering field-specific errors with `th:errors` (`screenshot/task5-binding-error.png`).
