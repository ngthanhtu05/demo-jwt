# Huong Dan Thuc Hanh Demo JWT Bang Postman

File nay huong dan ban chay va test du an Spring Boot JWT bang Postman theo dung flow:

1. Dang ky tai khoan
2. Dang nhap lay `accessToken` va `refreshToken`
3. Goi API can dang nhap bang Bearer token
4. Cap lai access token bang refresh token
5. Logout va thu lai refresh token da bi revoke

---

## 1. Chay ung dung

Truoc khi chay app, dam bao MySQL local dang chay voi thong tin:

| Thanh phan | Gia tri |
| --- | --- |
| Host | `localhost` |
| Port | `3306` |
| Database | `jwt` |
| Username | `root` |
| Password | `123456` |

Database `jwt` se duoc tao tu dong neu user `root` co quyen tao database.
Cac gia tri nay nam trong file `.env`. Neu doi password MySQL, sua `DB_PASSWORD` trong `.env`.

Mo terminal tai thu muc project:

```powershell
cd D:\Projects\demo\demo-jwt
.\mvnw.cmd spring-boot:run
```

Mac/Linux:

```bash
./mvnw spring-boot:run
```

Sau khi chay thanh cong, API se nam tai:

```text
http://localhost:8080
```

Tom tat cau hinh dang dung:

| Thanh phan | Gia tri |
| --- | --- |
| Base URL | `http://localhost:8080` |
| Database | `MySQL` |
| Database name | `jwt` |
| JDBC URL | `jdbc:mysql://localhost:3306/jwt` |
| Username | `root` |
| Password | `123456` |

---

## 2. Tao Postman Environment

Trong Postman:

1. Chon **Environments**.
2. Bam **Create Environment**.
3. Dat ten: `demo-jwt-local`.
4. Them cac bien sau:

| Variable | Initial value | Current value |
| --- | --- | --- |
| `baseUrl` | `http://localhost:8080` | `http://localhost:8080` |
| `email` | `user@example.com` | `user@example.com` |
| `password` | `User@1234` | `User@1234` |
| `accessToken` |  |  |
| `refreshToken` |  |  |

Sau do chon environment `demo-jwt-local` o goc tren ben phai cua Postman.

---

## 3. Tao Collection

Tao collection moi ten:

```text
Demo JWT Flow
```

Trong collection nay, tao cac request theo thu tu ben duoi.

---

## 4. Request 1 - Register

Dung request nay de tao user moi.

<table>
  <tbody>
    <tr>
      <td>Method</td>
      <td><code>POST</code></td>
    </tr>
    <tr>
      <td>URL</td>
      <td><code>{{baseUrl}}/api/auth/register</code></td>
    </tr>
    <tr>
      <td>Body</td>
      <td><code>raw JSON</code></td>
    </tr>
  </tbody>
</table>

Tab **Headers**:

| Key | Value |
| --- | --- |
| `Content-Type` | `application/json` |

Tab **Body** -> **raw** -> **JSON**:

```json
{
  "fullName": "Demo User",
  "email": "{{email}}",
  "password": "{{password}}"
}
```

Ket qua mong doi:

```http
201 Created
```

Vi du response:

```json
{
  "message": "Dang ky tai khoan thanh cong"
}
```

Luu y: Neu chay lai request nay voi cung email, API se tra ve `400 Bad Request` vi email da ton tai.

---

## 5. Request 2 - Login

Dung request nay de dang nhap va lay token.

<table>
  <tbody>
    <tr>
      <td>Method</td>
      <td><code>POST</code></td>
    </tr>
    <tr>
      <td>URL</td>
      <td><code>{{baseUrl}}/api/auth/login</code></td>
    </tr>
    <tr>
      <td>Body</td>
      <td><code>raw JSON</code></td>
    </tr>
  </tbody>
</table>

Tab **Headers**:

| Key | Value |
| --- | --- |
| `Content-Type` | `application/json` |

Tab **Body** -> **raw** -> **JSON**:

```json
{
  "email": "{{email}}",
  "password": "{{password}}"
}
```

Ket qua mong doi:

```http
200 OK
```

Vi du response:

```json
{
  "accessToken": "eyJhbGciOiJIUzM4NCJ9...",
  "refreshToken": "uuid.uuid",
  "tokenType": "Bearer",
  "accessTokenExpiresInMs": 900000,
  "refreshTokenExpiresInMs": 604800000
}
```

### Tu dong luu token trong Postman

Trong request **Login**, mo tab **Tests** va dan script nay:

```javascript
pm.test("Login thanh cong", function () {
  pm.response.to.have.status(200);
});

const body = pm.response.json();

pm.environment.set("accessToken", body.accessToken);
pm.environment.set("refreshToken", body.refreshToken);

pm.test("Da luu accessToken va refreshToken", function () {
  pm.expect(pm.environment.get("accessToken")).to.not.be.empty;
  pm.expect(pm.environment.get("refreshToken")).to.not.be.empty;
});
```

Sau khi bam **Send**, kiem tra environment se thay `accessToken` va `refreshToken` duoc dien tu dong.

---

## 6. Request 3 - Get Current User

Dung request nay de test API can dang nhap.

<table>
  <tbody>
    <tr>
      <td>Method</td>
      <td><code>GET</code></td>
    </tr>
    <tr>
      <td>URL</td>
      <td><code>{{baseUrl}}/api/users/me</code></td>
    </tr>
  </tbody>
</table>

Tab **Authorization**:

| Field | Value |
| --- | --- |
| Type | `Bearer Token` |
| Token | `{{accessToken}}` |

Hoac dung tab **Headers**:

| Key | Value |
| --- | --- |
| `Authorization` | `Bearer {{accessToken}}` |

Ket qua mong doi:

```http
200 OK
```

Vi du response:

```json
{
  "id": 1,
  "fullName": "Demo User",
  "email": "user@example.com",
  "role": "USER"
}
```

Neu khong gui token hoac token sai, API se tra ve:

```http
401 Unauthorized
```

---

## 7. Request 4 - Refresh Token

Dung request nay de lay access token moi bang refresh token hien tai.

<table>
  <tbody>
    <tr>
      <td>Method</td>
      <td><code>POST</code></td>
    </tr>
    <tr>
      <td>URL</td>
      <td><code>{{baseUrl}}/api/auth/refresh-token</code></td>
    </tr>
    <tr>
      <td>Body</td>
      <td><code>raw JSON</code></td>
    </tr>
  </tbody>
</table>

Tab **Headers**:

| Key | Value |
| --- | --- |
| `Content-Type` | `application/json` |

Tab **Body** -> **raw** -> **JSON**:

```json
{
  "refreshToken": "{{refreshToken}}"
}
```

Ket qua mong doi:

```http
200 OK
```

Vi du response:

```json
{
  "accessToken": "eyJhbGciOiJIUzM4NCJ9...",
  "refreshToken": "uuid.uuid",
  "tokenType": "Bearer",
  "accessTokenExpiresInMs": 900000,
  "refreshTokenExpiresInMs": 604800000
}
```

Trong request **Refresh Token**, mo tab **Tests** va dan script nay de cap nhat `accessToken` moi:

```javascript
pm.test("Refresh token thanh cong", function () {
  pm.response.to.have.status(200);
});

const body = pm.response.json();
pm.environment.set("accessToken", body.accessToken);
pm.environment.set("refreshToken", body.refreshToken);
```

Sau do goi lai request **Get Current User** de kiem tra access token moi van hoat dong.

---

## 8. Request 5 - Logout

Dung request nay de revoke refresh token.

<table>
  <tbody>
    <tr>
      <td>Method</td>
      <td><code>POST</code></td>
    </tr>
    <tr>
      <td>URL</td>
      <td><code>{{baseUrl}}/api/auth/logout</code></td>
    </tr>
    <tr>
      <td>Body</td>
      <td><code>raw JSON</code></td>
    </tr>
  </tbody>
</table>

Tab **Headers**:

| Key | Value |
| --- | --- |
| `Content-Type` | `application/json` |

Tab **Body** -> **raw** -> **JSON**:

```json
{
  "refreshToken": "{{refreshToken}}"
}
```

Ket qua mong doi:

```http
200 OK
```

Vi du response:

```json
{
  "message": "Logout thanh cong. Refresh token da bi thu hoi"
}
```

Sau khi logout, goi lai request **Refresh Token** voi refresh token cu. Ket qua mong doi:

```http
400 Bad Request
```

---

## 9. Flow thuc hanh nhanh

Chay theo dung thu tu:

1. **Register** -> Tao user.
2. **Login** -> Luu `accessToken`, `refreshToken`.
3. **Get Current User** -> Kiem tra Bearer access token.
4. **Refresh Token** -> Cap access token moi.
5. **Get Current User** -> Kiem tra access token moi.
6. **Logout** -> Revoke refresh token.
7. **Refresh Token** lai -> Xac nhan refresh token da bi revoke.

---

## 10. Cac loi thuong gap

| Loi | Nguyen nhan | Cach xu ly |
| --- | --- | --- |
| `401 Unauthorized` khi goi `/api/users/me` | Chua gui access token, token sai, hoac token het han | Login lai, copy dung `accessToken`, gui header `Authorization: Bearer {{accessToken}}` |
| `400 Bad Request` khi register | Email da ton tai hoac body khong hop le | Doi email khac hoac kiem tra JSON body |
| `400 Bad Request` khi refresh token | Refresh token sai, het han, hoac da logout | Login lai de lay refresh token moi |
| Postman khong thay bien `{{accessToken}}` | Chua chon environment hoac chua chay Login Tests script | Chon `demo-jwt-local`, goi lai request Login |
| Khong ket noi duoc API | App Spring Boot chua chay hoac sai port | Chay `.\mvnw.cmd spring-boot:run`, kiem tra port `8080` |
| App khong start duoc vi database | MySQL chua chay, sai password, hoac user `root` khong co quyen tao database | Chay MySQL, kiem tra password `123456`, tao database `jwt` thu cong neu can |

---

## 11. Mau Error Response

Khi co loi, API tra ve dang:

```json
{
  "timestamp": "2026-05-27T07:30:00.000",
  "status": 400,
  "error": "Bad Request",
  "message": "Thong bao loi",
  "path": "/api/auth/register"
}
```

---

## 12. Tom tat API

| Ten request | Method | URL | Can token |
| --- | --- | --- | --- |
| Register | `POST` | `{{baseUrl}}/api/auth/register` | Khong |
| Login | `POST` | `{{baseUrl}}/api/auth/login` | Khong |
| Get Current User | `GET` | `{{baseUrl}}/api/users/me` | Co, Bearer access token |
| Refresh Token | `POST` | `{{baseUrl}}/api/auth/refresh-token` | Khong, dung refresh token trong body |
| Logout | `POST` | `{{baseUrl}}/api/auth/logout` | Khong, dung refresh token trong body |
