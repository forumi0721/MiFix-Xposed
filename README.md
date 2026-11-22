# MiFix

MIUI 카메라와 갤러리의 불편한 동작을 보정하는 libxposed 모듈입니다.

## 대상 및 동작

- `com.android.camera`: Google Photos를 카메라 앱의 갤러리 대상으로 인식하도록 확인 결과를 조정합니다.
- `com.miui.gallery`: 선택된 동기화 상태에서 갤러리 동기화 안내 뷰를 숨깁니다.

대상 패키지는 libxposed 정적 scope 지원을 위해 `app/src/main/resources/META-INF/xposed/scope.list`에도 선언되어 있습니다.

## 요구 사항 및 적용

- Gradle 실행 JDK 27

- Android 13 (API 33) 이상, LSPosed 및 호환되는 libxposed 환경
- APK를 설치하고 LSPosed에서 MiFix 모듈을 활성화합니다.
- `com.android.camera`와 `com.miui.gallery`를 scope에 선택한 뒤 두 앱을 다시 실행합니다.

## 빌드

이 모듈은 별도 화면 없이 Xposed hook만 제공하므로 Compose UI 의존성은 포함하지 않습니다.


로컬 디버그 APK는 `./build.sh debug`로, 서명된 릴리스 APK는 `./build.sh release`로 빌드합니다. lint는 `./gradlew :app:lintDebug`로 실행합니다. `vMAJOR.MINOR.PATCH` 태그를 push하면 GitHub Actions가 서명된 릴리스를 빌드하고 APK를 게시합니다.

## 참고

앱 또는 Android ROM 업데이트로 내부 클래스·메서드가 바뀌면 모듈 동작이 달라질 수 있습니다. 이 모듈은 개인 연구 및 호환성 조정 목적으로 제공됩니다.

## 라이선스

Apache License 2.0을 적용합니다. 자세한 내용은 [LICENSE](LICENSE)를 참고하세요.
