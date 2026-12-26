# Link Shortener — Backend

Spring Boot REST API for the Link Shortener platform (Version 1).

## Tech Stack
- Java 17 or 21
- Spring Boot 3.x
- Spring Web, Spring Data JPA, Spring Security, Spring Mail, Validation
- MySQL
- Lombok
- JWT (jjwt)

## Features (V1)
- User registration with email + password (BCrypt hashed)
- Email verification after signup (`is_verified` gate)
- Forgot password / password reset via email token
- User login with JWT access token (stateless)
- Create short links (`POST /api/links`)
- List authenticated user's links (`GET /api/links`)
- Delete own links (`DELETE /api/links/{id}`)
- Public redirect (`GET /{shortCode}`) with click tracking
- Simple analytics summary (`GET /api/analytics/summary`)

## Prerequisites
- JDK 17 or 21
- MySQL 8.x running locally
- An SMTP server for emails (Mailpit recommended for dev)
- Maven (via `mvnw`)

## Configuration
Copy `src/main/resources/application.properties` and set:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/link_shortener
spring.datasource.username=root
spring.datasource.password=yourpassword

jwt.secret=your-256-bit-secret-key
jwt.expiration=86400000

spring.mail.host=localhost
spring.mail.port=1025
spring.mail.from=noreply@yourdomain.com

server.port=8080
spring.web.cors.allowed-origins=http://localhost:5173
```

## Run
```powershell
.\mvnw.cmd spring-boot:run
```

API base URL: `http://localhost:8080`

## Database Tables
- `users` — id, email, password, name, is_verified, created_at
- `links` — id, short_code, long_url, user_id, click_count, created_at
- `verification_tokens` — id, token, user_id, expiry_date, used
- `password_reset_tokens` — id, token, user_id, expiry_date, used
- `link_clicks` — id, link_id, clicked_at, ip_address, user_agent

## Project Status
V1 in development. See `agent.md` in the project root for full plan.