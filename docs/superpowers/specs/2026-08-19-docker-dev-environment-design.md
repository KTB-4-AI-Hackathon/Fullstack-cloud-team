# Docker 기반 팀 개발 환경 설계

작성일: 2026-08-19

## 목표

팀원이 저장소를 clone 한 뒤 **IDE에서 Run 버튼 하나로** 동일한 개발 환경을 얻는다.
DB 설치, 접속 정보 설정, `docker compose up` 수동 실행이 모두 불필요해야 한다.

## 범위 결정

| 결정 | 선택 | 이유 |
|---|---|---|
| 컨테이너화 범위 | 인프라(DB)만 | 앱까지 이미지화하면 코드 수정마다 재빌드가 필요해 해커톤 개발 루프가 느려진다 |
| 데이터베이스 | PostgreSQL + pgvector | AI 과제에서 임베딩 검색이 필요해질 때 컨테이너를 갈아끼우지 않아도 된다 |
| 프론트엔드 | 정적 리소스 + Thymeleaf | Node 컨테이너·포트·CORS 없이 단일 오리진(8080)으로 끝난다 |

## 동작 방식

`spring-boot-docker-compose` 의존성이 앱 기동 시 `compose.yaml`을 감지한다.

1. `docker compose up`을 자동 실행
2. healthcheck가 통과할 때까지 대기
3. DataSource의 url / username / password를 컨테이너에서 읽어 **자동 주입**
4. 앱 종료 시 컨테이너 stop

따라서 `application.properties`에 `spring.datasource.*`를 쓰지 않는다.

## 핵심 설계 포인트

### 1. pgvector 이미지에는 service-connection label이 필수

Spring의 접속정보 자동 주입은 **이미지 이름**으로 서비스 종류를 판별한다.
`pgvector/pgvector:pg17`은 이름이 `postgres`가 아니므로 인식되지 않는다.

```yaml
labels:
  org.springframework.boot.service-connection: postgres
```

이 label이 없으면 팀원 전원이 기동 시 DataSource 설정 누락 에러를 본다.

### 2. 호스트 포트는 15432

로컬에 PostgreSQL을 이미 띄워둔 팀원이 있으면 5432 충돌로 컨테이너가 뜨지 않는다.
Spring이 매핑된 호스트 포트를 읽어 주입하므로 포트를 바꿔도 설정 변경은 불필요하다.

### 3. Thymeleaf와 JS의 역할을 예제로 못박음

두 렌더링 경로가 섞이면 팀이 매번 판단을 반복한다. 스캐폴딩에서 각각 한 번씩 시연한다.

- **초기 화면 데이터**: 컨트롤러가 Model에 담아 `th:text`로 서버 렌더링
- **이후 갱신**: `app.js`가 `/api/health`를 `fetch`로 호출해 DOM 갱신

## 산출물

```
compose.yaml                          # pgvector 서비스
docker/postgres/init/01-extension.sql # CREATE EXTENSION vector
build.gradle                          # web, data-jpa, thymeleaf, postgresql
src/main/resources/
  application.properties              # JPA + thymeleaf (datasource 없음)
  templates/index.html
  static/css/style.css
  static/js/app.js
src/main/java/com/example/ktbaihackathon14/
  HomeController.java                 # / -> index 템플릿
  ApiController.java                  # /api/health -> JSON
README.md                             # 팀원 온보딩
```

## 팀원 사전 요구사항

- Docker Desktop (실행 중일 것)
- JDK 17

## 검증 기준

`./gradlew bootRun` 실행 후 다음 5가지를 확인한다.

1. 컨테이너가 자동 기동된다
2. 앱이 DB에 연결되어 부팅된다
3. `vector` 확장이 설치되어 있다
4. `localhost:8080`이 렌더링된다
5. `/api/health`가 JSON을 반환한다
