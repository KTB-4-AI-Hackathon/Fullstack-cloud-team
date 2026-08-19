# Docker 기반 팀 개발 환경 설계

작성일: 2026-08-19

## 목표

팀원이 저장소를 clone 한 뒤 **IDE에서 Run 버튼 하나로** 동일한 개발 환경을 얻는다.
DB 설치, 접속 정보 설정, `docker compose up` 수동 실행이 모두 불필요해야 한다.

## 범위 결정

| 결정 | 선택 | 이유 |
|---|---|---|
| 컨테이너화 범위 | 인프라(DB)만 | 앱까지 이미지화하면 코드 수정마다 재빌드가 필요해 해커톤 개발 루프가 느려진다 |
| 데이터베이스 | MongoDB | 스키마 없이 문서를 저장해 해커톤에서 모델 변경이 잦아도 마이그레이션이 필요 없다 |
| 프론트엔드 | 정적 리소스 + Thymeleaf | Node 컨테이너·포트·CORS 없이 단일 오리진(8080)으로 끝난다 |

## 동작 방식

`spring-boot-docker-compose` 의존성이 앱 기동 시 `compose.yaml`을 감지한다.

1. `docker compose up`을 자동 실행
2. healthcheck가 통과할 때까지 대기
3. DataSource의 url / username / password를 컨테이너에서 읽어 **자동 주입**
4. 앱 종료 시 컨테이너 stop

따라서 `application.properties`에 `spring.datasource.*`를 쓰지 않는다.

## 핵심 설계 포인트

### 1. 공식 `mongo` 이미지를 쓴다

Spring의 접속정보 자동 주입은 **이미지 이름**으로 서비스 종류를 판별한다.
`MongoDockerComposeConnectionDetailsFactory`가 `mongo`를 인식하므로 별도 label이 필요 없다.

이미지를 `mongodb/mongodb-atlas-local` 등으로 바꾸면 이름이 달라져 인식되지 않으므로,
그때는 `org.springframework.boot.service-connection: mongo` label을 붙여야 한다.

### 2. 호스트 포트는 37017

로컬에 MongoDB를 이미 띄워둔 팀원이 있으면 27017 충돌로 컨테이너가 뜨지 않는다.
Spring이 매핑된 호스트 포트를 읽어 주입하므로 포트를 바꿔도 설정 변경은 불필요하다.

### 2-1. 트랜잭션을 쓰지 않는다

MongoDB의 트랜잭션은 레플리카셋을 요구한다. 단일 노드로 띄우는 개발 환경에서는 쓸 수 없고,
로그인 흐름도 문서 하나만 갱신하므로 `@Transactional` 없이 구현한다.
여러 문서를 원자적으로 바꿔야 하는 요구가 생기면 그때 레플리카셋 구성을 검토한다.

### 3. Thymeleaf와 JS의 역할을 예제로 못박음

두 렌더링 경로가 섞이면 팀이 매번 판단을 반복한다. 스캐폴딩에서 각각 한 번씩 시연한다.

- **초기 화면 데이터**: 컨트롤러가 Model에 담아 `th:text`로 서버 렌더링
- **이후 갱신**: `app.js`가 `/api/health`를 `fetch`로 호출해 DOM 갱신

## 산출물

```
compose.yaml                          # mongo 서비스
build.gradle                          # web, data-mongodb, thymeleaf
src/main/resources/
  application.properties              # mongodb + thymeleaf (접속정보 없음)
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


---

## 변경 이력

### 2026-08-19: PostgreSQL(pgvector) → MongoDB

초기에는 PostgreSQL + pgvector로 구성했으나 MongoDB로 교체했다.
벡터 검색은 당장 필요하지 않다고 판단해 공식 `mongo:8` 이미지를 쓴다.

함께 바뀐 것:

- `spring-boot-starter-data-jpa` + `postgresql` → `spring-boot-starter-data-mongodb`
- `KakaoUser`: `@Entity` → `@Document`, PK 타입 `Long` → `String`(ObjectId)
- `KakaoUserRepository`: `JpaRepository` → `MongoRepository`
- `LoginService`: `@Transactional` 제거 (단일 노드는 트랜잭션 미지원)
- `ApiController`: `DataSource`로 `SELECT version()` → `MongoTemplate`으로 `buildInfo`
- `ddl-auto=update` → `spring.data.mongodb.auto-index-creation=true`
- 호스트 포트 15432 → 37017

나중에 벡터 검색이 필요해지면 `mongodb/mongodb-atlas-local` 이미지로 바꾸고
service-connection label을 붙이면 된다.
