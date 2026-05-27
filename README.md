# Demo JWT Spring Boot

Demo REST API JWT voi Spring Boot 3, Spring Security 6, Spring Data JPA va MySQL.

## Database

Ung dung chay voi MySQL local:

```env
DB_URL=jdbc:mysql://localhost:3306/jwt?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=123456
JPA_DDL_AUTO=update
```

Can dam bao MySQL dang chay va user `root` dung password `123456`.
Database `jwt` se duoc tao tu dong neu MySQL user co quyen tao database.

File `.env` chua cau hinh local va da duoc ignore bang `.gitignore`.
Khi can tao cau hinh moi, copy tu `.env.example` roi sua gia tri phu hop.

## Chay du an

Tren Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Mac/Linux:

```bash
./mvnw spring-boot:run
```

API chay tai:

```text
http://localhost:8080
```

## Test

Test tu dong dung H2 in-memory rieng trong `src/test/resources/application.properties`, nen `mvn test` khong can MySQL local.

```powershell
.\mvnw.cmd test
```

## API chinh

### Dang ky

```http
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "fullName": "Nguyen Van A",
  "email": "user@example.com",
  "password": "123456"
}
```

### Dang nhap

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "123456"
}
```

Response co `accessToken`, `refreshToken`, `tokenType`, `accessTokenExpiresInMs`, `refreshTokenExpiresInMs`.

### Lay user hien tai

```http
GET http://localhost:8080/api/users/me
Authorization: Bearer <accessToken>
```

### Lam moi access token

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

## Cau hinh JWT

Trong `.env`:

```env
JWT_SECRET=demo-jwt-secret-key-for-learning-only-change-in-production-2026
JWT_ACCESS_TOKEN_EXPIRATION_MS=900000
JWT_REFRESH_TOKEN_EXPIRATION_MS=604800000
```

## Cau truc code

```text
src/main/java/com/example/demojwt
|-- config
|-- controller
|-- dto
|-- entity
|-- exception
|-- repository
|-- security
`-- service
```
