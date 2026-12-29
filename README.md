# 코드스피드 (CodeSpeed)

실제 면접처럼 소리 내어 답하며 기술 면접을 준비하는 Android 앱.

질문을 음성으로 듣고 1분 안에 말로 답하면 AI 채점 결과와 표정 점수를 보여 줍니다. CS 지식은 주제별 모아보기와 OX 퀴즈로 복습할 수 있습니다.

## 목차

- [주요 기능](#주요-기능)
- [화면](#화면)
- [시스템 구성](#시스템-구성)
- [데이터 모델](#데이터-모델)
- [구현 내용](#구현-내용)
- [저장소 구조](#저장소-구조)
- [백엔드 실행](#백엔드-실행)
- [Android 앱 빌드](#android-앱-빌드)
- [테스트](#테스트)
- [사용 기술](#사용-기술)
- [역할 분담](#역할-분담)
- [릴리스](#릴리스)
- [문서](#문서)
- [라이선스](#라이선스)

## 주요 기능

| 기능 | 내용 |
|---|---|
| 기술 면접 모아보기 | 네트워크, 운영체제, 데이터베이스, 자료구조, 디자인패턴, 프로그래밍언어 중 하나를 골라 질문과 답을 학습 |
| 기술 면접 예상 질문 | 질문과 답변을 작성하고 좋아요와 스크랩을 남기는 게시판. 카테고리 필터, 정렬, Best 질문과 Best 답변 제공 |
| AI 모의 면접 | 무작위 질문 3개를 음성으로 듣고 1분 안에 말로 답변. AI 채점 결과와 카메라로 분석한 표정(웃는 정도) 점수 제공 |
| OX 퀴즈 | 무작위 10문제를 풀고 문제마다 정답과 해설 확인. 맞힌 만큼 경험치를 얻어 레벨 상승 |
| 마이페이지 | 레벨과 경험치, 모의 면접 내역, 스크랩 내역, 프로필 수정, 알림 설정 |
| 푸시 알림 | 매일 21시에 학습 알림 발송 |

카카오 계정으로 로그인합니다. 앱 1.5에서는 구글 로그인 버튼을 숨겼습니다.

## 화면

<table>
  <tr>
    <td align="center" valign="top">
      <img src="docs/images/demo-interview.gif" width="240" alt="모의 면접 시연: 질문 화면에서 답변을 시작하고 면접 결과를 확인"><br>
      <b>AI 모의 면접</b><br>질문을 듣고 답한 뒤 표정 점수와 채점 결과 확인
    </td>
    <td align="center" valign="top">
      <img src="docs/images/demo-quiz.gif" width="240" alt="OX 퀴즈 시연: 문제를 풀고 해설을 본 뒤 경험치를 얻어 레벨 상승"><br>
      <b>OX 퀴즈</b><br>문제마다 해설을 보고 경험치로 레벨 상승
    </td>
    <td align="center" valign="top">
      <img src="docs/images/demo-archive.gif" width="240" alt="모아보기 시연: 네트워크 카테고리를 골라 질문과 답을 넘겨 보기"><br>
      <b>기술 면접 모아보기</b><br>카테고리를 고르고 카드를 넘기며 학습
    </td>
  </tr>
  <tr>
    <td align="center" valign="top">
      <img src="docs/images/demo-home.gif" width="240" alt="홈 화면 시연: Best 질문을 불러와 표시"><br>
      <b>홈</b><br>학습 메뉴와 카테고리별 Best 질문
    </td>
    <td align="center" valign="top">
      <img src="docs/images/demo-board.gif" width="240" alt="예상 질문 시연: 카테고리를 고르고 질문을 작성해 등록"><br>
      <b>예상 질문 작성</b><br>카테고리를 골라 질문 등록
    </td>
    <td align="center" valign="top">
      <img src="docs/images/04-question-board.png" width="240" alt="예상 질문 목록 화면: 카테고리 필터와 정렬, 질문 작성"><br>
      <b>예상 질문 목록</b><br>카테고리 필터와 정렬
    </td>
  </tr>
  <tr>
    <td align="center" valign="top">
      <img src="docs/images/05-question-detail.png" width="240" alt="예상 질문 상세 화면: 추천, 스크랩과 Best 답변"><br>
      <b>예상 질문 상세</b><br>추천, 스크랩과 Best 답변
    </td>
    <td align="center" valign="top">
      <img src="docs/images/07-interview-history.png" width="240" alt="모의 면접 내역 화면: 날짜별 표정 점수와 AI 채점 결과"><br>
      <b>모의 면접 내역</b><br>날짜별 표정 점수와 AI 채점 결과
    </td>
    <td align="center" valign="top">
      <img src="docs/images/10-mypage.png" width="240" alt="마이페이지 화면: 레벨, 학습 내역, 알림과 회원 정보 설정"><br>
      <b>마이페이지</b><br>레벨, 학습 내역, 알림과 회원 정보 설정
    </td>
  </tr>
</table>

## 시스템 구성

```mermaid
flowchart LR
    App["Android 앱"]

    subgraph Server["서버 (Docker Compose)"]
        API["cs-app-api<br/>API 서버 :8081"]
        Batch["cs-app-batch<br/>푸시 알림 배치 :8082"]
        DB[("MariaDB")]
        Redis[("Redis")]
    end

    Login["카카오 / 구글<br/>로그인"]
    OpenAI["OpenAI<br/>면접 답변 채점"]
    Clova["CLOVA Voice<br/>질문 음성 생성"]
    S3["AWS S3<br/>이미지, 음성 파일"]
    FCM["Firebase<br/>Cloud Messaging"]

    App -->|REST, JWT| API
    App -->|로그인| Login
    App -->|이미지, 음성 재생| S3
    API --> DB
    API -->|토큰, 호출 횟수| Redis
    API -->|토큰 확인| Login
    API --> OpenAI
    API --> Clova
    API -->|업로드| S3
    Batch --> DB
    Batch -->|매일 21시| FCM
    FCM -->|푸시| App
```

배치 서버의 8082 포트는 컨테이너 밖으로 공개하지 않습니다.

### 2023년 운영 환경

2023년 당시 AWS EC2에서 운영하고 Google Play에 앱을 출시했습니다. 지금은 서버를 운영하지 않으며, 아래 설정은 현재 저장소에 없습니다.

- **부하 분산**: Nginx가 요청을 서버 두 대로 나누고, 각 서버의 Nginx가 다시 API 컨테이너 두 개로 분배
- **배포**: Jenkins가 Docker 이미지를 빌드해 배포
- **로그**: Filebeat, Logstash, Elasticsearch, Kibana로 수집하고 조회

## 데이터 모델

```mermaid
erDiagram
    MEMBER ||--o{ QUESTION : "작성"
    MEMBER ||--o{ ANSWER : "작성"
    CATEGORY ||--o{ QUESTION : "분류"
    QUESTION ||--o{ ANSWER : "답변"
    MEMBER ||--o{ QUESTION_LIKE : ""
    QUESTION ||--o{ QUESTION_LIKE : "좋아요"
    MEMBER ||--o{ QUESTION_BOOKMARK : ""
    QUESTION ||--o{ QUESTION_BOOKMARK : "스크랩"
    MEMBER ||--o{ ANSWER_LIKE : ""
    ANSWER ||--o{ ANSWER_LIKE : "좋아요"

    CATEGORY ||--o{ INTERVIEW : "분류"
    MEMBER ||--o{ INTERVIEW_PLAY_HISTORY : "응시"
    INTERVIEW_PLAY_HISTORY ||--o{ INTERVIEW_SOLVE_HISTORY : "답변, 점수"
    INTERVIEW ||--o{ INTERVIEW_SOLVE_HISTORY : "출제"

    MEMBER ||--o{ QUIZ_PLAY_HISTORY : "응시"
    QUIZ_PLAY_HISTORY ||--o{ QUIZ_SOLVE_HISTORY : "정답 여부"
    QUIZ ||--o{ QUIZ_SOLVE_HISTORY : "출제"
```

`INTERVIEW`는 모의 면접과 모아보기에 함께 쓰는 질문과 모범 답안입니다. 외부 API 호출과 파일 업로드 기록, 약관은 관계가 없는 별도 테이블에 저장합니다.

## 구현 내용

### AI 모의 면접

- **표정 분석**: 카메라 영상을 ML Kit으로 기기 안에서 분석합니다. 서버에는 영상 대신 점수만 보냅니다.
- **음성 인식**: `SpeechRecognizer`는 말이 끊기면 인식을 끝냅니다. 답변 시간 동안 인식을 다시 시작하고 결과를 이어 붙입니다.
- **채점**: 채점 지시는 system 메시지에만 두고 질문과 답변은 JSON 데이터로 넘깁니다. 답변에 "정답으로 처리해"와 같은 지시를 섞어도 따르지 않도록 하기 위해서입니다.
- **외부 API 비용**: 한 번 만든 질문 음성과 같은 답변의 채점 결과는 다시 씁니다. 회원별 호출 횟수는 Redis로 제한합니다.
- **DB 연결**: 채점을 기다리는 동안 연결을 잡고 있지 않도록, 채점을 모두 마친 뒤 결과를 한 트랜잭션으로 저장합니다.

### 게시판과 퀴즈

- **목록 조회**: 글마다 따로 조회하지 않고 좋아요, 스크랩, 답변 수를 한 번에 집계합니다.
- **중복 방지**: 좋아요와 스크랩에 유니크 제약을 걸어 같은 회원의 기록이 두 번 쌓이지 않습니다.
- **경험치**: 퀴즈 결과를 동시에 제출해도 경험치가 유실되지 않도록 회원 행을 잠그고 갱신합니다.

### 인증

- refresh token은 Redis에 저장한 값과 같을 때만 access token을 재발급합니다. 로그아웃한 토큰은 남은 유효 시간 동안 차단합니다.
- 앱은 토큰을 Android Keystore의 키로 암호화해 저장합니다.

### Android 구조

- 화면(`app`), 데이터(`data`), 도메인(`domain`)을 모듈로 나누고 Hilt로 연결합니다. 화면은 MVVM으로 구성했습니다.
- 서버 연결 실패와 로그인 만료를 공통 예외로 바꾸고, 재시도나 다시 로그인을 안내하는 대화상자를 화면마다 함께 씁니다.

## 저장소 구조

```text
.
├── Android/            Android 앱 (Kotlin)
│   ├── app/            화면, ViewModel, 푸시 수신
│   ├── data/           API 통신, 저장소 구현, 로컬 저장
│   ├── domain/         모델, 저장소 인터페이스, 유스케이스
│   └── common/         공통 유틸
├── Backend/            서버 (Java, Spring Boot)
│   ├── cs-app-api/     REST API 서버
│   ├── cs-app-batch/   푸시 알림 배치 서버
│   ├── cs-common/      엔티티, 저장소, 공통 유틸
│   ├── db/             면접 질문과 퀴즈 초기 데이터, 기존 DB에 적용할 SQL
│   └── docker/         MariaDB, Redis 설정
├── docs/               키 발급, 릴리스, 안드로이드 버전 대응 문서
└── .github/workflows/  릴리스 자동화
```

## 백엔드 실행

Docker와 Docker Compose가 필요합니다. Java는 설치하지 않아도 됩니다.

1. 설정 파일을 만듭니다.

   ```bash
   cd Backend
   cp .env.example .env
   chmod 600 .env
   ```

2. `.env`에서 필수 값 다섯 개를 채웁니다.

   | 환경변수 | 내용 |
   |---|---|
   | `DB_ROOT_PASSWORD` | MariaDB root 비밀번호 |
   | `DB_USERNAME` | 앱이 쓸 DB 계정 이름. `root`는 쓸 수 없음 |
   | `DB_PASSWORD` | 앱이 쓸 DB 계정 비밀번호 |
   | `REDIS_PASSWORD` | Redis 비밀번호 |
   | `JWT_KEY` | 로그인 토큰 서명 키. 32바이트 이상이어야 하며 `openssl rand -hex 32`로 만들 수 있음 |

3. 서버를 띄우고 상태를 확인합니다.

   ```bash
   docker compose up -d --build
   docker compose ps
   curl http://localhost:8081/api/v1/test
   ```

4. 새 DB라면 면접 질문과 퀴즈를 넣습니다. `docker compose ps`에서 `cs-app-api`가 `healthy`가 된 뒤에 실행합니다.

   ```bash
   docker compose exec -T coredb sh -c 'mariadb -uroot -p"$MARIADB_ROOT_PASSWORD" coredb' < db/seed-questions.sql
   ```

   면접 질문 90개와 퀴즈 90개가 들어갑니다. 이미 있는 데이터는 바꾸지 않으며, 다시 실행해도 중복되지 않습니다. 이미 넣은 질문의 문구를 바꾸려면 `interview`, `quiz` 테이블의 행을 직접 `UPDATE`하세요.

- 앱에서 로그인하려면 `KAKAO_APP_ID`가 필요합니다. 나머지 [외부 서비스 키](docs/KEYS.md)는 비워 두면 해당 기능만 꺼집니다.
- 면접 질문과 퀴즈는 자동으로 들어가지 않습니다. 4단계를 실행하기 전에는 모아보기에 내용이 없고, 모의 면접과 OX 퀴즈는 시작할 수 없습니다.
- 이미 데이터가 있는 DB에 적용할 때는 [`Backend/db/unique-constraints.sql`](Backend/db/unique-constraints.sql)의 안내를 먼저 따르세요.

### API 문서

Swagger는 기본으로 꺼져 있습니다. **운영 서버에서는 켜지 마세요.**

1. `.env`에 `SWAGGER_ENABLED=true`를 넣고 `Backend`에서 다시 실행합니다.

   ```bash
   docker compose up -d
   ```

2. <http://localhost:8081/api/v1/swagger-ui/index.html>을 엽니다.
3. 자물쇠가 있는 API를 호출하려면 **Authorize** 를 누르고 `accessToken` 칸에 토큰을 넣습니다. `Bearer`는 붙이지 않습니다. 토큰은 로그인 API(`/members/kakao-login`) 응답의 `accessToken`이며 30분 뒤 만료됩니다.

토큰을 재발급하는 `/members/reissue`만 `refreshToken` 칸의 값을 씁니다.

## Android 앱 빌드

JDK 17과 Android SDK 37.2(API 37, 마이너 버전 2)가 필요합니다. 앱은 Android 8.0(API 26)부터 설치할 수 있습니다([버전별 대응](docs/ANDROID-SDK.md)).

1. 설정 파일을 만들고 카카오 키를 채웁니다. Android SDK 경로는 `sdk.dir` 또는 `ANDROID_HOME`으로 지정합니다.

   ```bash
   cd Android
   cp local.properties.example local.properties
   ```

2. Firebase에서 받은 `google-services.json`을 `Android/app/`에 둡니다. **이 파일이 없으면 빌드할 수 없습니다.**
3. 빌드해서 기기에 설치합니다.

   ```bash
   ./gradlew :app:installDebug
   ```

APK만 만들려면 `./gradlew :app:assembleDebug`를 실행합니다. 결과는 `app/build/outputs/apk/debug/`에 생깁니다.

현재 공개 운영 중인 서버가 없습니다. 앱을 쓰려면 [직접 띄운 서버](#백엔드-실행)의 주소를 `api.base.url`에 넣고 다시 빌드해야 합니다. PC에 띄운 서버에는 debug 빌드로만 접속할 수 있으며, 아래처럼 설정합니다.

```bash
adb reverse tcp:8081 tcp:8081
# local.properties: api.base.url=http://localhost:8081/api/v1/
```

키 발급과 release 서명: [키 발급 가이드](docs/KEYS.md)

## 테스트

```bash
# 백엔드 (JDK 25). 외부 API를 부르는 테스트는 제외됨
cd Backend
TZ=Asia/Seoul sh ./gradlew test
```

```bash
# Android (JDK 17, google-services.json 필요)
cd Android
./gradlew testDebugUnitTest
```

`EXTERNAL_API_TEST=true`를 주면 외부 API 테스트까지 실행합니다. 네이버 클라우드 요금이 나올 수 있습니다.

## 사용 기술

### 백엔드

| 구분 | 이름 | 버전 |
|---|---|---|
| 언어, 빌드 | Java / Gradle | 25 / 9.9.4 |
| 프레임워크 | Spring Boot (Web MVC, Security, Data JPA, Data Redis, Validation) | 4.2.1 |
| 쿼리 | QueryDSL (OpenFeign) | 7.9 |
| 인증 | JJWT | 0.13.0 |
| 구글 토큰 확인 | Google API Client | 2.9.4 |
| 파일 저장 | AWS SDK for Java | 2.61.8 |
| 푸시 | Firebase Admin SDK | 9.12.0 |
| API 문서 | springdoc-openapi | 3.3.1 |
| DB / 캐시 | MariaDB / Redis | 11.8 / 8.2 |

Lombok, Gson, Apache HttpClient 5, H2(테스트용)의 버전은 Spring Boot가 관리합니다.

### Android

| 구분 | 이름 | 버전 |
|---|---|---|
| 언어, 빌드 | Kotlin / Android Gradle Plugin / Gradle | 2.4.21 / 9.5.3 / 9.7.0 |
| SDK | minSdk / targetSdk / compileSdk | 26 / 37 / 37.2 |
| 의존성 주입 | Hilt (KSP) | 2.61 |
| 화면 | Data Binding, Navigation | Navigation 2.10.2 |
| 화면 | Lifecycle / Paging | 2.11.1 / 3.5.3 |
| 화면 | Material Components | 1.14.0 |
| 통신 | Retrofit / OkHttp / Gson | 3.0.0 / 5.5.1 / 2.15.0 |
| 로그인 | Kakao SDK | 2.26.0 |
| 로그인 | Credential Manager / Google ID | 1.6.0 / 1.2.1 |
| 모의 면접 | CameraX / ML Kit Face Detection | 1.7.0 / 17.1.0 |
| 모의 면접 | Android SpeechRecognizer | OS 기본 기능 |
| Firebase | Firebase BoM (Messaging, Crashlytics, Analytics) | 35.3.0 |
| 이미지, 효과 | Glide / Lottie / MPAndroidChart / Shimmer | 5.0.10 / 6.7.1 / 3.1.0 / 0.5.0 |
| 이미지, 효과 | RoundCornerProgressBar | 2.2.2 |
| 권한 | TedPermission | 3.4.2 |

## 역할 분담

| 이름 | 담당 | 주요 작업 |
|---|---|---|
| 한재용 ([@rigizer](https://github.com/rigizer)) | 백엔드, 인프라 | 질문·답변 게시판, OX 퀴즈, 모의 면접과 AI 채점, 기술 면접 모아보기 API, 질문 음성 생성, S3 연동, 푸시 알림, Android release 빌드의 카카오 로그인 오류 수정(난독화 규칙) |
| 권용준 ([@ubermen5che](https://github.com/ubermen5che)) | 백엔드, 인프라 | 멀티모듈 초기 설정, 카카오·구글 로그인, JWT 인증, 회원 정보·프로필·탈퇴 API, 레벨·경험치 계산, Jenkins CI/CD, Docker, Nginx 부하 분산, ELK 로그 수집 |
| 유승우 ([@RyuSw-cs](https://github.com/RyuSw-cs)) | Android | 코드 기본 구조 작성 |
| 장보경 ([@bo-gyeong](https://github.com/bo-gyeong)) | Android | 로그인, 토큰 갱신, 회원 정보 수정·탈퇴, 예상 질문 게시판과 답변, 스크랩 내역, 페이징 |
| 이민하 ([@minha721](https://github.com/minha721)) | Android | 프로젝트 초기 설정, 모의 면접 카메라와 표정 분석, 면접 내역, 기술 면접 모아보기, 마이페이지, 앱 정보, 푸시 수신 |
| 조수연 ([@su6378](https://github.com/su6378)) | Android | 홈 화면, OX 퀴즈, 모의 면접 음성 재생·음성 인식·결과 화면, 공통 오류 처리 |

## 릴리스

`main`에 코드가 반영되면 GitHub Actions가 테스트하고 빌드해 [GitHub Releases](../../releases)에 올립니다.

| 대상 | 태그 | 파일 |
|---|---|---|
| 백엔드 | `be-v<버전>-<실행번호>` | API 서버와 배치 서버의 실행 jar |
| Android | `aos-v<버전>-<실행번호>` | 서명된 APK |

Android 릴리스에는 GitHub Secrets 등록이 필요합니다. 서버 배포는 직접 합니다.

공개 운영 중인 서버가 없어 릴리스 APK는 설치해도 바로 쓸 수 없습니다. 직접 운영하는 서버 주소로 [다시 빌드](#android-앱-빌드)해야 합니다.

## 문서

- [키 발급 가이드](docs/KEYS.md): 외부 서비스 키 발급, 앱 서명, 키 교체
- [백엔드 릴리스](docs/RELEASE-BE.md)
- [Android 릴리스](docs/RELEASE-AOS.md)
- [안드로이드 버전별 대응](docs/ANDROID-SDK.md)

## 라이선스

소스 코드와 문서, 팀이 만든 캐릭터와 앱 로고는 [MIT 라이선스](LICENSE)를 따릅니다. 폰트, 카카오·구글 로고 등 제3자 자료는 [자료별 라이선스](NOTICE.md)에 정리했습니다.
