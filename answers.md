# Lab 4: Server-Rendered CRUD Interface — Summary & Notes

## Task 1 — Product List Template (`templates/products.html`)
- Uses `th:each="product : ${products}"` to iterate over the `products` list added to the Spring `Model` by `GET /products`.
- Uses `th:text="${product.name}"` (along with category and formatted price) to render each product safely with HTML escaping.
- Uses `th:if="${#lists.isEmpty(products)}"` for the empty-state fallback and `th:unless="${#lists.isEmpty(products)}"` around the table so the empty message only renders when no products exist.
- **Evidence:** `src/main/resources/templates/products.html`, `screenshot/task1-products.png`.

## Task 2 — Product Detail Template (`templates/product-detail.html`)
- Served by `GET /products/{id}`, which places the located `Product` in the `Model` under `"product"`.
- Displays `product.name`, `product.price`, and nested `Category` object properties via `${product.category.name}` and `${product.category.description}`.
- **Evidence:** `src/main/resources/templates/product-detail.html`, `screenshot/task2-product-detail.png`.

## Task 3 — Shared Navigation Fragment (`templates/fragments/navbar.html`)
- Defines a single reusable navigation bar using `th:fragment="navbar"`.
- Included in `products.html`, `product-detail.html`, and `product-form.html` with `th:replace="~{fragments/navbar :: navbar}"`, ensuring identical navigation markup from one shared source file.
- **Evidence:** `src/main/resources/templates/fragments/navbar.html`, `screenshot/task1-products.png`, `screenshot/task2-product-detail.png`.

## Task 4 — Create Form (`templates/product-form.html`)
- Served by `GET /products/new` with an empty `new Product()` backing object in the `Model`.
- Binds the form using `th:object="${product}"`, `th:action="@{/products}"`, and `th:field` attributes (`*{name}`, `*{price}`, `*{category.name}`, `*{category.description}`).
- Submitting valid data hits `POST /products`, assigns a new ID, saves the product to the in-memory `List<Product>`, and returns `"redirect:/products"` (Post/Redirect/Get).
- **Evidence:** `src/main/resources/templates/product-form.html`, `screenshot/task4-form.png`, `screenshot/task4-after-submit.png`.

## Task 5 — Binding Errors on the Create Form
- The `POST /products` handler declares `@ModelAttribute("product") Product product` immediately followed by `BindingResult result` so Spring captures binding failures (such as entering `"abc"` in the numeric `Double price` field) instead of throwing a 400 error page.
- When `result.hasErrors()` is `true`, the controller returns `"product-form"` directly without saving.
- `product-form.html` displays field-specific messages with `th:errors="*{price}"` and `th:errors="*{name}"` (backed by a friendly message in `messages.properties` for `typeMismatch.product.price`).
- **Evidence:** `src/main/java/com/redcy/webdev2/controller/ProductController.java`, `src/main/resources/templates/product-form.html`, `screenshot/task5-binding-error.png`.
