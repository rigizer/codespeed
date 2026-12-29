# 코드스피드 (CodeSpeed)

CS 지식을 익히고, 퀴즈로 확인하고, AI 모의 면접으로 연습하는 기술 면접 준비 Android 앱입니다.
2023년 4월부터 개발한 팀 프로젝트(S08P31D208)이며, Android 앱과 Spring Boot 서버로 이루어져 있습니다.

## 목차

- [주요 기능](#주요-기능)
- [화면](#화면)
- [시스템 구성](#시스템-구성)
- [저장소 구조](#저장소-구조)
- [백엔드 실행](#백엔드-실행)
- [Android 앱 빌드](#android-앱-빌드)
- [테스트](#테스트)
- [사용 기술](#사용-기술)
- [역할 분담](#역할-분담)
- [릴리스](#릴리스)
- [문서](#문서)

## 주요 기능

| 기능 | 내용 |
|---|---|
| 기술 면접 모아보기 | 네트워크, 운영체제, 데이터베이스, 자료구조, 디자인패턴, 프로그래밍언어 중 하나를 골라 질문과 답을 학습 |
| 기술 면접 예상 질문 | 질문과 답변을 작성하고 좋아요와 스크랩을 남기는 게시판. 카테고리 필터, 정렬, Best 질문과 Best 답변 제공 |
| AI 모의 면접 | 무작위 질문 3개를 음성으로 듣고 1분 안에 말로 답변. 답변은 글로 바꿔 AI가 채점하고, 카메라로 표정(웃는 정도)을 분석해 결과를 그래프로 표시 |
| OX 퀴즈 | 무작위 10문제를 풀고 맞힌 만큼 경험치를 얻어 레벨 상승 |
| 마이페이지 | 레벨과 경험치, 모의 면접 내역, 스크랩 내역, 프로필 수정, 알림 설정 |
| 푸시 알림 | 매일 21시에 학습 알림 발송 |

로그인은 카카오 계정으로 합니다. 구글 로그인도 구현되어 있지만 앱 1.5에서는 버튼을 숨겨 두었습니다.

## 화면

가상 데이터로 Android 에뮬레이터에서 찍은 화면입니다. 면접 결과의 표정 점수는 카메라에 얼굴이 인식되지 않으면 0점으로 나옵니다.

<table>
  <tr>
    <td align="center" valign="top">
      <img src="docs/images/01-login.png" width="240" alt="로그인 화면: 카카오 계정으로 로그인"><br>
      <b>로그인</b><br>카카오 계정으로 로그인
    </td>
    <td align="center" valign="top">
      <img src="docs/images/02-home.png" width="240" alt="홈 화면: 학습 메뉴와 카테고리별 Best 질문"><br>
      <b>홈</b><br>학습 메뉴와 카테고리별 Best 질문
    </td>
    <td align="center" valign="top">
      <img src="docs/images/03-archive.png" width="240" alt="기술 면접 모아보기 화면: 카테고리별 질문과 답 학습"><br>
      <b>기술 면접 모아보기</b><br>카테고리별 질문과 답 학습
    </td>
  </tr>
  <tr>
    <td align="center" valign="top">
      <img src="docs/images/04-question-board.png" width="240" alt="예상 질문 목록 화면: 카테고리 필터와 정렬, 질문 작성"><br>
      <b>예상 질문 목록</b><br>카테고리 필터와 정렬, 질문 작성
    </td>
    <td align="center" valign="top">
      <img src="docs/images/05-question-detail.png" width="240" alt="예상 질문 상세 화면: 추천, 스크랩과 Best 답변"><br>
      <b>예상 질문 상세</b><br>추천, 스크랩과 Best 답변
    </td>
    <td align="center" valign="top">
      <img src="docs/images/06-interview.png" width="240" alt="모의 면접 화면: 질문을 듣고 답변 시작"><br>
      <b>모의 면접</b><br>질문을 듣고 답변 시작
    </td>
  </tr>
  <tr>
    <td align="center" valign="top">
      <img src="docs/images/07-interview-result.png" width="240" alt="면접 결과 화면: 표정 점수와 AI 채점 결과"><br>
      <b>면접 결과</b><br>표정 점수와 AI 채점 결과
    </td>
    <td align="center" valign="top">
      <img src="docs/images/08-quiz.png" width="240" alt="OX 퀴즈 화면: 제한 시간 60초 안에 O 또는 X 선택"><br>
      <b>OX 퀴즈</b><br>제한 시간 60초 안에 O 또는 X 선택
    </td>
    <td align="center" valign="top">
      <img src="docs/images/09-quiz-result.png" width="240" alt="퀴즈 결과 화면: 맞힌 문제 수와 얻은 경험치"><br>
      <b>퀴즈 결과</b><br>맞힌 문제 수와 얻은 경험치
    </td>
  </tr>
  <tr>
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
│   ├── db/             기존 DB에 적용할 SQL
│   └── docker/         MariaDB, Redis 설정
├── docs/               키 발급, 릴리스, 안드로이드 버전 대응 문서
└── .github/workflows/  릴리스 자동화
```

## 백엔드 실행

Docker와 Docker Compose가 필요합니다. Java는 컨테이너 안에서 쓰므로 따로 설치하지 않아도 됩니다.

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

- 외부 서비스 키는 비워 두어도 서버가 뜨고, 해당 기능만 동작하지 않습니다. 앱에서 로그인하려면 `KAKAO_APP_ID`가 필요합니다. 발급 방법은 [키 발급 가이드](docs/KEYS.md)에 있습니다.
- API 문서(Swagger)는 기본으로 꺼져 있습니다. 보는 방법은 [API 문서](#api-문서)에 있습니다.
- 새 DB에는 면접 질문과 퀴즈가 들어 있지 않습니다. 모의 면접과 퀴즈를 쓰려면 데이터를 직접 넣어야 합니다.
- 이미 데이터가 있는 DB에 적용할 때는 [`Backend/db/unique-constraints.sql`](Backend/db/unique-constraints.sql)의 안내를 먼저 따르세요.

### API 문서

1. `.env`에 `SWAGGER_ENABLED=true`를 넣고 `Backend`에서 다시 실행합니다.

   ```bash
   docker compose up -d
   ```

2. <http://localhost:8081/api/v1/swagger-ui/index.html>을 엽니다.
3. 자물쇠가 있는 API를 호출하려면 **Authorize** 를 누르고 `accessToken` 칸에 토큰을 넣습니다. `Bearer`는 붙이지 않습니다. 토큰은 로그인 API(`/members/kakao-login`) 응답의 `accessToken`이며 30분 뒤 만료됩니다.

토큰을 재발급하는 `/members/reissue`만 `refreshToken` 칸의 값을 씁니다. 운영 서버에서는 API 문서를 켜지 마세요.

## Android 앱 빌드

JDK 17과 Android SDK 37.2(API 37, 마이너 버전 2)가 필요합니다. 앱은 Android 8.0(API 26) 이상에서 설치할 수 있습니다. 버전별로 바뀐 동작과 확인 범위는 [안드로이드 버전별 대응](docs/ANDROID-SDK.md)에 있습니다.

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

앱은 기본으로 운영 서버에 접속합니다. PC에 띄운 서버를 쓰려면 다음과 같이 설정하고 다시 빌드합니다. debug 빌드에서만 됩니다.

```bash
adb reverse tcp:8081 tcp:8081
# local.properties: api.base.url=http://localhost:8081/api/v1/
```

키 발급과 release 서명 방법은 [키 발급 가이드](docs/KEYS.md)에 있습니다.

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

`EXTERNAL_API_TEST=true`를 주면 외부 API 테스트도 실행하며, 네이버 클라우드 요금이 나올 수 있습니다.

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

커밋 이력과 팀원 확인을 바탕으로 정리했습니다.

| 이름 | 담당 | 주요 작업 |
|---|---|---|
| 한재용 ([@rigizer](https://github.com/rigizer)) | 백엔드, 인프라 | 질문·답변 게시판, OX 퀴즈, 모의 면접과 AI 채점, 기술 면접 모아보기 API, 질문 음성 생성, S3 연동, 푸시 알림, Android release 빌드의 카카오 로그인 오류 수정(난독화 규칙) |
| 권용준 (@ubermen5ch1308) | 백엔드, 인프라 | 멀티모듈 초기 설정, 카카오·구글 로그인, JWT 인증, 회원 정보·프로필·탈퇴 API, 레벨·경험치 계산 |
| 유승우 | Android | 코드 기본 구조 작성 |
| 장보경 (@jjjjyj4870) | Android | 로그인, 토큰 갱신, 회원 정보 수정·탈퇴, 예상 질문 게시판과 답변, 스크랩 내역, 페이징 |
| 이민하 (@m0721) | Android | 프로젝트 초기 설정, 모의 면접 카메라와 표정 분석, 면접 내역, 기술 면접 모아보기, 마이페이지, 앱 정보, 푸시 수신 |
| 조수연 (@josooyeon11) | Android | 홈 화면, OX 퀴즈, 모의 면접 음성 재생·음성 인식·결과 화면, 공통 오류 처리 |

## 릴리스

`main`에 코드가 반영되면 GitHub Actions가 테스트하고 빌드해 [GitHub Releases](../../releases)에 올립니다.

| 대상 | 태그 | 파일 |
|---|---|---|
| 백엔드 | `be-v<버전>-<실행번호>` | API 서버와 배치 서버의 실행 jar |
| Android | `aos-v<버전>-<실행번호>` | 서명된 APK |

Android 릴리스에는 GitHub Secrets 등록이 필요합니다. 서버에 자동으로 배포하지는 않습니다.

## 문서

- [키 발급 가이드](docs/KEYS.md): 외부 서비스 키 발급, 앱 서명, 유출된 키 교체
- [백엔드 릴리스](docs/RELEASE-BE.md)
- [Android 릴리스](docs/RELEASE-AOS.md)
- [안드로이드 버전별 대응](docs/ANDROID-SDK.md)
