# Demo JWT Access Token & Refresh Token

Demo này dùng Java 21, Spring Boot 3, Spring Security 6, Spring Data JPA, H2/MySQL, Lombok, Maven và thư viện `jjwt`.

## Tổng quan kiến trúc

Luồng chính:

1. Client gọi `POST /api/auth/login` với email/password.
2. Server kiểm tra password bằng `BCryptPasswordEncoder`.
3. Nếu đúng, server trả về `accessToken` ngắn hạn và `refreshToken` dài hạn.
4. Access token được gửi trong header `Authorization: Bearer <token>` khi gọi API protected.
5. `JwtAuthenticationFilter` đọc access token, verify chữ ký, lấy email, load user từ database rồi set authentication cho Spring Security.
6. Khi access token hết hạn, client gọi `POST /api/auth/refresh-token` bằng refresh token.
7. Refresh token được lưu trong bảng `refresh_tokens`; logout sẽ thu hồi refresh token đó.

## Cấu trúc thư mục

```text
src/main/java/com/example/demojwt
├── config
│   └── SecurityConfig.java
├── controller
│   ├── AdminController.java
│   ├── AuthController.java
│   ├── PageController.java
│   └── UserController.java
├── dto
│   ├── request
│   │   ├── LoginRequest.java
│   │   ├── LogoutRequest.java
│   │   ├── RefreshTokenRequest.java
│   │   └── RegisterRequest.java
│   └── response
│       ├── AuthResponse.java
│       ├── ErrorResponse.java
│       ├── MessageResponse.java
│       └── UserResponse.java
├── entity
│   ├── AppUser.java
│   ├── RefreshToken.java
│   └── Role.java
├── exception
│   ├── ApiException.java
│   └── GlobalExceptionHandler.java
├── repository
│   ├── RefreshTokenRepository.java
│   └── UserRepository.java
├── security
│   ├── CustomUserDetailsService.java
│   ├── JwtAuthenticationFilter.java
│   └── JwtService.java
└── service
    ├── AuthService.java
    ├── RefreshTokenService.java
    └── UserService.java
```

## Vai trò các nhóm file

- `config`: cấu hình Spring Security, rule phân quyền, stateless session, password encoder, JWT filter.
- `controller`: khai báo endpoint REST và trang Thymeleaf `/`.
- `dto/request`: object nhận JSON request từ client.
- `dto/response`: object trả JSON response cho client.
- `entity`: mapping database cho user, role và refresh token.
- `repository`: Spring Data JPA query database.
- `service`: xử lý nghiệp vụ đăng ký, đăng nhập, cấp token, refresh token, logout.
- `security`: xử lý JWT, load user cho Spring Security, filter đọc Bearer token.
- `exception`: gom lỗi về một format JSON dễ đọc.

## Chạy project

```bash
mvn spring-boot:run
```

Mặc định dùng H2 in-memory database:

- App: `http://localhost:8080`
- H2 console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:demo_jwt_db`
- Username: `sa`
- Password: để trống

## API

### 1. Register USER

`POST http://localhost:8080/api/auth/register`

```json
{
  "fullName": "Nguyen User",
  "email": "user@example.com",
  "password": "123456",
  "role": "USER"
}
```

### 2. Register ADMIN

`POST http://localhost:8080/api/auth/register`

```json
{
  "fullName": "Nguyen Admin",
  "email": "admin@example.com",
  "password": "123456",
  "role": "ADMIN"
}
```

### 3. Login

`POST http://localhost:8080/api/auth/login`

```json
{
  "email": "user@example.com",
  "password": "123456"
}
```

Response có dạng:

```json
{
  "accessToken": "...",
  "refreshToken": "...",
  "tokenType": "Bearer",
  "accessTokenExpiresInMs": 900000,
  "refreshTokenExpiresInMs": 604800000
}
```

### 4. Gọi API user

`GET http://localhost:8080/api/users/me`

Header:

```text
Authorization: Bearer <accessToken>
```

### 5. Gọi API admin

`GET http://localhost:8080/api/admin/dashboard`

Header:

```text
Authorization: Bearer <accessToken>
```

USER sẽ nhận `403 Forbidden`. ADMIN sẽ gọi thành công.

### 6. Refresh token

`POST http://localhost:8080/api/auth/refresh-token`

```json
{
  "refreshToken": "<refreshToken>"
}
```

### 7. Logout

`POST http://localhost:8080/api/auth/logout`

```json
{
  "refreshToken": "<refreshToken>"
}
```

Sau logout, dùng lại refresh token cũ để gọi `/api/auth/refresh-token` sẽ nhận lỗi `Refresh token đã bị thu hồi`.

## Thứ tự test bằng Postman

1. Register USER.
2. Register ADMIN.
3. Login USER.
4. Copy `accessToken` của USER.
5. Gọi `GET /api/users/me`.
6. Gọi `GET /api/admin/dashboard` bằng USER để thấy lỗi `403`.
7. Login ADMIN.
8. Gọi `GET /api/admin/dashboard` bằng ADMIN.
9. Test refresh token bằng `POST /api/auth/refresh-token`.
10. Test logout bằng `POST /api/auth/logout`.
11. Sau logout, dùng refresh token cũ để refresh và thấy lỗi.

## Lỗi thường gặp

- `401 Unauthorized`: thiếu header `Authorization`, token sai format, token hết hạn hoặc token bị sửa.
- `403 Forbidden`: đã đăng nhập nhưng role không đủ quyền, ví dụ USER gọi API ADMIN.
- `Email đã được sử dụng`: đang dùng H2 in-memory nhưng app chưa restart, email đó đã được insert trong session hiện tại.
- `JSON không hợp lệ`: role phải là `USER` hoặc `ADMIN`.
- `WeakKeyException`: JWT secret quá ngắn. Secret trong `application.properties` phải đủ dài cho HS256.
- Không vào được H2 console: kiểm tra JDBC URL là `jdbc:h2:mem:demo_jwt_db` và password để trống.
