# SCIT Practice

Spring Boot 기반 행사 운영 API 프로젝트입니다. 사용자는 행사에 신청하고, 관리자는 신청을 승인/반려한 뒤 출석과 피드백을 관리할 수 있습니다. 운영 현황은 전체 대시보드와 행사별 대시보드 API로 확인합니다.

## 기술 스택

- Java 21
- Spring Boot 4.1.0
- Spring Web MVC
- Spring Data JPA
- Spring Security
- JWT
- PostgreSQL
- Lombok
- Springdoc OpenAPI / Swagger UI
- Gradle

## 주요 기능

### 인증

- 회원가입
- 로그인
- JWT Access Token 발급
- Access Token 재발급
- 로그아웃

현재 회원가입 API는 기본적으로 `USER` 권한 계정을 생성합니다. `ADMIN` 권한은 DB에서 별도로 부여해야 관리자 API를 테스트할 수 있습니다.

### 행사 관리

- ADMIN 행사 생성
- 전체 행사 목록 조회
- 행사 상세 조회
- ADMIN 행사 수정
- ADMIN 행사 삭제
- 삭제된 행사는 목록/상세 흐름에서 제외 또는 차단
- 행사 조회 응답에 승인된 신청자 수(`currentApplicationCount`) 반영

### 행사 신청

- USER 행사 신청
- 같은 사용자의 같은 행사 중복 신청 방지
- 삭제/마감/종료 행사 신청 방지
- ADMIN 신청자 목록 조회
- ADMIN 신청 승인
- ADMIN 신청 반려
- 승인 시 정원 초과 방지

신청 상태는 다음 값을 사용합니다.

```text
PENDING
APPROVED
REJECTED
```

### 출석 관리

- ADMIN이 승인된 신청자에 대해 출석/결석 처리
- `APPROVED` 상태의 신청만 출석 처리 가능
- 기존 출석 정보가 있으면 수정, 없으면 생성

출석 상태는 다음 값을 사용합니다.

```text
ATTENDED
ABSENT
```

### 피드백

- USER 피드백 작성
- 출석 처리된 사용자만 피드백 작성 가능
- 행사당 사용자 1명은 피드백 1회만 작성 가능
- ADMIN 행사별 피드백 목록 조회
- 만족도는 1~5점 범위

### 대시보드

- ADMIN 전체 대시보드 조회
- ADMIN 행사별 대시보드 조회
- 신청 수, 승인/대기/반려 수, 출석/결석 수, 출석률, 피드백 수, 평균 만족도 제공

## 디렉토리 구조

```text
src/main/java/scit/demo
├── _config
│   ├── SecurityConfig.java
│   ├── JwtAuthenticationFilter.java
│   ├── JwtAuthenticationEntryPoint.java
│   ├── CustomUserDetailsService.java
│   └── SwaggerConfig.java
├── login
│   ├── AuthController.java
│   ├── AuthService.java
│   ├── UserRepository.java
│   ├── AuthErrorCode.java
│   ├── entity
│   └── dto
├── event
│   ├── EventController.java
│   ├── EventService.java
│   ├── EventRepository.java
│   ├── entity
│   └── dto
├── eventapplication
│   ├── EventApplicationController.java
│   ├── EventApplicationService.java
│   ├── EventApplicationRepository.java
│   ├── ApplicationErrorCode.java
│   ├── entity
│   └── dto
├── attendance
│   ├── AttendanceController.java
│   ├── AttendanceService.java
│   ├── AttendanceRepository.java
│   ├── entity
│   └── dto
├── feedback
│   ├── FeedbackController.java
│   ├── FeedbackService.java
│   ├── FeedbackRepository.java
│   ├── entity
│   └── dto
├── dashboard
│   ├── DashboardController.java
│   ├── DashboardService.java
│   └── dto
├── exception
├── jwt
└── refreshtoken
```

## 실행 준비

### 1. 환경 변수 설정

프로젝트 루트에 `.env` 파일을 만들고 아래 값을 설정합니다.

```properties
POSTGRES_DB=
POSTGRES_USER=
POSTGRES_PASSWORD=

DB_HOST=
DB_PORT=
DB_NAME=
DB_USERNAME=
DB_PASSWORD=

JWT_SECRET=
JWT_ACCESS_EXPIRATION=
JWT_REFRESH_EXPIRATION=
```

`JWT_SECRET`은 HS256 서명에 사용할 수 있도록 충분히 긴 문자열을 사용합니다.

### 2. PostgreSQL 실행

```bash
docker compose -f docker/docker-compose.yml up -d
```

### 3. 애플리케이션 실행

```bash
./gradlew bootRun
```

로컬 Java 버전이 맞지 않으면 Java 21을 명시해서 실행합니다.

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew bootRun
```

기본 서버 포트는 `8080`입니다.

## Swagger

애플리케이션 실행 후 아래 주소에서 API를 확인할 수 있습니다.

```text
http://localhost:8080/swagger-ui.html
```

## API 요약

### 인증 API

| 기능 | Method | Endpoint | 권한 |
| --- | --- | --- | --- |
| 회원가입 | POST | `/api/auth/signup` | Public |
| 로그인 | POST | `/api/auth/login` | Public |
| 로그아웃 | POST | `/api/auth/logout` | Authenticated |
| 토큰 재발급 | POST | `/api/auth/reissue` | Public |

### 행사 API

| 기능 | Method | Endpoint | 권한 |
| --- | --- | --- | --- |
| 행사 생성 | POST | `/api/events` | ADMIN |
| 행사 목록 조회 | GET | `/api/events/list` | Public |
| 행사 상세 조회 | GET | `/api/events/{eventId}` | Public |
| 행사 수정 | PATCH | `/api/events/{eventId}` | ADMIN |
| 행사 삭제 | DELETE | `/api/events/{eventId}` | ADMIN |

### 행사 신청 API

| 기능 | Method | Endpoint | 권한 |
| --- | --- | --- | --- |
| 행사 신청 | POST | `/api/events/{eventId}/applications` | USER |
| 신청자 목록 조회 | GET | `/api/events/{eventId}/applications` | ADMIN |
| 신청 승인 | PATCH | `/api/applications/{applicationId}/approve` | ADMIN |
| 신청 반려 | PATCH | `/api/applications/{applicationId}/reject` | ADMIN |

### 출석 API

| 기능 | Method | Endpoint | 권한 |
| --- | --- | --- | --- |
| 출석/결석 처리 | PATCH | `/api/applications/{applicationId}/attendance` | ADMIN |

요청 예시:

```json
{
  "status": "ATTENDED"
}
```

### 피드백 API

| 기능 | Method | Endpoint | 권한 |
| --- | --- | --- | --- |
| 피드백 작성 | POST | `/api/events/{eventId}/feedbacks` | USER |
| 행사별 피드백 조회 | GET | `/api/events/{eventId}/feedbacks` | ADMIN |

요청 예시:

```json
{
  "rating": 5,
  "comment": "행사가 유익했습니다."
}
```

### 대시보드 API

| 기능 | Method | Endpoint | 권한 |
| --- | --- | --- | --- |
| 전체 대시보드 조회 | GET | `/api/dashboard` | ADMIN |
| 행사별 대시보드 조회 | GET | `/api/events/{eventId}/dashboard` | ADMIN |

## 핵심 시나리오

```text
1. USER 회원가입
2. ADMIN 계정 준비
3. ADMIN 행사 생성
4. USER 행사 신청
5. ADMIN 신청자 목록 조회
6. ADMIN 신청 승인 또는 반려
7. ADMIN 승인된 신청자의 출석/결석 처리
8. 출석한 USER 피드백 작성
9. ADMIN 피드백 및 대시보드 조회
```

## 테스트 시나리오 예시

정원 검증은 다음 흐름으로 확인할 수 있습니다.

```text
1. ADMIN으로 정원 2명 행사 생성
2. USER 3명이 같은 행사에 신청
3. ADMIN이 2명 승인
4. 행사 상세/목록 조회에서 currentApplicationCount가 2인지 확인
5. 3번째 신청 승인 시도
6. 409 APPLICATION_409_3 응답 확인
```

중복 신청 검증은 같은 USER가 같은 행사에 다시 신청해 확인합니다.

```json
{
  "status": 409,
  "code": "APPLICATION_409_1",
  "message": "이미 신청한 행사입니다."
}
```

정원 초과 검증 응답 예시:

```json
{
  "status": 409,
  "code": "APPLICATION_409_3",
  "message": "행사 정원이 초과되었습니다."
}
```

## 예외 처리

공통 예외는 `BusinessException`으로 처리하고, 각 도메인의 `ErrorCode` enum이 HTTP 상태 코드, 에러 코드, 메시지를 정의합니다.

```text
BusinessException
ErrorCode
GlobalExceptionHandler
ErrorResponse
```

주요 에러 코드:

```text
AUTH_*
EVENT_*
APPLICATION_*
FEEDBACK_*
GLOBAL_*
```

## 참고 사항

- JPA 설정은 개발 편의를 위해 `ddl-auto: update`를 사용합니다.
- Access Token은 `Authorization: Bearer {token}` 형식으로 전달합니다.
- 신청자 수(`currentApplicationCount`)는 전체 신청 수가 아니라 `APPROVED` 상태의 신청 수를 기준으로 계산합니다.
- 피드백은 출석 상태가 `ATTENDED`인 사용자만 작성할 수 있습니다.
