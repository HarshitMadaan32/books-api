# Books & Authors API

Full-stack library catalog application with a Spring Boot REST API, PostgreSQL database, and React frontend.

## Stack

- **Backend:** Java 17, Spring Boot, Spring Security, Spring Data JPA, Hibernate, PostgreSQL
- **Auth:** Stateless JWT stored in `HttpOnly` cookies (with Bearer token fallback) and BCrypt password hashing
- **Frontend:** React, Vite
- **Infrastructure:** Docker, Docker Compose

## Architecture

```mermaid
flowchart LR
    User["Browser"] --> React["React + Vite (localhost:5173)"]
    React -- "fetch (credentials: include)" --> Filter["CORS + JwtAuthenticationFilter"]

    subgraph Backend["Spring Boot API"]
        Filter --> AuthCtrl["UserController"]
        Filter --> BookCtrl["BookController"]
        Filter --> AuthorCtrl["AuthorController"]
        AuthCtrl --> Services["Services"]
        BookCtrl --> Services
        AuthorCtrl --> Services
        Services --> Repos["JPA Repositories"]
    end

    Repos --> DB[("PostgreSQL 16 (library_db)")]
```

## Auth & Request Flow

```mermaid
sequenceDiagram
    actor User
    participant React
    participant Filter as JwtAuthenticationFilter
    participant API as Controllers / Services
    participant DB as PostgreSQL

    User->>React: Submit login form
    React->>API: POST /api/v1/auth/login
    API->>DB: Verify username & BCrypt password
    DB-->>API: UserEntity
    API-->>React: 200 OK + Set-Cookie: jwt (HttpOnly, SameSite=Lax) + {username, roles}

    React->>API: GET /api/v1/auth/me
    API->>Filter: Validate JWT cookie
    Filter-->>API: Authentication
    API-->>React: 200 OK {username, roles}

    React->>API: GET /books?page=0&size=5
    API->>Filter: Validate JWT cookie
    API->>DB: Fetch paginated books
    DB-->>API: Page of BookEntity
    API-->>React: 200 OK Page of BookDto

    User->>React: Click Sign out
    React->>API: POST /api/v1/auth/logout
    API-->>React: 204 No Content + Set-Cookie: jwt= (Max-Age=0)
```

## Database Schema

```mermaid
erDiagram
    authors ||--o{ books : "writes"

    authors {
        bigint id PK
        varchar name
        integer age
    }

    books {
        varchar isbn PK
        varchar title
        bigint author_id FK
    }

    users {
        varchar username PK
        varchar password
        varchar role
    }
```

## API Endpoints

| Method | Path | Access | Notes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Public | Creates a `USER` account |
| `POST` | `/api/v1/auth/login` | Public | Sets `HttpOnly` `jwt` cookie |
| `GET` | `/api/v1/auth/me` | Authenticated | Returns `{username, roles}` or `401` |
| `POST` | `/api/v1/auth/logout` | Public | Clears the `jwt` cookie |
| `GET` | `/books` | `USER`, `ADMIN` | Paginated (`?page=0&size=5`) |
| `GET` | `/books/{isbn}` | `USER`, `ADMIN` | Fetch single book |
| `PUT` | `/books/{isbn}` | `ADMIN` | Create (`201`) or update (`200`) book |
| `PATCH` | `/books/{isbn}` | `ADMIN` | Partial update |
| `DELETE` | `/books/{isbn}` | `ADMIN` | Delete book |
| `GET` | `/authors` | `USER`, `ADMIN` | List all authors |
| `GET` | `/authors/{id}` | `USER`, `ADMIN` | Fetch single author |
| `POST` | `/authors` | `ADMIN` | Create author |
| `PUT` | `/authors/{id}` | `ADMIN` | Full update |
| `PATCH` | `/authors/{id}` | `ADMIN` | Partial update |
| `DELETE` | `/authors/{id}` | `ADMIN` | Delete author |

## Running Locally

### 1. Database (PostgreSQL)

From `database/` (using credentials in `database/.env`):

```sh
docker compose up -d postgres-db
```

### 2. Backend (Spring Boot)

```sh
cd database
./mvnw spring-boot:run
```

Make sure `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` are set in your environment.

### 3. Frontend (React + Vite)

```sh
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. If your backend runs on port `8081` instead of `8080`, create `frontend/.env` with:

```env
VITE_API_URL=http://localhost:8081
```

## Promoting a User to ADMIN

Self-registration defaults to `USER`. To grant `ADMIN` permissions in PostgreSQL:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
```

Sign out and sign back in so the updated role is included in a fresh JWT.
