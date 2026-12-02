## 1. 유스케이스

### 1. 회원가입
### 2. 내 정보조회
### 3. 비밀번호 변경
### 4. 사용자 식별

## 2. API 설계
#### 1. 회원가입 
* 엔드 포인트 : POST /api/v1/register
* resquest : UserId, passwd, birthday, email
* response : 200 Or 400
#### 2. ID 중복검사
* 엔드 포인트 : GET /api/v1/duplicate
* request : Id, UserID
* response : 200 Or 400
#### 4. 내 정보 조회
* 엔드 포인트 : GET /api/v1/member/{id}
* request : Id, userId, passWd
* response : 200 or 400
#### 5. 비밀번호 조회
* 엔드 포인트 : GET /api/v1/passwd/{id}
* request : Id, userId
* response : passwd
#### 6. 비밀번호 변경
*  엔드포인트 : PATCH /api/v1/passwd/
* request : Id, userId, passwd
* response : 200 or 400
#### 7. 내 정보 식별 




