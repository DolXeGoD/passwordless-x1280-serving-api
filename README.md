# Passwordless Authentication API Documentation

## Base URL
```
http://your-server:8080
```

## Common Response Structure

모든 API 응답은 다음과 같은 공통 구조를 따릅니다:

```json
{
  "result": true,
  "msg": "Success message or error description",
  "code": "Response code",
  "data": { /* Response-specific data */ }
}
```

### Response Fields
- **result** (boolean): 요청 성공 여부 (true: 성공, false: 실패)
- **msg** (string): 성공 또는 에러 메시지
- **code** (string): X1280 서버 응답 코드 (성공 시 "000.0")
- **data** (object): API별 응답 데이터 (구조는 각 API 참조)

---

## API Endpoints

### 1. Check User Status (사용자 등록 여부 확인)

사용자가 Passwordless 인증에 등록되어 있는지 확인합니다.

**Endpoint**
```
GET /api/passwordless/status
```

**Request Parameters**
- **userId** (string, required): 확인할 사용자 ID

**Request Example**
```bash
curl -X GET "http://localhost:8080/api/passwordless/status?userId=user123"
```

**Response (Success)**
```json
{
  "result": true,
  "msg": "User status retrieved",
  "code": "000.0",
  "data": {
    "exist": true
  }
}
```

**Response Fields**
- **data.exist** (boolean): 사용자 등록 여부 (true: 등록됨, false: 미등록)

---

### 2. Register User (사용자 등록)

새로운 사용자를 Passwordless 인증 시스템에 등록합니다.

**Endpoint**
```
POST /api/passwordless/register
```

**Request Parameters**
- **userId** (string, required): 등록할 사용자 ID

**Request Example**
```bash
curl -X POST "http://localhost:8080/api/passwordless/register?userId=user123"
```

**Response (Success)**
```json
{
  "result": true,
  "msg": "User registered successfully",
  "code": "000.0",
  "data": {
    "qr": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUg...",
    "corpId": "corp-12345",
    "registerKey": "reg-key-abc123",
    "terms": 180,
    "serverUrl": "https://auth.example.com",
    "pushConnectorUrl": "https://push.example.com",
    "pushConnectorToken": "push-token-xyz",
    "userId": "user123"
  }
}
```

**Response Fields**
- **data.qr** (string): QR 코드 이미지 (Base64 인코딩)
- **data.corpId** (string): 패스워드리스 서비스 ID
- **data.registerKey** (string): 등록 키
- **data.terms** (integer): 유효 기간 (초)
- **data.serverUrl** (string): 인증 서버 URL
- **data.pushConnectorUrl** (string): 푸시 알림 서버 URL
- **data.pushConnectorToken** (string): 푸시 알림 토큰
- **data.userId** (string): 사용자 ID

---

### 3. Trigger Login (로그인 인증 요청)

사용자의 모바일 앱으로 로그인 인증 요청을 전송합니다.

**Endpoint**
```
POST /api/passwordless/login-trigger
```

**Request Parameters**
- **userId** (string, required): 로그인할 사용자 ID
- **ip** (string, required): 사용자의 클라이언트 IP 주소

**Request Example**
```bash
curl -X POST "http://localhost:8080/api/passwordless/login-trigger?userId=user123&ip=192.168.1.100"
```

**Response (Success)**
```json
{
  "result": true,
  "msg": "Login request sent",
  "code": "000.0",
  "data": {
    "term": 180,
    "pushConnectorUrl": "https://push.example.com",
    "pushConnectorToken": "push-token-xyz",
    "servicePassword": "sp-abc123def456",
    "userId": "user123",
    "sessionId": "1737360000000_sessionId"
  }
}
```

**Response Fields**
- **data.term** (integer): 인증 유효 기간 (초)
- **data.pushConnectorUrl** (string): 푸시 알림 서버 URL
- **data.pushConnectorToken** (string): 푸시 알림 토큰
- **data.servicePassword** (string): 서비스 비밀번호 (인증 검증용)
- **data.userId** (string): 사용자 ID
- **data.sessionId** (string): 세션 ID (결과 확인용)

> **참고: `iv` 필드 (사용하지 않음)**
>
> 서빙 API는 이 요청을 처리하면서 X1280 서버의 `getTokenForOneTime`을 호출합니다. X1280 서버 1.1.6부터 이 응답에 `iv` 필드가 추가되었습니다.
>
> - `iv`는 서빙 API 내부에서만 받으며, **위 응답에는 포함되지 않습니다.** 클라이언트에서 다룰 값이 아닙니다.
> - 현재 X1280 서버는 빈 문자열(`""`)을 보내며, 일회용 토큰 복호화는 기존처럼 서버 키를 IV로 사용합니다.
> - 값이 채워져 오면 서빙 API가 경고 로그를 남깁니다. 이 경우 서빙 API의 복호화 로직을 갱신해야 합니다.

---

### 4. Check Result (인증 결과 확인)

로그인 인증 요청의 결과를 확인합니다.

**Endpoint**
```
GET /api/passwordless/result
```

**Request Parameters**
- **userId** (string, required): 사용자 ID
- **sessionId** (string, required): 로그인 트리거 시 받은 세션 ID

**Request Example**
```bash
curl -X GET "http://localhost:8080/api/passwordless/result?userId=user123&sessionId=1737360000000_sessionId"
```

**Response (Success - Authenticated)**
```json
{
  "result": true,
  "msg": "Authentication successful",
  "code": "000.0",
  "data": {
    "auth": "Y",
    "userId": "user123",
    "hash": "a1b2c3d4e5f6..."
  }
}
```

**Response (Pending)**
```json
{
  "result": true,
  "msg": "OK.",
  "code": "000.0",
  "data": {
    "auth": "W",
    "userId": "user123",
    "hash": "c0e004e56dca558b..."
  }
}
```

**Response (Expired - 유효 시간 경과)**
```json
{
  "result": false,
  "msg": "unknown server error.:no transaction error",
  "code": "000.1",
  "data": null
}
```

**Response Fields**
- **data.auth** (string): 인증 상태
  - `"Y"`: 인증 완료. **이 값일 때만 로그인 성공으로 처리하세요.**
  - `"C"`: 취소됨. 폴링을 멈추고 실패로 처리하세요.
  - 그 외 (`"W"` 등): 승인 대기 중. 계속 폴링하세요. 실제 대기 응답은 `"W"`로 옵니다.
- **data.userId** (string): 사용자 ID
- **data.hash** (string): 인증 해시값

> **주의: `hash`로 성공 여부를 판단하지 마세요**
>
> `hash`는 승인 대기(`"W"`) 상태에서도 값이 채워져 옵니다. `hash`가 있다고 성공으로 처리하면 사용자가 앱에서 승인하기 전에 로그인이 통과됩니다. 성공 여부는 반드시 `data.auth == "Y"`로만 판단하세요.
>
> 로그인 요청의 유효 시간(`term`, 현재 60초)이 지나면 위 Expired 응답이 옵니다. 이 경우 시간초과로 처리하세요.

---

### 5. Cancel Authentication (인증 취소)

진행 중인 인증 요청을 취소합니다.

**Endpoint**
```
POST /api/passwordless/cancel
```

**Request Parameters**
- **userId** (string, required): 사용자 ID
- **sessionId** (string, required): 취소할 세션 ID

**Request Example**
```bash
curl -X POST "http://localhost:8080/api/passwordless/cancel?userId=user123&sessionId=1737360000000_sessionId"
```

**Response (Success)**
```json
{
  "result": true,
  "msg": "Authentication cancelled",
  "code": "000.0",
  "data": {}
}
```

---

### 6. Withdraw User (사용자 탈퇴)

사용자를 Passwordless 인증 시스템에서 탈퇴시킵니다.

**Endpoint**
```
POST /api/passwordless/withdrawal
```

**Request Parameters**
- **userId** (string, required): 탈퇴할 사용자 ID

**Request Example**
```bash
curl -X POST "http://localhost:8080/api/passwordless/withdrawal?userId=user123"
```

**Response (Success)**
```json
{
  "result": true,
  "msg": "User withdrawn successfully",
  "code": "000.0",
  "data": {}
}
```

---

## Authentication Flow

### 1. User Registration Flow
```
1. Client → POST /api/passwordless/register?userId=user123
2. Server → X1280 Server (회원 등록 요청)
3. Server ← X1280 Server (QR 코드 및 등록 정보)
4. Client ← Server (QR 코드 제공)
5. User scans QR code with mobile app
6. Mobile app registers device
```

### 2. Login Flow
```
1. Client → POST /api/passwordless/login-trigger?userId=user123&ip=x.x.x.x
2. Server → X1280 Server (로그인 요청 생성)
3. Server ← X1280 Server (세션 ID 및 서비스 비밀번호)
4. Client ← Server (세션 ID 반환)
5. X1280 Server → Mobile App (푸시 알림)
6. User approves on mobile app
7. Client → GET /api/passwordless/result?userId=user123&sessionId=xxx
8. Server → X1280 Server (인증 결과 조회)
9. Server ← X1280 Server (인증 해시값)
10. Client ← Server (인증 완료)
```
