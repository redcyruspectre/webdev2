# WebDev 2 — Lab 2: First Spring Boot Application (`week2`)

A Spring Boot application bootstrapped with Maven and Spring Web (`spring-boot-starter-webmvc`), demonstrating Spring-managed `@Repository` and `@Service` beans, constructor-based dependency injection, externalized configuration with `@ConfigurationProperties`, and a startup `CommandLineRunner` report.

## Tech Stack

- Java 17
- Spring Boot 4.2.0
- Maven Wrapper (`mvnw` / `mvnw.cmd`)
- Spring Web (`spring-boot-starter-webmvc`)

## Port

The application runs on port **`8082`** (configured via `server.port=8082` in `src/main/resources/application.properties`).

## How to Build

On Windows (PowerShell / Command Prompt):

```powershell
.\mvnw.cmd clean package
```

On macOS / Linux:

```bash
./mvnw clean package
```

## How to Run

On Windows (PowerShell / Command Prompt):

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS / Linux:

```bash
./mvnw spring-boot:run
```

## Summary of Tasks 1–5

- **Task 1 — Bootstrap Spring Boot Project**: Created the `week2` branch from the existing `webdev2` repository, replaced the Week 1 files with a Maven Spring Initializr project (`com.redcy:webdev2`, Java 17, Spring Web), configured `server.port=8082`, and verified startup (`screenshot/task1.png`).
- **Task 2 — Service & Repository Beans**: Created the `Product` model class (`name`, `price`), the `@Repository`-annotated `ProductRepository` holding an in-memory `List<Product>` of 6 items, and the `@Service`-annotated `ProductService` with price-threshold filtering.
- **Task 3 — Constructor Injection**: Wired `ProductRepository` into `ProductService` using constructor-based dependency injection (no manual `new ProductRepository()`) and verified clean Spring Boot startup (`screenshot/task3.png`).
- **Task 4 — Externalized Configuration**: Added `shop.name` and `shop.currency` to `src/main/resources/application.properties`, bound them to `ShopProperties` via `@ConfigurationProperties(prefix = "shop")`, and injected `ShopProperties` into `ProductService` for product formatting.
- **Task 5 — Startup Wiring Report**: Created `ProductReportRunner` implementing `CommandLineRunner`, constructor-injected `ProductService`, and printed the formatted shop configuration and products costing above PHP 5000 automatically on startup (`screenshot/task5.png`).

## Sample Startup Report Output (Task 5)

```text
================================
       PRODUCT REPORT
================================
Shop: My Web Store
Currency: PHP

Products above PHP 5000:

Laptop - PHP 45000
Monitor - PHP 12000
Printer - PHP 8500
================================
```
