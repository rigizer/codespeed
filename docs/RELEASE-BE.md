# 백엔드 자동 릴리스

`main`의 백엔드 코드가 바뀔 때마다 GitHub Actions가 실행 가능한 jar를 빌드해 [GitHub Release](../../../releases)에 올린다.
설정 파일은 `.github/workflows/backend-release.yml`이다.

## 언제 실행되나

| 상황 | 동작 |
|---|---|
| `main`에 푸시 또는 병합 (`Backend/`나 워크플로 파일이 바뀐 경우) | 테스트 → 빌드 → 릴리스 |
| Pull Request | 테스트와 빌드만 하고 릴리스하지 않음 |
| Actions 탭의 **Backend Release → Run workflow** (`main` 선택) | 변경이 없어도 릴리스 |

- 테스트나 빌드가 실패하면 릴리스를 만들지 않는다.
- 외부 API를 호출하는 테스트는 제외된다.
- 앞선 릴리스가 진행 중일 때 여러 번 푸시하면 중간 실행은 건너뛰고 마지막 것만 릴리스한다. 건너뛴 커밋도 다음 릴리스의 변경 내역에 포함된다.

## 올라가는 파일

태그는 `be-v<버전>-<실행번호>` 형식이다. 예: `be-v1.0-12`

- `cs-app-api-<버전>-<실행번호>.jar` : API 서버
- `cs-app-batch-<버전>-<실행번호>.jar` : 푸시 알림 배치 서버
- `backend-<버전>-<실행번호>-SHA256SUMS.txt` : 체크섬. 받은 폴더에서 `sha256sum -c 파일명`으로 확인한다.

GitHub의 "Latest" 표시는 안드로이드 릴리스에만 붙는다.

## 필요한 Secrets

없다. jar에는 비밀 값이 들어가지 않으며, 설정 파일에 값이 직접 적혀 있으면 빌드가 실패한다.
값은 서버에서 실행할 때 환경변수로 넣는다. 전체 목록은 `Backend/.env.example`, 발급 방법은 `docs/KEYS.md`에 있다.

```bash
# DB_HOST, DB_USERNAME, DB_PASSWORD, REDIS_HOST, REDIS_PASSWORD, JWT_KEY, KAKAO_APP_ID 등을 먼저 설정한다.
# Java 25 이상이 필요하다. JWT_KEY가 32바이트보다 짧으면 서버가 뜨지 않고, KAKAO_APP_ID가 없으면 카카오 로그인이 거부된다.
java -Duser.timezone=Asia/Seoul -jar cs-app-api-1.0-12.jar
```

서버에 자동으로 배포하지는 않는다. 기존 DB에 처음 적용할 때는 `Backend/db/unique-constraints.sql`의 안내에 따라 단계별로 먼저 실행한다. 중복된 행이 없어도 `member.fcm_token`을 바꾸는 2단계는 필요하다.

## 버전 올리기

- 제품 버전: `Backend/build.gradle`의 `version`. 릴리스 이름에서는 `-SNAPSHOT`이 빠진다.
- 실행번호: 자동으로 올라간다.
- 빌드용 JDK: `Backend/.java-version`. `Backend/build.gradle`과 `Backend/Dockerfile`의 Java 버전을 바꿀 때 함께 바꾼다.

## 실패했을 때

| 증상 | 확인할 것 |
|---|---|
| 테스트 실패 | 같은 코드에서 `cd Backend && TZ=Asia/Seoul sh ./gradlew test` 실행 |
| `비밀 값으로 의심되는 파일` | 표시된 파일의 값을 `${환경변수}`로 바꾼다. 기본값에도 비밀 값을 적지 않는다. 실제 키였다면 폐기하고 재발급한다. |
| `실행 jar가 1개가 아닙니다` | `Backend/build.gradle`의 모듈별 `bootJar`, `jar` 설정 |
| 릴리스 등록에서 403 | 저장소 **Settings → Actions → General**에서 Actions 사용이 허용됐는지, 조직 정책이 쓰기 권한을 막는지 확인 |
| 일시적인 오류 | 실행 화면의 **Re-run failed jobs**. 같은 태그의 릴리스에 파일을 다시 올린다. |
