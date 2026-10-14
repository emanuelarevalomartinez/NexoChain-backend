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
- Company-scoped users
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

Once the containers are running, open your browser and navigate to:

    http://localhost:2002/api/v1/swagger-ui.html

This will open the Swagger UI, where you can explore and test every endpoint directly.

### Stop the stack

    cd docker
    docker compose down

### View the app logs

    docker compose logs -f nexo-chain-app

### Rebuild after a dependency change

If you modify pom.xml, restart the app container so Maven re-resolves dependencies:

    docker compose restart nexo-chain-app

## Architecture & Routing

All API routes are prefixed with /api/v1.

| Route                       | Section         | Description                             |
| --------------------------- | --------------- | --------------------------------------- |
| /api/v1/swagger-ui.html     | Swagger UI      | Interactive API documentation           |
| /api/v1/api-docs            | OpenAPI JSON    | Raw OpenAPI specification               |
| /api/v1/auth/**             | Authentication  | Register, login, refresh tokens         |
| /api/v1/users/**            | User Management | User CRUD, lookup by email or full name |

Note: Swagger UI is the fastest way to explore the API without writing any client code.
Note: All authenticated endpoints require a Bearer token obtained from the login endpoint.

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
    |-- nexo-chain-db/               <- PostgreSQL data (auto-generated)
    |-- src/
    |   |-- main/
    |   |   |-- java/com/nexo_chain/
    |   |   |   |-- config/          <- Security, JWT, beans
    |   |   |   |-- modules/
    |   |   |   |   |-- auth/        <- Login, register, refresh
    |   |   |   |   `-- users/       <- User CRUD
    |   |   |   `-- shared/          <- Exceptions, responses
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