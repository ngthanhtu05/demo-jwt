# Demo JWT Spring Boot

Demo REST API JWT đơn giản với Spring Boot 3, Spring Security 6, Spring Data JPA và H2.

## Chạy dự án

```bash
./mvnw spring-boot:run
```

Trên Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

API chạy tại `http://localhost:8080`.

H2 Console: `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:mem:demo_jwt_db`
- Username: `sa`
- Password: để trống

## API chính

### Đăng ký

```http
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "fullName": "Nguyen Van A",
  "email": "user@example.com",
  "password": "123456"
}
```

### Đăng nhập

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "123456"
}
```

Response có `accessToken`, `refreshToken`, `tokenType`, `accessTokenExpiresInMs`, `refreshTokenExpiresInMs`.

### Lấy user hiện tại

```http
GET http://localhost:8080/api/users/me
Authorization: Bearer <accessToken>
```

### Làm mới access token

```http
POST http://localhost:8080/api/auth/refresh-token
Content-Type: application/json

{
  "refreshToken": "<refreshToken>"
}
```

### Logout

```http
POST http://localhost:8080/api/auth/logout
Content-Type: application/json

{
  "refreshToken": "<refreshToken>"
}
```

## Cấu hình JWT

Trong `src/main/resources/application.properties`:

```properties
app.jwt.secret=demo-jwt-secret-key-for-learning-only-change-in-production-2026
app.jwt.access-token-expiration-ms=900000
app.jwt.refresh-token-expiration-ms=604800000
```

## Cấu trúc code

```text
src/main/java/com/example/demojwt
├── config
├── controller
├── dto
├── entity
├── exception
├── repository
├── security
└── service
```
