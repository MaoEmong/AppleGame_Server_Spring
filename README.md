# applerank

`applerank`는 게임 클라이언트가 점수를 저장하고 랭킹을 조회할 수 있게 해주는 Spring Boot 기반 REST API 서버입니다.

현재 구현 범위는 다음 두 가지입니다.

- 점수 저장: `POST /api/scores`
- 랭킹 조회: `GET /api/scores/rankings`

## 기술 스택

- Java 21
- Spring Boot `4.0.5`
- Spring MVC
- Spring Data JPA
- MySQL
- Gradle Wrapper
- Lombok

## 프로젝트 구조

```text
src/
  main/
    java/com/example/applerank/
      ApplerankApplication.java
      score/
        ScoreController.java
        ScoreService.java
        ScoreRepository.java
        Score.java
        ScoreCreateRequest.java
        ScoreResponse.java
        RankingItemResponse.java
        RankingResponse.java
    resources/
      application.properties
  test/
    java/com/example/applerank/
      ApplerankApplicationTests.java
      score/ScoreControllerTest.java
build.gradle
settings.gradle
gradlew
gradlew.bat
```

## 핵심 동작

### 점수 저장 규칙

- 클라이언트는 점수만 전송합니다.
- 서버는 요청의 `X-Forwarded-For` 헤더를 우선 사용해 IP를 추출합니다.
- 해당 헤더가 없으면 `HttpServletRequest.getRemoteAddr()`를 사용합니다.
- 같은 IP가 이미 존재하면 최고 점수만 유지합니다.
- 새 점수가 기존 점수보다 높을 때만 점수와 `createdAt`이 갱신됩니다.
- 요청 점수는 `0` 이상이어야 합니다.

### 랭킹 규칙

- 기본 조회 개수는 `10`입니다.
- `limit` 값은 최소 `1`, 최대 `100`으로 보정됩니다.
- 랭킹은 `score` 내림차순, `createdAt` 오름차순, `id` 오름차순으로 정렬됩니다.
- 응답의 `rank` 값은 조회 결과 순서를 기준으로 서버가 다시 부여합니다.

## API 명세

### `POST /api/scores`

점수를 저장하거나, 같은 IP의 기존 최고 점수를 갱신합니다.

요청 예시:

```http
POST /api/scores
Content-Type: application/json
X-Forwarded-For: 203.0.113.9

{
  "score": 120
}
```

응답 예시:

```json
{
  "id": 1,
  "ip": "203.0.113.9",
  "score": 120,
  "createdAt": "2026-04-06T14:30:00"
}
```

상태 코드:

- `201 Created`

### `GET /api/scores/rankings`

랭킹 목록을 조회합니다.

요청 예시:

```http
GET /api/scores/rankings?limit=10
```

응답 예시:

```json
{
  "rankings": [
    {
      "rank": 1,
      "id": 2,
      "ip": "203.0.113.11",
      "score": 150,
      "createdAt": "2026-04-06T14:31:00"
    },
    {
      "rank": 2,
      "id": 3,
      "ip": "203.0.113.12",
      "score": 120,
      "createdAt": "2026-04-06T14:32:00"
    }
  ]
}
```

상태 코드:

- `200 OK`

## 로컬 실행

### 1. MySQL 준비

기본 설정은 `src/main/resources/application.properties`에 정의되어 있습니다.

```properties
server.port=5050
spring.datasource.url=jdbc:mysql://localhost:3306/applerank?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Seoul&characterEncoding=UTF-8
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
```

필요 조건:

- 로컬 MySQL이 실행 중이어야 합니다.
- `applerank` 데이터베이스가 존재해야 합니다.
- 환경에 맞게 `application.properties`를 수정해도 됩니다.

예시 SQL:

```sql
CREATE DATABASE applerank
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

### 2. 애플리케이션 실행

Windows:

```powershell
.\gradlew.bat bootRun
```

macOS / Linux:

```bash
./gradlew bootRun
```

기본 포트는 `5050`입니다.

## 테스트

실행 명령:

```powershell
.\gradlew.bat test
```

현재 테스트는 다음 시나리오를 포함합니다.

- 애플리케이션 컨텍스트 로딩
- 점수 저장 시 IP와 점수 반영
- 랭킹 내림차순 정렬
- 동일 IP의 더 높은 점수 갱신
- 동일 IP의 더 낮은 점수 무시

주의:

- 현재 테스트는 별도 테스트용 DB 설정이 없어서 로컬 MySQL 연결을 그대로 사용합니다.
- MySQL이 실행 중이지 않으면 테스트가 실패합니다.
- 이 작업 시점의 실제 테스트 실패 원인은 `localhost:3306` 연결 거부였습니다.

## 개발 메모

- 스키마는 `spring.jpa.hibernate.ddl-auto=update`로 자동 갱신됩니다.
- 점수는 IP 기준으로 1건만 유지됩니다.
- Mustache 의존성은 포함되어 있지만 현재 저장소에는 템플릿 기반 화면 구현은 없습니다.
- 이 프로젝트는 현재 REST API 서버 역할이 중심입니다.

## 관련 클라이언트 관점 요약

게임 클라이언트는 게임 종료 시 `POST /api/scores`로 점수를 보내고, 랭킹 화면에서 `GET /api/scores/rankings`를 호출하면 됩니다.
