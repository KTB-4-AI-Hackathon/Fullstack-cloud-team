# ktb4-ai-Hackathon-team14

카카오 부트캠프 4기 ai 해커톤

Spring Boot + PostgreSQL(pgvector) 개발 환경입니다.
DB 설치나 접속 정보 설정 없이, **저장소를 받아서 앱을 실행하기만 하면** 됩니다.

## 사전 준비

| 항목 | 비고 |
|---|---|
| **Docker Desktop** | 실행 중이어야 합니다. 앱이 켜질 때 DB 컨테이너를 자동으로 띄웁니다. |
| **JDK 17** | IntelliJ에서 Project SDK를 17로 맞춰주세요. |

## 실행

```bash
git clone <저장소 주소>
cd ktb-ai-Hackathon-14
./gradlew bootRun
```

IntelliJ를 쓴다면 `KtbAiHackathon14Application`의 Run 버튼을 눌러도 동일합니다.

브라우저에서 http://localhost:8080 을 엽니다.

### 실행하면 자동으로 벌어지는 일

1. `compose.yaml`을 읽어 PostgreSQL 컨테이너를 기동
2. DB가 접속 가능해질 때까지 대기
3. 접속 정보(url·계정·비밀번호)를 앱에 자동 주입
4. 앱 종료 시 컨테이너도 정지

`docker compose up`을 직접 칠 필요도, `application.properties`에 `spring.datasource.*`를 쓸 필요도 없습니다.

## 프로젝트 구조

```
compose.yaml                          # PostgreSQL(pgvector) 컨테이너 정의
docker/postgres/init/                 # DB 최초 기동 시 1회 실행되는 SQL
src/main/java/…/HomeController.java   # 화면 라우팅 (서버 렌더링)
src/main/java/…/ApiController.java    # REST API
src/main/resources/
  templates/                          # Thymeleaf 템플릿 (.html)
  static/css/, static/js/             # 정적 리소스
  application.properties
```

### 화면은 어떻게 그리나요

두 가지 방식을 섞어 씁니다. `index.html`에 두 경우가 모두 예시로 들어있습니다.

- **처음 화면에 필요한 데이터** → 컨트롤러에서 `Model`에 담아 Thymeleaf `th:text`로 렌더링
- **이후 갱신되는 데이터** → `@RestController`로 JSON을 내리고 `app.js`에서 `fetch`로 호출

## 데이터베이스

| 항목 | 값 |
|---|---|
| 호스트 / 포트 | `localhost:15432` (5432 충돌을 피하려고 옮겼습니다) |
| DB / 계정 / 비밀번호 | `hackathon` / `hackathon` / `hackathon` |
| 확장 | `vector` (pgvector) 설치 완료 |

DB 툴(DataGrip 등)로 직접 붙을 때만 위 정보를 쓰면 됩니다.

```bash
# psql로 접속
docker compose exec postgres psql -U hackathon -d hackathon
```

`spring.jpa.hibernate.ddl-auto=update`라서 엔티티를 만들면 테이블이 자동 생성됩니다.

## 카카오 로그인

화면에 카카오 로그인 버튼이 있지만 **API 키가 비어 있어 비활성 상태**입니다.
아래 두 곳만 채우면 동작합니다.

### 1. 키 발급

[카카오 개발자 콘솔](https://developers.kakao.com) → 내 애플리케이션 → 애플리케이션 추가

- **앱 설정 > 앱 키** 에서 **JavaScript 키**를 복사합니다. (REST API 키가 아닙니다)
- **제품 설정 > 카카오 로그인** 을 **ON** 으로 켭니다.
- **제품 설정 > 카카오 로그인 > Redirect URI** 에 아래 값을 등록합니다.

  ```
  http://localhost:8080/oauth/kakao/callback
  ```

- **앱 설정 > 플랫폼 > Web** 에 사이트 도메인 `http://localhost:8080` 을 등록합니다.

### 2. 프로젝트에 넣기

`src/main/resources/application.properties`

```properties
kakao.javascript-key=여기에_JavaScript_키
kakao.redirect-uri=http://localhost:8080/oauth/kakao/callback
```

앱을 재시작하면 버튼이 활성화됩니다.

> JavaScript 키는 브라우저에 노출되는 값이라 공개돼도 되는 키입니다.
> 다만 **REST API 키와 Admin 키는 절대 저장소에 커밋하면 안 됩니다.**
> 서버 측 토큰 교환을 붙일 때는 환경변수나 `application-local.properties`(gitignore 대상)로 분리하세요.

### 아직 구현되지 않은 것

현재는 **버튼과 카카오 인증 화면으로 보내는 것까지만** 되어 있습니다.
로그인 후 돌아오는 `/oauth/kakao/callback`을 처리하는 컨트롤러는 없으므로,
로그인을 완료하면 404가 뜹니다. 인가 코드로 토큰을 교환하는 서버 로직은 별도로 구현해야 합니다.

관련 파일:

| 파일 | 역할 |
|---|---|
| `templates/index.html` | 버튼 마크업, 키를 내려보내는 `<meta>` 태그, 카카오 SDK 로드 |
| `static/js/app.js` | `Kakao.init()` 및 `Kakao.Auth.authorize()` 호출 |
| `HomeController.java` | 설정값을 읽어 화면으로 전달 |

## 개발 중 알아두면 좋은 것

### HTML/CSS/JS 수정이 바로 반영되게 하기

devtools가 들어있어 정적 리소스와 템플릿은 재시작 없이 반영됩니다.
다만 **IntelliJ는 빌드가 돌아야 반영**되므로 아래 설정을 켜주세요.

- `Settings → Build, Execution, Deployment → Compiler → Build project automatically` 체크
- 파일 수정 후 브라우저 새로고침 (안 되면 `Ctrl/Cmd + F9`로 수동 빌드)

### 자주 쓰는 명령

```bash
./gradlew bootRun          # 앱 실행 (컨테이너 자동 기동)
./gradlew test             # 테스트 (테스트도 컨테이너를 사용합니다)

docker compose ps          # 컨테이너 상태 확인
docker compose logs -f postgres
docker compose down        # 컨테이너 정지 (데이터는 유지)
docker compose down -v     # 데이터까지 삭제 후 초기화
```

## 문제가 생기면

| 증상 | 해결 |
|---|---|
| `Cannot connect to the Docker daemon` | Docker Desktop이 실행 중인지 확인 |
| 포트 15432가 이미 사용 중 | `compose.yaml`의 `15432:5432`를 다른 번호로 변경 |
| `Failed to configure a DataSource` | 컨테이너가 안 뜬 경우입니다. `docker compose ps`로 상태를 확인하고 `docker compose logs postgres`를 보세요 |
| DB를 처음부터 다시 만들고 싶음 | `docker compose down -v` 후 다시 실행 (`docker/postgres/init/`의 SQL이 재실행됩니다) |
| 화면 수정이 반영되지 않음 | 위 "Build project automatically" 설정 확인 |
