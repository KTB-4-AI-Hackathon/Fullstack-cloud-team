# Fullstack-cloud-team

웹사이트 개발용 · 카카오 부트캠프 4기 AI 해커톤

Spring Boot + MongoDB + PostgreSQL 개발 환경입니다.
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

1. `compose.yaml`을 읽어 MongoDB·PostgreSQL 컨테이너를 기동
2. DB가 접속 가능해질 때까지 대기
3. 접속 정보(호스트·포트·계정)를 앱에 자동 주입
4. 앱 종료 시 컨테이너도 정지

`docker compose up`을 직접 칠 필요도, `application.properties`에 `spring.data.mongodb.*`를 쓸 필요도 없습니다.

## 프로젝트 구조

```
compose.yaml                          # MongoDB · PostgreSQL 컨테이너 정의
src/main/java/…/HomeController.java   # 화면 라우팅 (서버 렌더링)
src/main/java/…/ApiController.java    # REST API
src/main/java/…/login/                # 카카오 로그인
src/main/resources/
  templates/                          # Thymeleaf 템플릿 (.html)
  static/css/, static/js/             # 정적 리소스
  application.properties              # 커밋되는 설정
  application-local.properties        # 각자의 비밀 키 (커밋 안 됨)
```

### 화면은 어떻게 그리나요

두 가지 방식을 섞어 씁니다. `index.html`에 두 경우가 모두 예시로 들어있습니다.

- **처음 화면에 필요한 데이터** → 컨트롤러에서 `Model`에 담아 Thymeleaf `th:text`로 렌더링
- **이후 갱신되는 데이터** → `@RestController`로 JSON을 내리고 `app.js`에서 `fetch`로 호출

## 데이터베이스

컨테이너 두 개가 함께 뜹니다. **애플리케이션은 MongoDB만 사용**하고,
PostgreSQL은 팀에서 필요할 때 바로 쓸 수 있도록 함께 띄웁니다.

| | MongoDB | PostgreSQL |
|---|---|---|
| 호스트 / 포트 | `localhost:37017` | `localhost:15432` |
| DB / 계정 / 비밀번호 | `hackathon` (셋 다 동일) | `hackathon` (셋 다 동일) |
| 앱 연동 | ✅ 자동 주입 | ❌ 미연동 (컨테이너만) |

기본 포트(27017 / 5432)가 아닌 이유는 로컬이나 다른 프로젝트와 충돌하지 않게 하기 위해서입니다.

```
mongodb://hackathon:hackathon@localhost:37017/hackathon?authSource=admin
jdbc:postgresql://localhost:15432/hackathon
```

```bash
# mongosh 접속
docker compose exec mongo mongosh -u hackathon -p hackathon --authenticationDatabase admin hackathon

# psql 접속
docker compose exec postgres psql -U hackathon -d hackathon
```

MongoDB 컬렉션은 문서를 처음 저장할 때 자동 생성됩니다.
`@Indexed(unique = true)` 인덱스는 `spring.data.mongodb.auto-index-creation=true` 덕에
앱 기동 시 자동 생성됩니다.

PostgreSQL을 앱에서 쓰려면 `build.gradle`에 JDBC 의존성을 추가해야 합니다.
현재는 JDBC가 없어 Spring이 DataSource를 만들지 않습니다.

## 카카오 로그인

동작하는 상태로 구현되어 있지만 **API 키가 비어 있어 버튼이 비활성**입니다.
아래 두 단계만 하면 로그인이 됩니다.

### 1. 카카오 개발자 콘솔 설정

[카카오 개발자 콘솔](https://developers.kakao.com) → 내 애플리케이션 → 애플리케이션 추가

| 위치 | 할 일 |
|---|---|
| 앱 설정 > 앱 키 | **REST API 키** 복사 (JavaScript 키 아님) |
| 앱 설정 > 플랫폼 > Web | 사이트 도메인에 `http://localhost:8080` 등록 |
| 제품 설정 > 카카오 로그인 | 활성화 **ON** |
| 제품 설정 > 카카오 로그인 > Redirect URI | `http://localhost:8080/auth/kakao/callback` 등록 |
| 제품 설정 > 카카오 로그인 > 동의항목 | **닉네임**, **프로필 사진** 을 선택 동의로 설정 |
| 제품 설정 > 카카오 로그인 > 보안 | Client Secret (선택. 켰다면 값 복사) |

동의항목을 켜지 않으면 로그인은 되지만 닉네임이 내려오지 않아 "이름 미제공"으로 표시됩니다.

### 2. 키 넣기

**`src/main/resources/application-local.properties`** 를 만들고 값을 채웁니다.
이 파일은 `.gitignore`에 등록되어 있어 커밋되지 않습니다.

```bash
cp src/main/resources/application-local.properties.example \
   src/main/resources/application-local.properties
```

```properties
kakao.rest-api-key=여기에_REST_API_키
kakao.client-secret=          # Client Secret을 '사용안함'으로 뒀다면 비워두세요
```

앱을 재시작하면 버튼이 활성화됩니다.

> **REST API 키와 Client Secret은 절대 커밋하지 마세요.** 서버 전용 비밀값이라
> 유출되면 제3자가 우리 앱 행세를 할 수 있습니다.
> `application.properties`(커밋되는 파일)에는 키를 쓰지 않습니다.

### 로그인이 어떻게 흘러가나

```
[카카오 로그인 버튼]
  → GET /auth/kakao/login          서버가 state를 만들어 세션에 저장
  → 302 kauth.kakao.com/oauth/authorize
  → 카카오 로그인 · 동의
  → GET /auth/kakao/callback?code=…&state=…
       ├ state 대조 (위조된 콜백 차단)
       ├ POST kauth.kakao.com/oauth/token   인가 코드 → 액세스 토큰
       ├ GET  kapi.kakao.com/v2/user/me     회원번호 · 닉네임
       ├ kakao_user 컬렉션에 저장 (회원번호 기준 upsert)
       └ 세션에 사용자 ID 저장
  → 302 /                           메인 화면이 "로그인 완료"로 바뀜
```

콜백에서 화면을 직접 그리지 않고 `/`로 리다이렉트합니다.
인가 코드는 1회용이라, 콜백 URL을 새로고침하면 이미 쓴 코드로 재요청이 나가 실패하기 때문입니다.

### 관련 파일

| 파일 | 역할 |
|---|---|
| `login/KakaoAuthController` | `/login`, `/callback`, `/logout` 라우팅과 state 검증 |
| `login/KakaoOAuthClient` | 카카오 서버 호출 (인가 URL 생성, 토큰 교환, 사용자 조회) |
| `login/LoginService` | 인가 코드 → 토큰 → 사용자 정보 → 저장 흐름 |
| `login/KakaoUser` | `kakao_user` 컬렉션 문서 |
| `templates/index.html` | 로그인 전/후 화면 분기 |

### 카카오 API 테스트 패널

로그인하면 화면에 **카카오 API 테스트** 카드가 나옵니다. 버튼을 누르면 서버가
저장된 액세스 토큰으로 카카오 API를 호출하고, 상태 코드와 응답 본문을 그대로 보여줍니다.

| 버튼 | 호출하는 API | 필요한 동의항목 |
|---|---|---|
| 카카오톡 프로필 | `GET /v1/api/talk/profile` | 카카오톡 프로필 (또는 닉네임) |
| 사용자 정보 | `GET /v2/user/me` | 닉네임, 프로필 사진 |
| 동의항목 | `GET /v2/user/scopes` | 없음 |

**액세스 토큰은 브라우저로 내려보내지 않습니다.** 서버가 중개해서 응답만 전달합니다.
토큰을 화면에 실어 보내면 개발자 도구로 누구나 꺼내갈 수 있기 때문입니다.

에러가 나면 카카오가 준 코드와 함께 무엇을 해야 하는지 안내가 뜹니다.
`-402 insufficient scopes`는 동의항목이 부족하다는 뜻입니다.

다른 API를 추가하려면 `login/KakaoApiController`에 메서드를 하나 더 만들고,
`index.html`의 `.api-buttons`에 `data-api` 속성을 가진 버튼을 추가하면 됩니다.

### 알아둘 점

- **액세스 토큰을 DB에 평문 저장합니다.** 해커톤 범위의 선택이며, 운영 서비스라면 암호화 대상입니다.
- 같은 사람이 다시 로그인하면 행이 늘지 않고 토큰만 갱신됩니다 (`kakao_id` unique).
- 로그아웃은 **우리 서비스의 세션만** 지웁니다. 카카오 계정 로그아웃이나 연결 끊기는 하지 않습니다.
- 리프레시 토큰을 저장만 하고 **갱신 로직은 없습니다.** 액세스 토큰이 만료되면(약 6시간) 다시 로그인해야 합니다.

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
docker compose logs -f mongo
docker compose logs -f postgres
docker compose down        # 컨테이너 정지 (데이터는 유지)
docker compose down -v     # 데이터까지 삭제 후 초기화
```

## 문제가 생기면

| 증상 | 해결 |
|---|---|
| `Cannot connect to the Docker daemon` | Docker Desktop이 실행 중인지 확인 |
| 포트 37017 / 15432가 이미 사용 중 | `compose.yaml`의 포트 매핑을 다른 번호로 변경 |
| DB 연결 실패 | 컨테이너가 안 뜬 경우입니다. `docker compose ps`로 상태를 확인하고 `docker compose logs mongo`를 보세요 |
| DB를 처음부터 다시 만들고 싶음 | `docker compose down -v` 후 다시 실행 |
| 화면 수정이 반영되지 않음 | 위 "Build project automatically" 설정 확인 |
| 로그인 버튼이 회색 | `application-local.properties`의 `kakao.rest-api-key`가 비어 있습니다 |
| `KOE101 invalid_client` | REST API 키가 틀렸습니다. JavaScript 키를 넣지 않았는지 확인하세요 |
| `KOE006 redirect_uri mismatch` | 카카오 콘솔의 Redirect URI가 `http://localhost:8080/auth/kakao/callback`와 정확히 일치해야 합니다 |
| 닉네임이 "이름 미제공" | 카카오 콘솔의 동의항목에서 닉네임을 켜세요 |
| `state 값이 일치하지 않습니다` | 콜백 URL을 직접 열거나 북마크로 접근한 경우입니다. 로그인 버튼부터 다시 누르세요 |
