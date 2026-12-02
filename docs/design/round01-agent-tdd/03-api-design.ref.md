## 3. API 설계 (ref)

> 근거: `00-quest.md`, `01-requirements.ref.md`.
> `01`의 1-4 질문은 아직 결정 전이라, review에 적은 **추천안을 임시로 적용**했다. (⚠️ 표시) 결정되면 맞춰 수정한다.

## 1. 유스케이스

| # | 유스케이스 | 행위자 | 인증 | 결과 |
|---|---|---|---|---|
| UC-1 | 회원가입 | 비회원 | X | 계정 생성 |
| UC-2 | 내 정보 조회 | 회원 | O | 본인 정보(이름 마스킹) |
| UC-3 | 비밀번호 변경 | 회원 | O | 비밀번호 해시 교체 |

> "사용자 식별(인증)"은 유스케이스가 아니라 **UC-2, UC-3의 사전 조건**이다. 그래서 API 목록이 아니라 아래 공통 규약으로 정의한다.

## 2. 공통 규약

### 2-1. 인증 헤더 (인증 필요 API 공통)
| 헤더 | 설명 |
|---|---|
| `X-Commerce-LoginId` ⚠️ | 로그인 ID |
| `X-Commerce-LoginPw` ⚠️ | 비밀번호(평문, HTTPS 전제) |

- 헤더가 없거나, ID가 없거나, 비밀번호가 틀리면 모두 **같은 401 응답**을 준다(계정 열거 방지).
- 대상 유저는 URI가 아니라 **헤더로 인증된 본인**으로 정한다. 그래서 경로에 userId가 없다(`/me`).

### 2-2. 응답 포맷 (템플릿 `ApiResponse`)
```json
// 성공
{ "meta": { "result": "SUCCESS", "errorCode": null, "message": null }, "data": { ... } }
// 실패
{ "meta": { "result": "FAIL", "errorCode": "Bad Request", "message": "비밀번호는 8~16자여야 합니다." }, "data": null }
```

### 2-3. 에러 상태 코드
| 상태 | 언제 |
|---|---|
| 400 Bad Request | 입력 형식/규칙 위반, 기존 비밀번호 불일치 ⚠️, 새 비밀번호 = 현재 비밀번호 |
| 401 Unauthorized | 인증 헤더 누락 / 인증 실패 |
| 409 Conflict | 이미 존재하는 로그인 ID |
| 500 | 그 외 서버 오류 |

## 3. API 상세

### 3-1. 회원가입 — `POST /api/v1/users`
- 인증: 불필요
- Request Body
```json
{
  "loginId": "commerce01",
  "password": "Abcd1234!",
  "name": "홍길동",
  "birthDate": "1995-03-21",
  "email": "user@example.com"
}
```
- Response `201 Created`
```json
{ "loginId": "commerce01", "name": "홍길동", "birthDate": "1995-03-21", "email": "user@example.com" }
```
  - 비밀번호는 응답에 절대 포함하지 않는다.
- 에러
  | 상태 | 케이스 |
  |---|---|
  | 400 | 필드 누락, 로그인 ID 형식, 이름/이메일/생년월일 형식, 비밀번호 규칙(길이·문자·생년월일 포함) |
  | 409 | 로그인 ID 중복 (동시 가입 race 포함 → DB unique 위반도 409로 변환) |
- 멱등성: 멱등하지 않다. 같은 요청을 두 번 보내면 두 번째는 409.

### 3-2. 내 정보 조회 — `GET /api/v1/users/me`
- 인증: 필요 (2-1 헤더)
- Request Body: 없음
- Response `200 OK`
```json
{ "loginId": "commerce01", "name": "홍길*", "birthDate": "1995-03-21", "email": "user@example.com" }
```
- 에러: 401
- 멱등성: 조회라 멱등(안전한 메서드)

### 3-3. 비밀번호 변경 — `PUT /api/v1/users/password`
- 인증: 필요 (2-1 헤더)
- Request Body
```json
{ "currentPassword": "Abcd1234!", "newPassword": "Xyz98765@" }
```
- Response `200 OK`, data 없음 (또는 `204 No Content`)
- 에러
  | 상태 | 케이스 |
  |---|---|
  | 401 | 인증 실패 |
  | 400 | `currentPassword` 불일치 ⚠️, 새 비밀번호 규칙 위반, 새 비밀번호 = 현재 비밀번호 |
- 멱등성: 같은 요청을 다시 보내면 첫 번째 요청으로 이미 비밀번호가 바뀌어서, 두 번째는 헤더 인증에서 401. **결과 상태는 같지만 응답이 다르다.**
- 메서드: 원문이 `PUT`. "비밀번호라는 하위 리소스를 통째로 교체"로 해석하면 PUT이 자연스럽다.

## 4. 검토했지만 만들지 않은 API

| 후보 | 제외 이유 |
|---|---|
| ID 중복 확인 API (`GET /users/exists?loginId=`) | 원문에 없음. 누구나 호출 가능해서 **가입된 ID를 수집하는 데 악용**될 수 있음. 넣는다면 rate limit이 필요. 중복은 가입 시 409로 충분 |
| 비밀번호 조회 API | 단방향 해시라서 **원문을 알 수 없고, 조회할 수도 없어야 한다.** 분실은 "재설정" 흐름으로 처리(범위 밖) |
| `GET /users/{id}` | 다른 유저를 지정할 수 있는 경로라 "타 유저 정보 접근 불가"와 충돌 → `/me` |
