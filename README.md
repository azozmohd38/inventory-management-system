# Inventory Management System

A simple Java Spring Boot application for managing products, warehouses, suppliers and stock movements.

## Technologies

- Java 17, Maven, Spring Boot 3.4.2
- Spring MVC, Spring Data JPA, Thymeleaf
- H2 persistent local database

## Features

- Add, edit, delete and search products by name or SKU.
- Register warehouses and suppliers.
- Record incoming and outgoing stock by warehouse.
- Reject non-positive quantities and outgoing quantities above available stock.
- View stock balances, low-stock alerts, movement history and dashboard totals.
- Protect products associated with inventory or movement history from deletion.

## Run locally

1. Extract the ZIP file and open the folder containing `pom.xml` in IntelliJ IDEA.
2. Select Java 17 or later as the project SDK and wait for Maven to download dependencies.
3. Run `InventoryApplication.java`, or use `mvn spring-boot:run` from the project folder.
4. Open http://localhost:8080 in your browser. If another project is already using port 8080, stop it first.

The H2 database is stored in `data/` and is not included in Git. Sample data is created on the first launch. H2 console: http://localhost:8080/h2-console, JDBC URL `jdbc:h2:file:./data/inventory`, username `sa`, blank password. This project is intended for local learning, not public production deployment.

## Manual test

1. Open Inventory. Keyboard in Main Warehouse starts with 20 units.
2. Open Stock Movements, choose Keyboard and Main Warehouse, select OUT and enter 5. Remaining stock should be 15.
3. Try OUT with 16 units. The system should reject the movement and leave the balance unchanged.
4. Select IN with 10 units. The balance should become 25.
5. Open Dashboard: Mouse has 4 units and a minimum stock of 5, so it is listed as low stock.
6. Restart the application and check that the recorded balances are retained.

Run automated tests with `mvn test`.

## GitHub

Repository: `inventory-management-system`. Do not commit `target/`, `.idea/` or `data/`. Commit the project files in meaningful stages (models, repositories, services, controllers, templates and documentation).
