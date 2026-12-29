# 안드로이드 자동 릴리스

`main`의 안드로이드 코드가 바뀔 때마다 GitHub Actions가 서명된 APK를 빌드해 [GitHub Release](../../../releases)에 올린다.
설정 파일은 `.github/workflows/android-release.yml`이다.

## 언제 실행되나

| 상황 | 동작 |
|---|---|
| `main`에 푸시 또는 병합 (`Android/`나 워크플로 파일이 바뀐 경우) | 테스트 → 서명된 APK 빌드 → 릴리스 |
| Pull Request | Secrets 없이 테스트와 디버그 빌드만 하고 릴리스하지 않음 |
| Actions 탭의 **Android Release → Run workflow** (`main` 선택) | 변경이 없어도 릴리스 |

- 테스트, 빌드, 서명 확인 중 하나라도 실패하면 릴리스를 만들지 않는다.
- 앞선 릴리스가 진행 중일 때 여러 번 푸시하면 중간 실행은 건너뛰고 마지막 것만 릴리스한다. 건너뛴 커밋도 다음 릴리스의 변경 내역에 포함된다.

## 올라가는 파일

태그는 `aos-v<versionName>-<실행번호>` 형식이다. 예: `aos-v1.5-12`

- `codespeed-<versionName>-<실행번호>.apk`
- `codespeed-<versionName>-<실행번호>-SHA256SUMS.txt` : 체크섬

난독화 해제용 `mapping.txt`는 공개하지 않고, 실행 화면의 Artifacts에 `android-mapping`으로 90일간 보관한다.
빌드할 때 Firebase Crashlytics에도 올라가므로 콘솔에서 오류 위치를 볼 수 있다.

## 필요한 Secrets

저장소 **Settings → Secrets and variables → Actions → New repository secret**에서 등록한다.
**하나라도 없으면 빠진 이름을 알려주고 실패한다.** 키 발급 방법은 `docs/KEYS.md`에 있다.

| 이름 | 값 |
|---|---|
| `GOOGLE_SERVICES_JSON_BASE64` | Firebase에서 받은 `google-services.json`을 base64로 바꾼 값 |
| `RELEASE_KEYSTORE_BASE64` | 릴리스 키스토어 파일을 base64로 바꾼 값 |
| `RELEASE_STORE_PASSWORD` | 키스토어 비밀번호 |
| `RELEASE_KEY_ALIAS` | 키 별칭 |
| `RELEASE_KEY_PASSWORD` | 키 비밀번호 |
| `KAKAO_NATIVE_KEY` | 카카오 네이티브 앱 키. 앞에 `kakao`를 붙이지 않는다. |
| `GOOGLE_CLIENT_ID` | 구글 **웹** 클라이언트 ID. 백엔드와 같은 값 |

base64로 바꾸는 방법:

```bash
# macOS: 결과가 클립보드에 복사된다.
base64 -i google-services.json | tr -d '\n' | pbcopy
base64 -i release.keystore | tr -d '\n' | pbcopy

# Linux
base64 -w 0 google-services.json
base64 -w 0 release.keystore
```

GitHub CLI를 쓰면 화면에 값을 띄우지 않고 등록할 수 있다.

```bash
base64 -i release.keystore | tr -d '\n' | gh secret set RELEASE_KEYSTORE_BASE64
gh secret set RELEASE_STORE_PASSWORD   # 입력창에 값을 붙여넣는다.
```

현재 공개 운영 중인 서버가 없으므로, 릴리스 APK를 쓰려면 같은 화면의 **Variables** 탭에 직접 운영하는 서버의 주소를 `API_BASE_URL`로 추가한다. `https://`로 시작하고 `/`로 끝나야 한다. 없으면 코드에 적힌 기존 주소로 빌드되어 서버에 연결할 수 없다.

## 서명 키 주의 사항

- **키스토어를 잃어버리거나 바꾸면 이미 설치한 앱 위에 업데이트할 수 없다.** 안전한 곳에 따로 백업한다.
- 릴리스 본문에 서명 인증서의 SHA-256이 표시된다. 이전 릴리스와 같은지 확인한다.
- Play 앱 서명을 쓰면 Play에서 받은 앱과 여기서 받은 APK의 서명이 다를 수 있다. 이 경우 서로 덮어 설치할 수 없으므로 앱을 지우고 설치해야 한다.
- 서명 키의 해시를 카카오와 구글 콘솔에 등록해야 로그인이 동작한다.

## 버전 올리기

- **versionName**: `Android/app/build.gradle`에서 직접 올린다.
- **versionCode**: 파일에 적힌 값에 실행번호를 더해 자동으로 높인다. 예: `14 + 12 = 26`. 로컬 빌드는 파일의 값을 그대로 쓴다.
  - 파일의 값을 낮추지 않는다. 워크플로 파일의 이름을 바꾸면 실행번호가 1부터 다시 시작하므로, 그때는 파일의 값을 마지막 릴리스의 versionCode 이상으로 올린다.
  - Play Console에 로컬 빌드를 직접 올릴 때는 이미 올린 값보다 크게 `VERSION_CODE_OFFSET` 환경변수를 지정한다.
- **빌드용 JDK**: `Android/.java-version`(현재 17). Android Gradle Plugin을 올려 필요한 JDK가 바뀌면 함께 바꾼다.
- **Android SDK**: 필요한 SDK 플랫폼(`platforms;android-37.2`)과 Build Tools(`36.0.0`)가 없으면 빌드 중에 Android Gradle Plugin이 자동으로 받는다. `compileSdk`를 올려도 워크플로는 고치지 않아도 된다.

## 실패했을 때

| 증상 | 확인할 것 |
|---|---|
| `GitHub Secrets가 없습니다` | 표시된 이름을 등록한 뒤 **Re-run failed jobs** 실행 |
| `이 앱의 google-services.json이 아닙니다` | Firebase에 등록한 패키지 이름이 `com.d208.codespeed`인지, base64 값이 잘리지 않았는지 확인 |
| `Keystore was tampered with, or password was incorrect` | `RELEASE_STORE_PASSWORD`와 `RELEASE_KEYSTORE_BASE64` |
| `No key with alias` | `RELEASE_KEY_ALIAS`. `keytool -list -keystore 파일`로 확인한다. |
| `uploadCrashlyticsMappingFileRelease` 실패 | `google-services.json`이 실제 Firebase 프로젝트의 것인지 확인 |
| 릴리스 등록에서 403 | 저장소 **Settings → Actions → General**에서 Actions 사용이 허용됐는지, 조직 정책이 쓰기 권한을 막는지 확인 |
