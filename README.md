# Spring Boot API 요청 처리 흐름 학습 프로젝트

Spring Boot에서 HTTP API 요청이 들어왔을 때 어떻게 처리되는지 전체 흐름을 학습할 수 있는 데모 프로젝트입니다.

## 학습 목표

이 프로젝트를 통해 다음 내용을 학습할 수 있습니다:

1. **WAS (Tomcat)**: 임베디드 Tomcat이 HTTP 요청을 받는 과정
2. **Filter Chain**: 요청/응답을 가로채서 전처리/후처리하는 방법
3. **DispatcherServlet**: Front Controller 패턴의 핵심 역할
4. **HandlerMapping**: 요청 URL을 어떤 컨트롤러와 매핑할지 결정
5. **HandlerAdapter**: 컨트롤러 메서드를 실제로 호출
6. **ArgumentResolver**: 컨트롤러 메서드의 파라미터를 자동으로 바인딩
7. **Controller**: 비즈니스 로직을 호출하는 진입점
8. **Service**: 트랜잭션 처리 및 비즈니스 로직 수행
9. **Repository**: 데이터베이스 접근 계층
10. **MessageConverter**: 응답 객체를 JSON으로 변환

## 전체 요청 처리 흐름

```
클라이언트
    ↓ HTTP Request (GET /api/users/1)
[1단계] WAS (Tomcat)
    ↓
[3단계] Filter Chain (RequestLoggingFilter)
    ↓ 인증, 로깅, 인코딩 등
[4단계] DispatcherServlet (Front Controller)
    ↓
    HandlerMapping → 어떤 컨트롤러의 메서드를 호출할지 결정
    ↓
    HandlerAdapter → 컨트롤러 메서드 호출 준비
    ↓
[5단계] ArgumentResolver
    ↓ 파라미터 바인딩 (@PathVariable, @RequestBody, @CurrentRequestInfo)
[6단계] Controller (UserController)
    ↓ 비즈니스 로직 호출
[7단계] Service (UserService)
    ↓ @Transactional 처리
[8단계] Repository (UserRepository)
    ↓ JPA를 통한 데이터베이스 접근
    ↓
[7단계] Service → Controller로 결과 반환
    ↓
[6단계] Controller → ResponseEntity 생성
    ↓
MessageConverter (Jackson)
    ↓ 객체 → JSON 변환
DispatcherServlet
    ↓
Filter Chain (응답 후처리)
    ↓
WAS (Tomcat)
    ↓ HTTP Response
클라이언트
```

## 프로젝트 구조

```
src/main/java/com/example/demo/
├── DemoApplication.java              # 메인 애플리케이션
├── config/
│   └── WebConfig.java                # Spring MVC 설정 (ArgumentResolver 등록)
├── controller/
│   └── UserController.java           # [6단계] REST API 컨트롤러
├── service/
│   └── UserService.java              # [7단계] 비즈니스 로직 & 트랜잭션
├── repository/
│   └── UserRepository.java           # [8단계] 데이터베이스 접근
├── entity/
│   └── User.java                     # JPA 엔티티
├── dto/
│   ├── UserResponse.java             # 응답 DTO
│   └── UserCreateRequest.java        # 요청 DTO
├── filter/
│   └── RequestLoggingFilter.java     # [3단계] 커스텀 필터
└── resolver/
    ├── CurrentRequestInfo.java       # 커스텀 어노테이션
    ├── RequestInfo.java              # 요청 정보 DTO
    └── RequestInfoArgumentResolver.java  # [5단계] 커스텀 ArgumentResolver

src/main/resources/
├── application.yml                   # 애플리케이션 설정
└── data.sql                          # 초기 데이터
```

## 실행 방법

### 1. 프로젝트 빌드 및 실행

```bash
cd spring-request-flow-demo

# Gradle로 빌드
./gradlew build

# 애플리케이션 실행
./gradlew bootRun
```

또는 IDE에서 `DemoApplication.java`를 실행하세요.

### 2. 애플리케이션이 시작되면

콘솔에 다음과 같은 메시지가 표시됩니다:

```
╔════════════════════════════════════════════════════════════════╗
║   애플리케이션 시작 완료!                                       ║
╠════════════════════════════════════════════════════════════════╣
║   [2단계: WAS] Tomcat 임베디드 서버 구동 완료                   ║
║   [4단계: DispatcherServlet] Front Controller 초기화 완료       ║
╠════════════════════════════════════════════════════════════════╣
║   API 엔드포인트:                                               ║
║   • GET    http://localhost:8080/api/users                     ║
║   • GET    http://localhost:8080/api/users/{id}                ║
║   • POST   http://localhost:8080/api/users                     ║
║   • DELETE http://localhost:8080/api/users/{id}                ║
╚════════════════════════════════════════════════════════════════╝
```

## API 테스트

### 1. 모든 사용자 조회

```bash
curl -X GET http://localhost:8080/api/users
```

**예상 응답:**
```json
[
  {
    "id": 1,
    "name": "김철수",
    "email": "kim@example.com",
    "age": 30
  },
  {
    "id": 2,
    "name": "이영희",
    "email": "lee@example.com",
    "age": 25
  },
  {
    "id": 3,
    "name": "박민수",
    "email": "park@example.com",
    "age": 28
  }
]
```

### 2. 특정 사용자 조회

```bash
curl -X GET http://localhost:8080/api/users/1
```

**예상 응답:**
```json
{
  "id": 1,
  "name": "김철수",
  "email": "kim@example.com",
  "age": 30
}
```

### 3. 새 사용자 생성

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "최영수",
    "email": "choi@example.com",
    "age": 35
  }'
```

**예상 응답:** (HTTP 201 Created)
```json
{
  "id": 4,
  "name": "최영수",
  "email": "choi@example.com",
  "age": 35
}
```

### 4. 사용자 삭제

```bash
curl -X DELETE http://localhost:8080/api/users/1
```

**예상 응답:** (HTTP 204 No Content)

## 로그 확인으로 흐름 학습하기

API를 호출하면 콘솔에 다음과 같은 상세한 로그가 출력됩니다:

```
╔══════════════════════════════════════════════════════════════
║ [1단계: WAS] HTTP 요청 수신 - 2024-01-08 10:30:45.123
╠══════════════════════════════════════════════════════════════
║ 요청 메서드: GET
║ 요청 URI: /api/users/1
║ 클라이언트 IP: 127.0.0.1
║ User-Agent: curl/7.79.1
╚══════════════════════════════════════════════════════════════

━━━━━ [3단계: Filter Chain] RequestLoggingFilter 시작 ━━━━━
→ 요청 전처리: 로깅, 인증 체크, 인코딩 설정 등
→ 다음 Filter 또는 DispatcherServlet으로 요청 전달

━━━━━ [5단계: ArgumentResolver] supportsParameter() 체크 ━━━━━
→ 파라미터: requestInfo
→ @CurrentRequestInfo 존재: true
→ RequestInfo 타입: true
→ 처리 가능: true

━━━━━ [5단계: ArgumentResolver] resolveArgument() 시작 ━━━━━
→ HTTP 요청에서 정보 추출 중...
← RequestInfo 객체 생성 완료
→ 컨트롤러 메서드 파라미터에 주입됨

━━━━━ [6단계: Controller] getUserById(1) 호출됨 ━━━━━
→ PathVariable 바인딩: id = 1
→ ArgumentResolver가 주입한 요청 정보: RequestInfo(...)
→ Service 계층 호출 시작

━━━━━ [7단계: Service] getUserById(1) 시작 ━━━━━
→ 트랜잭션 시작 (readOnly=true)
→ Repository에 ID 1 조회 요청
← Repository에서 데이터 반환: User(id=1, name=김철수, ...)
→ Entity를 DTO로 변환
← DTO 변환 완료
→ 트랜잭션 커밋 및 종료

← Service에서 데이터 반환받음: UserResponse(...)
→ ResponseEntity 생성 (HTTP 200 OK)

← DispatcherServlet에서 응답 반환됨
→ 응답 후처리 수행

╔══════════════════════════════════════════════════════════════
║ [최종단계: Response] HTTP 응답 완료
╠══════════════════════════════════════════════════════════════
║ 응답 상태 코드: 200
║ 처리 시간: 85ms
║ Content-Type: application/json
╚══════════════════════════════════════════════════════════════
```

## 각 단계별 주요 컴포넌트 설명

### [1-2단계] WAS (Tomcat)
- **역할**: HTTP 요청을 받아서 서블릿 컨테이너로 전달
- **위치**: Spring Boot 임베디드 Tomcat (자동 설정)
- **특징**: 8080 포트로 HTTP 요청 수신

### [3단계] Filter Chain
- **역할**: 요청/응답을 가로채서 전처리/후처리
- **구현**: `RequestLoggingFilter.java`
- **주요 작업**:
  - 요청 로깅
  - 인증/인가
  - 인코딩 설정
  - CORS 처리 등

### [4단계] DispatcherServlet
- **역할**: Front Controller 패턴의 핵심, 모든 요청의 진입점
- **위치**: Spring MVC에서 자동 설정
- **주요 작업**:
  - HandlerMapping을 통해 요청을 처리할 컨트롤러 찾기
  - HandlerAdapter를 통해 컨트롤러 메서드 실행
  - ViewResolver 또는 MessageConverter를 통해 응답 생성

### [5단계] ArgumentResolver
- **역할**: 컨트롤러 메서드의 파라미터를 자동으로 바인딩
- **구현**: `RequestInfoArgumentResolver.java`
- **처리하는 파라미터 타입**:
  - `@PathVariable`: URL 경로의 변수
  - `@RequestParam`: 쿼리 파라미터
  - `@RequestBody`: HTTP Body의 JSON 데이터
  - `@CurrentRequestInfo`: 커스텀 ArgumentResolver (이 프로젝트에서 구현)

### [6단계] Controller
- **역할**: HTTP 요청을 받아서 Service 계층을 호출
- **구현**: `UserController.java`
- **주요 작업**:
  - 요청 검증
  - Service 호출
  - ResponseEntity 생성

### [7단계] Service
- **역할**: 비즈니스 로직 수행 및 트랜잭션 관리
- **구현**: `UserService.java`
- **주요 작업**:
  - `@Transactional` 어노테이션으로 트랜잭션 관리
  - 비즈니스 로직 수행
  - Repository 호출
  - Entity ↔ DTO 변환

### [8단계] Repository
- **역할**: 데이터베이스 접근
- **구현**: `UserRepository.java` (Spring Data JPA)
- **주요 작업**:
  - CRUD 작업
  - 커스텀 쿼리 메서드

### MessageConverter
- **역할**: 응답 객체를 JSON으로 변환
- **위치**: Spring MVC에서 자동 설정 (Jackson)
- **주요 작업**:
  - Java 객체 → JSON (응답 시)
  - JSON → Java 객체 (요청 시, `@RequestBody`)

## H2 Database Console

데이터베이스를 직접 확인하려면:

1. 브라우저에서 http://localhost:8080/h2-console 접속
2. JDBC URL: `jdbc:h2:mem:testdb`
3. Username: `sa`
4. Password: (비어있음)
5. Connect 클릭

## 학습 팁

1. **로그를 주의 깊게 관찰하세요**
   - 각 API 호출 시 콘솔에 출력되는 로그를 통해 전체 흐름을 파악할 수 있습니다.

2. **디버거를 활용하세요**
   - IDE의 디버거를 사용해서 각 단계에 브레이크포인트를 걸고 실행 흐름을 따라가보세요.
   - 권장 브레이크포인트:
     - `RequestLoggingFilter.doFilter()`
     - `RequestInfoArgumentResolver.resolveArgument()`
     - `UserController.getUserById()`
     - `UserService.getUserById()`
     - `UserRepository` 메서드

3. **코드를 직접 수정해보세요**
   - Filter를 추가로 만들어보세요 (인증 필터, CORS 필터 등)
   - ArgumentResolver를 추가로 만들어보세요
   - Service에 다른 비즈니스 로직을 추가해보세요

4. **예외 상황을 테스트해보세요**
   - 존재하지 않는 ID로 조회 (`/api/users/999`)
   - 잘못된 JSON 형식으로 POST 요청
   - 중복된 이메일로 사용자 생성

## 기술 스택

- Java 17
- Spring Boot 3.2.1
- Spring Web MVC
- Spring Data JPA
- H2 Database (인메모리)
- Lombok
- Gradle

## 참고 자료

- [Spring MVC 공식 문서](https://docs.spring.io/spring-framework/reference/web/webmvc.html)
- [Spring Boot 공식 문서](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [DispatcherServlet 동작 원리](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-servlet.html)

## 라이선스

이 프로젝트는 교육 목적으로 자유롭게 사용할 수 있습니다.
