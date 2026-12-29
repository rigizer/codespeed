# 키 발급 가이드

저장소를 처음 받은 개발자가 백엔드 서버와 Android 앱(1.5) 실행에 필요한 값을 직접 준비하는 방법입니다.

발급 절차와 서비스 상태는 2026-12-29에 확인했습니다. 공식 문서로 확인하지 못한 내용에는 **[미확인]** 을 붙였습니다.

Git 기록에 남아 있는 예전 키와 비밀번호는 노출된 것으로 보고 사용하지 마세요. 폐기 방법은 [10장](#10-유출된-키-폐기와-재발급)에 있습니다.

## 목차

1. [서버만 띄우기: 최소 값](#1-서버만-띄우기-최소-값)
2. [기능별로 추가로 필요한 키](#2-기능별로-추가로-필요한-키)
3. [OpenAI: 면접 답변 채점](#3-openai-면접-답변-채점)
4. [AWS S3: 이미지와 음성 파일 저장](#4-aws-s3-이미지와-음성-파일-저장)
5. [네이버 클라우드 CLOVA Voice: 면접 질문 음성](#5-네이버-클라우드-clova-voice-면접-질문-음성)
6. [Firebase: 앱 빌드와 푸시 알림](#6-firebase-앱-빌드와-푸시-알림)
7. [카카오 로그인](#7-카카오-로그인)
8. [구글 로그인](#8-구글-로그인)
9. [Android 앱 설정과 release 서명](#9-android-앱-설정과-release-서명)
10. [유출된 키 폐기와 재발급](#10-유출된-키-폐기와-재발급)

## 1. 서버만 띄우기: 최소 값

외부 서비스에 가입하지 않아도 아래 다섯 값만 있으면 DB, Redis, API 서버, 배치 서버가 뜹니다. Docker와 Docker Compose가 필요합니다.

| 환경변수 | 내용 | 만드는 방법 |
|---|---|---|
| `DB_ROOT_PASSWORD` | MariaDB root 비밀번호 | `openssl rand -hex 24` |
| `DB_USERNAME` | 앱이 쓸 DB 계정 이름 | 직접 정함. `root`는 쓸 수 없음 |
| `DB_PASSWORD` | 앱이 쓸 DB 계정 비밀번호 | `openssl rand -hex 24` |
| `REDIS_PASSWORD` | Redis 비밀번호 | `openssl rand -hex 24` |
| `JWT_KEY` | 로그인 토큰 서명 키 | `openssl rand -hex 32` |

1. 설정 파일을 복사합니다.

   ```bash
   cd Backend
   cp .env.example .env
   chmod 600 .env
   ```

2. `.env`를 열어 다섯 값을 채웁니다. 비밀번호와 키는 명령을 매번 새로 실행해 서로 다른 값을 넣습니다.
3. 서버를 띄우고 상태를 확인합니다.

   ```bash
   docker compose up -d --build
   docker compose ps
   ```

API 서버는 8081 포트로 공개됩니다. MariaDB(3306)와 Redis(6379)는 이 PC에서만 접속할 수 있고, 배치 서버는 포트를 공개하지 않습니다. 포트가 겹치면 `.env`의 `API_PUBLISH_PORT`, `DB_PUBLISH_PORT`, `REDIS_PUBLISH_PORT`를 바꿉니다.

**알아둘 점**

- `JWT_KEY`는 32바이트 이상이어야 하며, 짧으면 API 서버가 뜨지 않습니다. HS256의 최소 길이입니다([RFC 7518](https://www.rfc-editor.org/rfc/rfc7518.html)). `openssl rand -hex 32`는 64자를 만듭니다.
- 비밀번호를 16진수로 만들면 특수문자 문제가 없습니다. 직접 정한 값에 `$`가 있으면 작은따옴표로 감쌉니다.
- DB 계정과 비밀번호는 DB 볼륨을 처음 만들 때만 적용됩니다. 나중에 바꾸는 방법은 [10장](#10-유출된-키-폐기와-재발급)을 보세요.
- `.env`는 Git에서 제외되어 있습니다. 실제 값을 `.env.example`이나 `application*.yml`에 적지 마세요.

### 서버 동작 설정

발급받는 값이 아니며, 비워 두면 기본값을 씁니다.

| 환경변수 | 기본값 | 내용 |
|---|---|---|
| `DDL_AUTO` | `update` | 테이블 자동 변경 방식. 새 DB는 `update`로 처음 한 번 띄워 테이블을 만들고, 운영은 `validate`를 권장 |
| `SHOW_SQL` | `false` | 실행하는 SQL 출력. 운영에서는 켜지 않음 |
| `SWAGGER_ENABLED` | `false` | API 문서 공개. `true`면 `/api/v1/swagger-ui/index.html`에서 볼 수 있음. 운영에서는 켜지 않음 |
| `INTERVIEW_HOURLY_LIMIT` | `20` | 회원 한 명이 1시간 동안 제출할 수 있는 면접 결과 수 |
| `TTS_HOURLY_LIMIT` | `60` | 회원 한 명이 1시간 동안 새로 만들 수 있는 질문 음성 수 |

이미 데이터가 있는 DB에 처음 적용할 때는 `Backend/db/unique-constraints.sql`의 안내를 먼저 따르세요.

## 2. 기능별로 추가로 필요한 키

필요한 기능의 키만 발급받으면 됩니다. 비워 두면 해당 기능만 동작하지 않습니다.

### 백엔드 (`Backend/.env`)

값을 바꾼 뒤에는 `docker compose up -d`를 다시 실행합니다.

| 기능 | 환경변수 | 비용 | 없을 때 안 되는 기능 |
|---|---|---|---|
| 면접 답변 채점 | `OPENAI_API_KEY`, `OPENAI_MODEL` | 유료, 토큰당 과금 | AI 모의면접 채점 |
| 파일 저장 | `AWS_S3_BUCKET`, `AWS_S3_REGION`, `AWS_S3_ACCESS_KEY`, `AWS_S3_SECRET_KEY` | 사용량 과금, 신규 계정은 크레딧 제공 | 프로필 이미지 변경, 면접 질문 음성 저장 |
| 면접 질문 음성 | `NAVER_CLOVA_CLIENT_ID`, `NAVER_CLOVA_CLIENT_SECRET`과 위 S3 값 | 유료, **호출이 없어도 기본 요금 발생** | 면접 질문 읽어주기 |
| 카카오 로그인 | `KAKAO_APP_ID` | 무료 쿼터 제공 | 카카오 로그인. 앱 1.5에서는 **로그인할 방법이 없어짐** |
| 구글 로그인 | `GOOGLE_CLIENT_ID` | 무료 | 구글 로그인 |
| 푸시 알림 | `FIREBASE_CREDENTIALS_FILE` | 무료 | 매일 21시 푸시 알림. 배치 서버는 뜸 |

`KAKAO_APP_ID`는 비밀 값이 아닙니다. 서버는 이 값으로 카카오 토큰이 우리 앱에서 발급된 것인지 확인한 뒤 사용자 정보를 조회합니다.

### Android 앱

| 기능 | 넣는 위치 | 비용 | 없을 때 |
|---|---|---|---|
| 앱 빌드, 푸시 수신, Crashlytics | `Android/app/google-services.json` | 무료 | **앱을 빌드할 수 없음** |
| 카카오 로그인 | `local.properties`의 `kakao.native.key`, `kakao.manifest.key` | 무료 쿼터 제공 | 빌드는 되지만 로그인할 수 없음 |
| 구글 로그인 | `local.properties`의 `google.client.id` | 무료 | 1.5에서는 버튼이 숨겨져 있어 영향 없음 |
| release 서명 | `local.properties`의 `release.*` 네 값 | 무료 | 서명된 release 파일을 만들 수 없음 |

**앱에는 네이버 키가 필요 없습니다.** 앱 1.5는 Android 기본 음성 인식을 씁니다. 네이버 키는 백엔드의 CLOVA Voice에만 필요하며, 네이버 로그인(developers.naver.com)도 쓰지 않습니다.

앱까지 실행하려면 6장, 7장, 9장 순서로 진행하세요.

## 3. OpenAI: 면접 답변 채점

서버가 Chat Completions API로 답변이 맞는지 물어봅니다.

### 모델 정하기

`OPENAI_MODEL`을 비우면 `gpt-6-luna`를 씁니다. 다른 모델을 쓰려면 Chat Completions를 지원하는 모델 이름을 적으세요. 이 프로젝트가 처음에 쓰던 `gpt-3.5-turbo`는 2026-10-23에 종료되었습니다. 고르기 전에 [종료 목록](https://developers.openai.com/api/docs/deprecations)과 [요금](https://developers.openai.com/api/docs/pricing)을 확인하세요.

다음 두 모델은 확인일 기준으로 Chat Completions를 지원합니다.

| 모델 | 100만 토큰당 입력 / 출력 | 비고 |
|---|---|---|
| `gpt-6-luna` | $0.10 / $0.50 | 기본값. 저렴한 모델. **무료 등급에서는 쓸 수 없음** |
| `gpt-5.6-terra` | $2.00 / $12.00 | OpenAI가 안내한 `gpt-3.5-turbo`의 대체 모델 |

모델을 바꾼 뒤에는 채점 결과를 확인하세요. 서버는 응답의 첫 단어가 "네"나 "예"일 때만 정답으로 처리합니다. 답변은 한 번에 최대 3개를 채점하고, 답변마다 API를 한 번 호출합니다.

### 키 발급

1. [platform.openai.com](https://platform.openai.com/)에 가입합니다. 첫 키를 만들 때 휴대전화 인증이 필요합니다.
2. [Billing](https://platform.openai.com/settings/organization/billing/overview)에서 결제수단을 등록하고 크레딧을 충전합니다. 기본 모델 `gpt-6-luna`는 유료 등급부터 쓸 수 있습니다([모델 정보](https://developers.openai.com/api/docs/models/gpt-6-luna)). API 요금은 ChatGPT 구독과 별도입니다.
3. [조직 설정](https://platform.openai.com/settings/organization)에서 프로젝트를 고르고 **API Keys** 의 **+ Create new secret key** 를 누릅니다.
4. **Permissions** 를 **Restricted** 로 바꾸고 **Model capabilities** 만 **Request** 로 허용합니다. 나머지는 **None** 으로 둡니다. 권한 이름은 공식 권한 문서 기준이며 화면 표기는 조금 다를 수 있습니다.
5. 키를 `OPENAI_API_KEY`에 넣습니다.

문서: [빠른 시작](https://developers.openai.com/api/docs/quickstart), [키 권한 설정](https://help.openai.com/en/articles/8867743-assign-api-key-permissions), [권한 목록](https://developers.openai.com/api/docs/guides/rbac)

## 4. AWS S3: 이미지와 음성 파일 저장

서버는 `image/`와 `audio/` 아래에 파일을 올리고, 앱은 그 파일의 URL을 바로 엽니다. 그래서 업로드 권한과 공개 읽기 설정이 모두 필요합니다.

**비용**: 사용량만큼 과금됩니다. 신규 계정은 가입할 때 100달러, 활동에 따라 최대 100달러의 크레딧을 더 받습니다. 무료 플랜은 6개월이 지나거나 크레딧을 다 쓰면 끝나고 계정이 닫힙니다([플랜 안내](https://docs.aws.amazon.com/awsaccountbilling/latest/aboutv2/free-tier-plans.html)). 가입할 때 결제수단이 필요한지와 서울 리전 단가는 **[미확인]** 입니다.

### 버킷 만들기

1. [S3 콘솔](https://console.aws.amazon.com/s3/) 위쪽에서 리전을 서울(`ap-northeast-2`)로 바꿉니다. 리전은 나중에 바꿀 수 없습니다.
2. **General purpose buckets > Create bucket** 을 누르고 이름을 입력합니다. 이름에 점(`.`)은 쓰지 마세요.
3. **Object Ownership** 은 기본값인 **ACLs disabled** 로 둡니다.
4. **Block Public Access settings for this bucket** 에서 버킷 **정책(policy)** 관련 두 항목만 끄고, **ACL** 관련 두 항목은 켜 둡니다. 계정 수준에서 막혀 있으면 그 설정이 우선합니다.
5. **Create bucket** 을 누릅니다.
6. 만든 버킷의 **Permissions > Bucket policy > Edit** 에 아래 정책을 넣고 **Save changes** 를 누릅니다. `YOUR_BUCKET`은 버킷 이름으로 바꿉니다.

   ```json
   {
     "Version": "2012-10-17",
     "Statement": [{
       "Sid": "PublicReadMedia",
       "Effect": "Allow",
       "Principal": "*",
       "Action": "s3:GetObject",
       "Resource": [
         "arn:aws:s3:::YOUR_BUCKET/image/*",
         "arn:aws:s3:::YOUR_BUCKET/audio/*"
       ]
     }]
   }
   ```

7. 기본 프로필 이미지를 `image/ic_profile_default.png`로 올립니다. 서버가 이 경로를 기본 프로필 주소로 씁니다.

두 폴더의 파일은 URL을 아는 누구나 볼 수 있습니다. 공개하면 안 되는 파일을 넣지 마세요.

### 업로드 전용 키 만들기

1. [IAM 콘솔](https://console.aws.amazon.com/iam/)의 **Users** 에서 전용 사용자를 만듭니다. 콘솔 로그인 권한은 주지 않습니다.
2. 사용자에게 아래 정책만 연결합니다. 서버는 읽기, 목록 조회, 삭제를 하지 않습니다.

   ```json
   {
     "Version": "2012-10-17",
     "Statement": [{
       "Sid": "UploadMediaOnly",
       "Effect": "Allow",
       "Action": "s3:PutObject",
       "Resource": [
         "arn:aws:s3:::YOUR_BUCKET/image/*",
         "arn:aws:s3:::YOUR_BUCKET/audio/*"
       ]
     }]
   }
   ```

3. 사용자의 **Security credentials > Access keys** 에서 **Create access key** 를 누릅니다.
4. 용도로 **Other** 를 고르고 **Next**, **Create access key** 를 차례로 누릅니다.
5. secret key는 이 화면에서만 볼 수 있으므로 바로 저장합니다.

root 계정으로는 access key를 만들지 마세요.

### 넣는 값

| 환경변수 | 값 |
|---|---|
| `AWS_S3_BUCKET` | 버킷 이름 |
| `AWS_S3_REGION` | 버킷 리전. 비우면 `ap-northeast-2` |
| `AWS_S3_ACCESS_KEY` | access key ID |
| `AWS_S3_SECRET_KEY` | secret access key |

문서: [버킷 만들기](https://docs.aws.amazon.com/AmazonS3/latest/userguide/create-bucket-overview.html), [퍼블릭 액세스 차단](https://docs.aws.amazon.com/AmazonS3/latest/userguide/access-control-block-public-access.html), [버킷 정책](https://docs.aws.amazon.com/AmazonS3/latest/userguide/add-bucket-policy.html), [access key 관리](https://docs.aws.amazon.com/IAM/latest/UserGuide/access-keys-admin-managed.html)

## 5. 네이버 클라우드 CLOVA Voice: 면접 질문 음성

서버가 면접 질문을 음성으로 바꿔 S3에 저장합니다. **4장의 S3 설정도 필요합니다.** 상품은 **CLOVA Voice - Premium** 입니다.

**비용**: Application을 등록하는 순간부터 **호출이 없어도 기본 요금이 부과됩니다**. 검색으로 확인한 일본 리전 요금표는 월 90,000원(부가세 별도, 100만 자 포함), 초과분 1,000자당 100원입니다. 한국 리전 금액은 **[미확인]** 이므로 등록하기 전에 콘솔에서 확인하세요.

**이용 정책**: 공식 정책은 실시간 API 호출로만 이용하고, 음원을 저장해 재사용하려면 CLOVA Dubbing을 쓰도록 안내합니다. 이 서버는 음원을 S3에 저장해 재사용하므로, 운영에 쓰기 전에 네이버 클라우드에 문의하세요.

### 키 발급

1. [네이버 클라우드 플랫폼](https://www.ncloud.com/)에 가입하고 결제수단을 등록합니다. 결제수단이 없으면 콘솔을 쓸 수 없습니다.
2. 콘솔에서 **Menu > All Services > AI·NAVER API > AI·NAVER API > Application** 으로 이동합니다.
3. **[Application 등록]** 을 누르고, 처음이면 약관에 동의합니다.
4. 이름을 입력하고 Service 선택에서 **CLOVA Voice - Premium** 만 고릅니다.
5. 서비스 환경을 입력하고 **[등록]** 을 누릅니다. 이 항목은 Web, Android, iOS SDK용 값입니다. 서버에서만 호출할 때 비워 둘 수 있는지는 **[미확인]** 입니다.
6. 목록의 **[인증 정보]** 에서 Client ID를 `NAVER_CLOVA_CLIENT_ID`에, Client Secret을 `NAVER_CLOVA_CLIENT_SECRET`에 넣습니다.
7. **[한도 및 알림 설정] > [한도 설정]** 에서 일별, 월별 한도를 낮게 정합니다.

더 이상 쓰지 않으면 Application을 삭제해야 요금이 멈춥니다.

문서: [이용 신청](https://guide.ncloud-docs.com/docs/clovavoice-start), [이용 정책](https://guide.ncloud-docs.com/docs/clovavoice-policy), [한도 설정](https://guide.ncloud-docs.com/docs/clovavoice-application), [API](https://api.ncloud-docs.com/docs/ai-naver-clovavoice-ttspremium)

## 6. Firebase: 앱 빌드와 푸시 알림

앱용 파일과 서버용 키를 **같은 Firebase 프로젝트**에서 받아야 푸시가 전달됩니다. 무료 Spark 요금제로 충분하며 결제수단은 필요 없습니다.

### 앱: google-services.json

1. [Firebase 콘솔](https://console.firebase.google.com/)에서 프로젝트를 만듭니다.
2. 프로젝트 개요에서 **Android** 아이콘이나 **Add app** 을 누릅니다.
3. 패키지 이름 `com.d208.codespeed`를 입력하고 **Register app** 을 누릅니다.
4. **Download google-services.json** 으로 받은 파일을 `Android/app/google-services.json`에 둡니다.

이 파일은 비밀 값은 아니지만 프로젝트마다 다르며 Git에서 제외되어 있습니다.

### 서버: 서비스 계정 키

푸시 발송 권한만 가진 전용 계정을 만드는 방법을 권장합니다.

1. [Google Cloud 콘솔](https://console.cloud.google.com/iam-admin/serviceaccounts)의 **Service accounts** 에서 Firebase 프로젝트를 고르고 새 계정을 만듭니다.
2. **Firebase Cloud Messaging API Admin**(`roles/firebasecloudmessaging.admin`) 역할만 줍니다. 이름이 비슷한 **Firebase Cloud Messaging Admin** 으로는 메시지를 보낼 수 없습니다.
3. 계정 이메일을 누르고 **Keys > Add key > Create new key > JSON > Create** 를 선택합니다. 파일은 한 번만 받을 수 있습니다.

2024-05-03 이후에 만든 Google Cloud 조직은 키 생성이 기본으로 막혀 있습니다. 이때는 조직 정책 관리자에게 예외를 요청합니다.

시험용이라면 Firebase 콘솔의 **Settings > Service accounts > Generate New Private Key** 로 더 간단히 받을 수 있습니다. 이 기본 계정은 푸시 발송보다 넓은 권한을 가질 수 있습니다.

### 서버에 연결하기

1. 받은 파일을 `Backend/firebase/service-account.json`에 둡니다. `Backend/firebase/`는 Git에서 제외되어 있습니다.
2. `.env`에 **호스트 경로**를 적습니다. 상대 경로는 `./`로 시작해야 합니다.

   ```dotenv
   FIREBASE_CREDENTIALS_FILE=./firebase/service-account.json
   ```

3. **Linux에서는** 컨테이너의 앱 사용자(uid 10001)가 파일을 읽을 수 있어야 합니다.

   ```bash
   sudo chown 10001 firebase/service-account.json
   sudo chmod 400 firebase/service-account.json
   ```

4. `docker compose up -d`를 다시 실행합니다.

값을 비워 두면 배치 서버는 뜨지만 푸시는 보내지 못하고, 로그에 알림 전송을 비활성화한다는 경고가 남습니다. 경로를 적을 때는 파일을 먼저 두세요. 파일이 없으면 Docker가 같은 이름의 디렉터리를 만들 수 있습니다.

문서: [Android 설정](https://firebase.google.com/docs/android/setup), [Admin SDK 설정](https://firebase.google.com/docs/admin/setup), [역할](https://firebase.google.com/docs/projects/iam/roles-predefined-product), [서비스 계정 키](https://docs.cloud.google.com/iam/docs/keys-create-delete)

## 7. 카카오 로그인

앱 1.5에서 화면에 보이는 로그인 방법은 카카오 로그인뿐입니다.

1. [카카오디벨로퍼스 앱 관리 페이지](https://developers.kakao.com/console/app)에서 **앱 생성** 을 누르고 앱 이름, 회사명, 카테고리, 대표 도메인을 입력합니다. 개인은 회사명에 개발자를 나타내는 이름을 적어도 됩니다.
2. 두 값을 확인합니다. 서로 다른 값이므로 바꿔 넣지 않도록 주의하세요.
   - **앱 ID**: 앱 관리 페이지 위쪽의 앱 정보 영역이나 앱 목록에 있는 숫자입니다. 서버에 넣습니다.
   - **네이티브 앱 키**: **앱 > 플랫폼 키 > 네이티브 앱 키** 에 있습니다. Android 앱에 넣습니다.
3. **플랫폼 키** 화면에 패키지 이름 `com.d208.codespeed`와 키 해시를 등록합니다. 디버그 키 해시는 다음 명령으로 만듭니다.

   ```bash
   keytool -exportcert -alias androiddebugkey -keystore ~/.android/debug.keystore \
     -storepass android -keypass android | openssl sha1 -binary | openssl base64
   ```

   디버그 키는 PC마다 다르므로 개발자마다 등록해야 합니다. release 키 해시는 [9장](#9-android-앱-설정과-release-서명)에서 만든 키스토어로 구합니다.
4. **카카오 로그인 > 사용 설정** 에서 상태를 **ON** 으로 바꿉니다. 꺼져 있으면 `KOE004` 오류가 납니다.
5. 동의항목에서 **닉네임, 프로필 사진, 카카오계정(이메일)** 을 설정합니다. **이메일은 필수**입니다. 사용자가 이메일 제공에 동의하지 않았거나 카카오계정의 이메일이 인증되지 않았으면 서버가 로그인을 거부합니다. 닉네임과 프로필 사진은 없어도 로그인됩니다.

**이메일은 비즈 앱에서만 설정할 수 있습니다.** 사업자가 아니면 **앱 > 일반 > 비즈니스 정보** 에서 **개인 개발자 비즈 앱** 으로 전환합니다. 앱 아이콘 등록, 앱 소유자의 본인인증, 카카오비즈니스 통합 서비스 약관 동의가 필요합니다. 전환한 뒤 이메일 항목에 별도 심사가 필요한지는 **[미확인]** 입니다. 카카오 데브톡에는 바로 설정하라는 답변과 심사에서 반려된 사례가 모두 있습니다.

**비용**: 앱마다 월 300만 건의 무료 쿼터가 있고, 쿼터 문서의 유료 항목에 카카오 로그인은 보이지 않습니다.

**넣는 위치**

| 값 | 넣는 곳 |
|---|---|
| 앱 ID | `Backend/.env`의 `KAKAO_APP_ID` |
| 네이티브 앱 키 | `Android/local.properties`의 `kakao.native.key` |
| 네이티브 앱 키 앞에 `kakao`를 붙인 값 | `Android/local.properties`의 `kakao.manifest.key` |

카카오 앱을 새로 만들어 바꾸면 앱 ID도 달라지므로 서버와 Android 앱의 값을 함께 바꿔야 합니다.

문서: [Android 시작하기](https://developers.kakao.com/docs/ko/android/getting-started), [카카오 로그인 설정](https://developers.kakao.com/docs/ko/kakaologin/prerequisite), [앱 ID 확인과 앱 설정](https://developers.kakao.com/docs/ko/app-setting/app), [쿼터](https://developers.kakao.com/docs/ko/getting-started/quota)

## 8. 구글 로그인

**앱 1.5에서는 구글 로그인 버튼이 숨겨져 있습니다.** 버튼을 다시 켜거나 서버의 구글 로그인 API를 시험할 때만 진행하세요.

앱은 Credential Manager로 구글 계정을 고르고, 받은 ID 토큰을 서버가 확인합니다. **같은 Google Cloud 프로젝트**에 클라이언트 두 종류가 모두 필요합니다. 6장의 Firebase 프로젝트를 그대로 써도 됩니다.

| 종류 | 역할 | 등록할 값 |
|---|---|---|
| Web application | ID 토큰을 받을 대상. 앱과 서버에 이 클라이언트 ID를 넣음 | 이름만 입력 |
| Android | 요청한 앱이 우리 앱인지 패키지 이름과 서명으로 확인 | 패키지 이름, 서명 키의 SHA-1 |

1. Google Cloud 콘솔의 **Google Auth Platform** 에서 **GET STARTED** 를 누르고 앱 이름, 지원 이메일, **Audience**, 연락처를 입력합니다. 일반 구글 계정으로 로그인하려면 **External** 을 고릅니다.
2. **Clients > CREATE CLIENT** 에서 **Web application** 을 만듭니다. 리디렉션 URI는 입력하지 않아도 됩니다.
3. 다시 **CREATE CLIENT** 에서 **Android** 를 고르고 패키지 이름 `com.d208.codespeed`와 SHA-1을 입력합니다. 디버그 키의 SHA-1은 다음 명령으로 확인합니다. 비밀번호는 `android`입니다.

   ```bash
   keytool -list -v -alias androiddebugkey -keystore ~/.android/debug.keystore
   ```

Android 클라이언트는 서명 키마다 따로 만듭니다.

- **디버그 키**: PC마다 다르므로 개발자마다 등록합니다.
- **release 키**: [9장](#9-android-앱-설정과-release-서명)에서 만든 키스토어의 SHA-1을 등록합니다. `keytool -list -v -alias upload -keystore release.jks`로 확인합니다.
- **Play 앱 서명 키**: Play에서 받은 앱은 Google이 관리하는 키로 서명됩니다. Play Console의 앱 서명 화면에 있는 **앱 서명 키 인증서** 의 SHA-1도 등록합니다.

이름, 이메일, 프로필만 요청하므로 테스트 사용자를 등록할 필요는 없습니다.

**넣는 위치**: **웹 클라이언트 ID** 를 백엔드의 `GOOGLE_CLIENT_ID`와 앱의 `google.client.id`에 똑같이 넣습니다. Android 클라이언트 ID와 웹 클라이언트의 Client Secret은 어디에도 넣지 않습니다.

`google.client.id`가 비어 있거나 Android 클라이언트의 패키지 이름, SHA-1이 앱과 다르면 구글 로그인에 실패합니다. 버튼은 `Android/app/src/main/res/layout/fragment_login.xml`에 주석으로 남아 있습니다.

문서: [Credential Manager로 구글 로그인 구현](https://developer.android.com/identity/sign-in/credential-manager-siwg-implementation), [클라이언트 만들기 실습](https://codelabs.developers.google.com/sign-in-with-google-android), [클라이언트 관리](https://support.google.com/cloud/answer/15549257), [테스트 사용자 기준](https://support.google.com/cloud/answer/15549945), [SHA-1 확인](https://developers.google.com/android/guides/client-auth)

## 9. Android 앱 설정과 release 서명

### local.properties

`Android/local.properties.example`을 `Android/local.properties`로 복사해 채웁니다. 값에 따옴표를 붙이지 않으며, 이 파일은 커밋하지 않습니다.

```properties
# Android Studio가 자동으로 채움. ANDROID_HOME 환경변수로 대체 가능
sdk.dir=

kakao.native.key=<네이티브 앱 키>
kakao.manifest.key=kakao<네이티브 앱 키>
google.client.id=

# API 서버 주소. 비우면 운영 서버. 환경변수 API_BASE_URL로 대체 가능
api.base.url=

# release 서명을 할 때만 필요
release.store.file=
release.store.password=
release.key.alias=
release.key.password=
```

앱은 기본으로 운영 서버에 접속합니다. 직접 띄운 서버를 쓰려면 `api.base.url`에 `http://` 또는 `https://`로 시작하고 `/`로 끝나는 주소를 넣고 다시 빌드합니다. PC에서 띄운 서버는 debug 빌드에서만 쓸 수 있습니다.

```bash
adb reverse tcp:8081 tcp:8081
# local.properties: api.base.url=http://localhost:8081/api/v1/
```

### release 키스토어 만들기

debug 빌드만 한다면 필요 없습니다. `keytool`은 JDK에 들어 있습니다.

1. 키스토어를 만듭니다. 명령을 실행하면 비밀번호와 인증서 정보를 묻습니다.

   ```bash
   cd Android/app
   keytool -genkeypair -v -keystore release.jks -alias upload \
     -keyalg RSA -keysize 2048 -validity 10000
   ```

   Android Studio의 **Build > Generate Signed Bundle/APK > Create new** 로도 만들 수 있습니다. 유효 기간은 25년 이상을 권장하며, 위의 10000일은 약 27년입니다.

2. `local.properties`에 네 값을 넣습니다. CI에서는 환경변수를 쓸 수 있습니다.

   | local.properties | 환경변수 | 값 |
   |---|---|---|
   | `release.store.file` | `RELEASE_STORE_FILE` | 키스토어 경로. `Android/app` 기준이므로 위 예시는 `release.jks` |
   | `release.store.password` | `RELEASE_STORE_PASSWORD` | 키스토어 비밀번호 |
   | `release.key.alias` | `RELEASE_KEY_ALIAS` | 키 별칭. 위 예시는 `upload` |
   | `release.key.password` | `RELEASE_KEY_PASSWORD` | 키 비밀번호. 키스토어 비밀번호와 같게 설정 |

   네 값이 모두 있을 때만 release 빌드에 서명합니다.

3. 카카오에 등록할 release 키 해시를 구합니다.

   ```bash
   keytool -exportcert -alias upload -keystore release.jks | openssl sha1 -binary | openssl base64
   ```

- 키스토어와 비밀번호는 저장소 밖의 안전한 곳에 백업하고 커밋하지 마세요.
- 이미 출시한 앱을 업데이트하려면 새 키가 아니라 **기존 업로드 키**가 필요합니다.
- Play 앱 서명을 쓰면 사용자에게 배포되는 앱은 Google이 관리하는 앱 서명 키로 서명됩니다. Play Console의 앱 서명 화면에 있는 **앱 서명 키 인증서** 의 SHA-1을 Base64로 바꾼 키 해시도 카카오에 등록해야 합니다.

문서: [앱 서명](https://developer.android.com/studio/publish/app-signing)

## 10. 유출된 키 폐기와 재발급

커밋된 키는 파일에서 지워도 Git 기록에 남습니다. 기록을 정리하기 전에 **키를 먼저 폐기하세요**. 악용이 의심되면 바로 폐기하고, 그렇지 않으면 새 키로 바꾼 뒤 옛 키를 폐기합니다.

| 대상 | 방법 |
|---|---|
| OpenAI | 프로젝트의 **API Keys** 에서 새 키를 만들고 옛 키를 폐기합니다. 적용까지 시간이 걸릴 수 있으므로 사용량도 확인합니다. |
| AWS | **IAM > Users > 사용자 > Security credentials** 에서 새 키를 만들어 교체합니다. 옛 키는 **Actions > Deactivate** 로 끄고, 문제가 없으면 **Delete** 합니다. 키는 사용자당 2개까지입니다. |
| CLOVA Voice | Application의 **[인증 정보]** 에서 **[재발급]** 을 눌러 Client Secret을 바꿉니다. 옛 값이 바로 무효가 되는지는 **[미확인]** 입니다. 확실히 끊으려면 새 Application을 만들고 옛것을 삭제합니다. |
| Firebase 서비스 계정 | Google Cloud 콘솔의 **Service accounts > 계정 > Keys** 에서 새 키를 만들고 옛 키를 **Delete** 합니다. 삭제한 키는 복구할 수 없습니다. |
| 카카오 | **앱 > 플랫폼 키** 의 **키 관리** 에서 **복제 키 생성** 으로 새 키를 만들고, 앱을 교체한 뒤 옛 키를 직접 삭제합니다. 대표 키나 네이티브 앱 스킴에 지정된 키는 바로 삭제할 수 없습니다. |
| 구글 OAuth | 클라이언트 ID는 비밀 값이 아닙니다. 바꾸려면 새 클라이언트를 만들고 앱과 서버를 함께 교체한 뒤 옛것을 삭제합니다. |
| `JWT_KEY` | 새 값을 넣고 `docker compose up -d`를 실행합니다. 모든 사용자가 다시 로그인해야 합니다. |
| `REDIS_PASSWORD` | 새 값을 넣고 `docker compose up -d`를 실행합니다. |
| `DB_PASSWORD`, `DB_ROOT_PASSWORD` | 아래 순서로 바꿉니다. `.env`만 고치면 서버가 DB에 접속하지 못합니다. |
| release 업로드 키 | Play 앱 서명을 쓰면 Play Console에서 업로드 키 재설정을 요청합니다. |

DB 비밀번호는 DB 안에서 먼저 바꿉니다. `Backend`에서 실행하고, 물어보면 현재 root 비밀번호를 입력합니다.

```bash
docker compose exec coredb mariadb -u root -p
```

```sql
ALTER USER '<DB_USERNAME>'@'%' IDENTIFIED BY '<새 비밀번호>';
```

root 비밀번호도 바꾸려면 `SELECT user, host FROM mysql.user WHERE user = 'root';`로 나온 host마다 `ALTER USER`를 실행합니다. 그다음 `.env`를 고치고 `docker compose up -d`를 실행합니다.
