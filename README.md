# 다이브 아틀라스 (DiveAtlas)

전 세계 스쿠버 다이빙 스팟 36곳을 탐색하는 Android 앱입니다. 스팟을 누르면
경험할 수 있는 것, 해양생물, 성수기/비수기 시즌 캘린더, 수온·시야·난이도 같은
다이빙 정보를 제공합니다.

## 개발 환경 (기존 환경 재사용)

- JDK 17 / Android SDK 35: `D:\AndroidDev\jdk`, `D:\AndroidDev\sdk`
- Gradle 8.7 (wrapper), Android Gradle Plugin 8.6.1, Kotlin 1.9.24
- Compose BOM 2024.09.03, Compose Compiler 1.5.14 (기존 HoldemGTO 프로젝트와 동일 버전)
- Gradle 캐시: `GRADLE_USER_HOME=D:\AndroidDev\gradle-home` (기존 캐시 재사용)

## 빌드

```bat
gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

산출물: `app\build\outputs\apk\debug\app-debug.apk`

## UI 디자인 방향

국산 플랫폼 앱(지도·여행 앱)의 화면 흐름을 참고했습니다.

- 상단 검색 + 지역 칩 필터 (지도 앱 방식)
- 월드 맵 핀 + 아래 스팟 카드 목록 (지도-리스트 연계 방식)
- 하단 네비게이션 바: 홈 / 즐겨찾기
- 상세 화면: 소개 → 경험 → 해양생물 → 시즌 캘린더 → 다이빙 정보 → 팁 순의 카드형 섹션 (여행 앱 상세 방식)
- 아기자기한 아쿠아 팔레트: 틸 그린 그라데이션 헤더, 모래색 칩, 코랄 포인트, 이모지 아이콘

## 데이터

`app/src/main/java/com/diveatlas/app/data/DiveData.kt`의 `DiveData.spots` 36곳이 원본입니다.
수온·시야·시즌은 일반적인 계절 가이드이며, 실제 컨디션은 현지 샵 브리핑으로 확인합니다.
