# NexoChain-backend

**Backend REST API for the Nexo-Chain platform, built with Spring Boot 4, Java 25, and PostgreSQL.**

Nexo-Chain provides a modular authentication and user-management API, ready to be consumed by any frontend. It ships with JWT-based authentication, refresh tokens, role-based access, and full OpenAPI documentation out of the box.

## Description

This project serves as:

- A REST API for authentication and user management
- A Dockerized environment with PostgreSQL and pgAdmin preconfigured
- A fully documented API via Swagger UI

The API includes:

- User registration and login
- JWT access tokens + refresh tokens
- Role-based users (SUPER_ADMIN, ADMIN, MANAGER, OPERATOR)
- Company-scoped user management
- Full validation on all incoming DTOs
- Multi-environment friendly (local + Docker)

## Main Features

- JWT authentication & refresh tokens
- User CRUD with role management
- Company-scoped users, products, lots, boxes, pallets and inventory
- Signed, append-only inventory movements with derived balances
- Shipments, destination receipts and automatic discrepancy incidents
- Lot transformations with consumed inputs and generated output lots
- Incidents with manual/automatic creation, updates and resolution
- Append-only audit logs with JSONB details
- Lot, box, pallet and QR traceability
- User-scoped reminders generated daily at 02:00 America/Havana
- Platform or company metrics for dashboards, restricted to administrators
- PostgreSQL 16 database
- Docker Compose setup (DB + pgAdmin + App)
- Swagger UI for live API exploration
- Full Spring Boot 4 + Java 25 + Maven environment
- Clean layered architecture (controller / service / repository)

## Installation & Usage

### Prerequisites

- Docker & Docker Compose installed
- Java 25 (only needed if you want to run outside Docker)
- Git

### Clone the repository

    git clone https://github.com/emanuelarevalomartinez/NexoChain-backend.git
    cd NexoChain-backend

### Run the full stack (recommended)

Everything runs inside Docker - the app, the database, and pgAdmin.

    cd docker
    docker compose up -d

If your environment requires the corporate proxy, use the proxy compose file instead:

    cd docker
    docker compose -f docker-compose.proxy.yml up -d

Once the containers are running, open your browser and navigate to:

    http://localhost:2002/api/v1/swagger-ui.html

This will open the Swagger UI, where you can explore and test every endpoint directly.

### Stop the stack

    cd docker
    docker compose down

With the proxy compose file:

    cd docker
    docker compose -f docker-compose.proxy.yml down

### View the app logs

    docker compose logs -f nexo-chain-app

### Apply backend changes

The app container mounts the project and runs `mvn clean spring-boot:run` on every
start. The `clean` is intentional: it forces Maven to recompile all backend sources so
new endpoints and changes are always present.

    cd docker
    docker compose down
    docker compose up -d
    docker compose logs -f nexo-chain-app

If you use the proxy compose file, add `-f docker-compose.proxy.yml` to each command.

Wait until the log shows `Started NexoChainApplication` before testing the endpoints.

Why `down` alone was not enough:

- `down` removes the container, but compiled classes live in the host `target/`
  directory (the bind mount) and survive `down`.
- Without `clean`, Maven incremental compilation can decide that the old classes are
  still up to date and reuse them.
- `mvn spring-boot:run` does not watch source files while running. DevTools only
  restarts the JVM when compiled class files change; it does not compile Java.

The container compiles as `root`, so the host `target/` directory can end up with
root-owned files. If a host Maven or IntelliJ build complains about permissions, fix the
ownership once:

    docker run --rm -v "$PWD/..":/app eclipse-temurin:25-jdk-alpine chown -R 1000:1000 /app/target

Do not mount a named volume on `/app/target`: Maven `clean` needs to delete that
directory, and Docker refuses to delete a volume mount point (`Resource busy`).

If you want to force a fresh container even when the compose configuration did not
change:

    docker compose up -d --force-recreate

Both compose files use `name: nexo-chain`, so `docker compose down` only removes the
NexoChain project containers. Previously every compose folder named `docker` shared the
same Compose project name, so `down` could remove containers from unrelated projects.

If you change `pom.xml`, use the same `down` / `up` flow; Maven re-resolves dependencies
on every start.

### Troubleshooting

If the app container fails with `address already in use` on port 2002, another app is
already listening. This is usually a Spring Boot run configuration started from IntelliJ.
Stop it before starting the container:

    ss -ltnp | grep ':2002'

Do not run the application from IntelliJ and from Docker at the same time: both use port
2002 and the same `target/classes` directory.

The Compose warning about the `nexo_chain_maven_cache` volume is harmless. The volume is
reused, so Maven dependencies are not downloaded again on every start.

## Architecture & Routing

All API routes are prefixed with /api/v1.

| Route                              | Section             | Description                                      |
| ---------------------------------- | ------------------- | ------------------------------------------------ |
| /api/v1/swagger-ui.html            | Swagger UI          | Interactive API documentation                    |
| /api/v1/api-docs                   | OpenAPI JSON        | Raw OpenAPI specification                        |
| /api/v1/auth/**                    | Authentication      | Register, login, refresh tokens                  |
| /api/v1/users/**                   | User Management     | User CRUD, search, lookup by email or username   |
| /api/v1/companies/**               | Companies           | Company registration and management              |
| /api/v1/categories/**              | Categories          | Company-scoped product categories                |
| /api/v1/products/**                | Products            | Products, search and image upload/download       |
| /api/v1/product-components/**      | Product Components  | Components that make up a product, including bulk create/update |
| /api/v1/reminders/**               | Reminders            | User-scoped reminders generated by the scheduler  |
| /api/v1/metrics/**                 | Metrics              | Platform or company metrics for dashboards        |
| /api/v1/lots/**                    | Lots                | Lots, search, images and status history          |
| /api/v1/boxes/**                   | Boxes               | Box management                                   |
| /api/v1/pallets/**                 | Pallets             | Pallet management                                |
| /api/v1/pallet-boxes/**            | Pallet-Box Links    | Assign boxes to pallets                          |
| /api/v1/box-lots/**                | Box-Lot Links       | Assign lots to boxes                             |
| /api/v1/inventory/movements/**     | Inventory           | Append-only inventory movements                  |
| /api/v1/inventory/balances/**      | Inventory           | Current inventory balance per company and lot    |
| /api/v1/inventory/adjustments/**   | Inventory           | Manual inventory adjustments                     |
| /api/v1/shipments/**               | Shipments           | Draft, dispatch, cancellation and shipment items |
| /api/v1/receipts/**                | Receipts            | Destination receipts and received quantities     |
| /api/v1/transformations/**         | Transformations     | Input consumption, output lots and cancellation  |
| /api/v1/incidents/**               | Incidents           | Operational incidents, search and resolution     |
| /api/v1/audit-logs/**              | Audit Logs          | Append-only audit trail (ADMIN / SUPER_ADMIN)    |
| /api/v1/traceability/**            | Traceability        | Lot, box, pallet and QR history                  |

Note: Swagger UI is the fastest way to explore the API without writing any client code.
Note: All authenticated endpoints require a Bearer token obtained from the login endpoint.
Note: Company-scoped resources are filtered from the authenticated token. `SUPER_ADMIN` sees every company; the other roles only see their own company.
Note: Uploaded images are stored under `files/images/products` and `files/images/lots`. The database only stores the generated filename. Images are served publicly through `GET /products/{id}/image` and `GET /lots/{id}/image`, so the real filesystem location is never exposed.

## Operational Workflows

### Inventory invariants

- `inventory_movements` is append-only. Entries are never updated or deleted.
- Positive quantities enter stock (`LOT_CREATED`, `RECEIPT_IN`, `TRANSFORMATION_OUTPUT`); negative quantities leave stock (`DISPATCH_OUT`, `TRANSFORMATION_CONSUMPTION`).
- `inventory_balances` is derived from movements and is unique per `(company_id, lot_id)`.
- A balance can never be negative, and it must always equal `SUM(inventory_movements.quantity)` for the same company and lot.
- Manual adjustments require notes and can be persisted as either positive or negative `ADJUSTMENT` movements.

### Shipment and receipt flow

1. The origin company creates a `DRAFT` shipment with its items.
2. `POST /shipments/{id}/dispatch` validates stock and applies one `DISPATCH_OUT` movement per item.
3. The shipment moves to `DISPATCHED`; cancellation is only allowed while it is still `DRAFT`.
4. The destination company creates receipts with `POST /receipts`.
5. A non-final receipt marks the shipment as `PARTIALLY_RECEIVED`.
6. A final receipt marks it as `RECEIVED`, or `DISCREPANCY` when any dispatched quantity is still pending.
7. A final receipt with shortfalls automatically creates a `QUANTITY_DISCREPANCY` incident.
8. Received quantities cannot exceed the dispatched quantity, and a shipment cannot receive two final receipts.

### Transformations

1. `POST /transformations` consumes each input lot with `TRANSFORMATION_CONSUMPTION`.
2. The transformation creates output lots directly and registers them with `TRANSFORMATION_OUTPUT`.
3. Output lot codes must be unique within the company, and the company must own or hold inventory for the input lots.
4. `POST /transformations/{id}/cancel` appends offsetting `ADJUSTMENT` movements instead of modifying or deleting history.

### Incidents and audit logs

- Incidents can be created manually, updated, searched and resolved. Blocking or recalling a lot also creates an automatic incident.
- Audit entries are append-only and store `details` as PostgreSQL `jsonb`.
- `GET /audit-logs` and `/audit-logs/search` are restricted to `SUPER_ADMIN` and `ADMIN`.
- Operational reads for shipments, receipts, transformations, incidents and traceability are available to `SUPER_ADMIN`, `ADMIN`, `MANAGER` and `OPERATOR`; mutations are restricted to `SUPER_ADMIN`, `ADMIN` and `MANAGER`.

### Traceability and QR

- `GET /traceability/lots/{lotId}` reconstructs a lot history from inventory movements, status changes, shipments, receipts, transformations, incidents, boxes and pallets.
- `GET /traceability/boxes/{boxId}` and `GET /traceability/pallets/{palletId}` return the hierarchy and related lot histories.
- `GET /traceability/qr/{qrToken}` accepts the UUID stored in the QR and returns `type` as `LOT`, `BOX` or `PALLET`, plus the corresponding traceability payload.
- A company only sees traceability records for its own lots, inventory positions and operational documents. `SUPER_ADMIN` sees all companies.

### Product components and category products

- `GET /categories/{categoryId}/products` returns the products of a category with pagination, optional `searchTerm` and `active` filter.
- `POST /product-components/bulk` creates several product-component relations in one transaction using `{ "productId": "...", "components": [ { "componentProductId": "...", "quantity": 1 } ] }`.
- `PUT /product-components/bulk` replaces the full component list of a product in one transaction using the same payload.
- `GET /product-components/by-product/{productId}` returns every component relation of a product.
- Deleting a product cascades its own product-component relations. A product that is used as a component of another product, or that has lots, cannot be deleted.
- Category deletion is blocked while products are assigned. Box and pallet deletion cascade their box-lot and pallet-box links; lots and boxes themselves remain.

### Reminders

- `GET /reminders` returns the reminders of the authenticated user with filters by status, type, priority and date.
- `GET /reminders/unread-count`, `PUT /reminders/{id}/read`, `PUT /reminders/{id}/dismiss` and `PUT /reminders/read-all` manage reminder state.
- `GET /reminders/search` is available to `SUPER_ADMIN` and `ADMIN` for company/platform filtering.
- `POST /reminders/generate` manually triggers reminder generation.
- A scheduler runs every day at 02:00 `America/Havana` and creates role-specific reminders for active users. Reminders are deduplicated per user, type and day.
- Reminder timing, timezone and lookback windows are configured through `app.reminders.*` properties.
- Reminders are user-scoped: a normal request only returns reminders whose `user_id` matches the token. Administrators can filter reminders by user or company according to their scope.

## Integrated Tools

| Tool           | Purpose                    | Where to Access                              |
| -------------- | -------------------------- | -------------------------------------------- |
| PostgreSQL     | Primary database           | Exposed on port 5678                         |
| pgAdmin        | Database administration UI | http://localhost:8084                        |
| Swagger UI     | API exploration & testing  | http://localhost:2002/api/v1/swagger-ui.html |

### pgAdmin Access

Login credentials for pgAdmin:

- Email:    admin@admin.com
- Password: admin123

Once inside, register a new server with:

- Host:     nexo-chain-db
- Port:     5432
- Database: nexo_chain_db
- User:     dev
- Password: dev123

## Database

PostgreSQL runs in a container named nexo_chain_postgres_container.

- Host (from host machine):              localhost
- Port (from host machine):              5678
- Host (from inside Docker network):     nexo-chain-db
- Port (from inside Docker network):     5432
- Database:                              nexo_chain_db
- User:                                  dev
- Password:                              dev123

Schema is managed automatically by Hibernate (spring.jpa.hibernate.ddl-auto=update).

Data is persisted in ../nexo-chain-db relative to the docker/ folder.

## API Configuration

| Property            | Value              |
| ------------------- | ------------------ |
| App port            | 2002               |
| Context path        | /api/v1            |
| Swagger UI          | /swagger-ui.html   |
| OpenAPI JSON        | /api-docs          |
| Database            | PostgreSQL 16      |
| Java version        | 25                 |
| Spring Boot version | 4.1.1              |

## Tech Stack

| Technology        | Usage                    |
| ----------------- | ------------------------ |
| Java 25           | Language                 |
| Spring Boot 4.1.1 | Framework                |
| Spring Security   | Authentication & JWT     |
| Spring Data JPA   | Persistence              |
| PostgreSQL 16     | Database                 |
| Hibernate         | ORM                      |
| Lombok            | Boilerplate reduction    |
| JJWT              | JWT generation & parsing |
| SpringDoc OpenAPI | Swagger UI               |
| Maven             | Build tool               |
| Docker Compose    | Local environment        |

## Project Structure

    nexo-chain/
    |-- docker/
    |   `-- docker-compose.yml       <- Full stack (DB + pgAdmin + App)
    |-- files/
    |   `-- images/
    |       |-- products/            <- Product uploads (git-ignored files)
    |       `-- lots/                <- Lot uploads (git-ignored files)
    |-- nexo-chain-db/               <- PostgreSQL data (auto-generated)
    |-- src/
    |   |-- main/
    |   |   |-- java/com/nexo_chain/
    |   |   |   |-- config/          <- Security, JWT, beans
    |   |   |   |-- modules/
    |   |   |   |   |-- auth/        <- Login, register, refresh
    |   |   |   |   |-- users/       <- User CRUD and search
    |   |   |   |   |-- companies/   <- Companies
    |   |   |   |   |-- categories/  <- Product categories
    |   |   |   |   |-- products/    <- Products and images
    |   |   |   |   |-- product_components/
    |   |   |   |   |-- lots/        <- Lots and status history
    |   |   |   |   |-- boxes/       <- Boxes and box-lot links
    |   |   |   |   |-- pallets/     <- Pallets and pallet-box links
    |   |   |   |   |-- inventory/   <- Movements and balances
    |   |   |   |   |-- shipments/   <- Shipments and shipment items
    |   |   |   |   |-- receipts/    <- Receipts and receipt items
    |   |   |   |   |-- transformations/ <- Transformation inputs and outputs
    |   |   |   |   |-- incidents/   <- Operational incidents
    |   |   |   |   |-- audit_logs/  <- Append-only audit trail
    |   |   |   |   `-- traceability/ <- Lot, box, pallet and QR history
    |   |   |   `-- shared/          <- Exceptions, responses, files, security
    |   |   `-- resources/
    |   |       `-- application.properties
    |   `-- test/
    |-- pom.xml
    `-- README.md

## Contributing

1. Fork
2. New branch
3. Commit (Conventional Commits preferred)
4. Pull Request

Feedback, features & issues welcome!

## License

Apache License 2.0 - free for personal and commercial use.