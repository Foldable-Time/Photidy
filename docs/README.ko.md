<p align="center">
  <img src="assets/logo.svg" width="104" alt="Photidy 로고">
</p>

<h1 align="center">Photidy</h1>

<p align="center"><b>Powerful underneath. Effortless on the surface.</b><br>
조용하고 개인 정보 보호를 우선하는 Android용 사진 정리 앱.</p>

<p align="center">
  <a href="../README.md">English</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.zh-TW.md">繁體中文</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ja.md">日本語</a> ·
  <b>한국어</b> ·
  <a href="README.es.md">Español</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.it.md">Italiano</a>
</p>

<p align="center">
  <a href="https://github.com/Foldable-Time/Photidy/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/Foldable-Time/Photidy?label=release&color=6b8f7a"></a>
  <a href="https://github.com/Foldable-Time/Photidy/stargazers"><img alt="Stars" src="https://img.shields.io/github/stars/Foldable-Time/Photidy?color=6b8f7a"></a>
  <a href="../LICENSE"><img alt="License: MIT + NO CLAUDE (MITNC-1.0)" src="https://img.shields.io/badge/license-MIT%20%2B%20NO%20CLAUDE%20(MITNC--1.0)-6b8f7a"></a>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-6b8f7a">
  <img alt="Kotlin + Compose" src="https://img.shields.io/badge/Kotlin-Compose-6b8f7a">
  <img alt="On-device" src="https://img.shields.io/badge/privacy-on--device-6b8f7a">
  <img alt="Languages" src="https://img.shields.io/badge/languages-9-6b8f7a">
</p>

<p align="center">
  <a href="#-다운로드">📥 다운로드</a> ·
  <a href="#-주요-기능">✨ 기능</a> ·
  <a href="#-개인-정보-보호-및-권한">🔒 개인 정보</a> ·
  <a href="#-자주-묻는-질문">❓ FAQ</a> ·
  <a href="#-개발자용">🧑‍💻 개발자</a>
</p>

---

Photidy는 사진을 비우라고 재촉하지 않습니다 ☕️ “남길까, 놓아줄까?”를 편안한 스와이프로 바꾸고, 중복·스크린샷·연사 같은 번거로운 판단은 뒤로 숨기며, 삭제와 앨범 이동은 Android 시스템 확인 창에 맡깁니다. 계정 없음, 광고 없음, 구독 없음. 사진은 기기 안에 그대로 남습니다.

<p align="center">
  <img src="assets/screenshots/organizer.png" width="190" alt="스마트폰: 스와이프로 정리">
  <img src="assets/screenshots/foldable-home.png" width="320" alt="폴더블: 홈">
  <img src="assets/screenshots/tablet-timeline.png" width="390" alt="태블릿: 타임라인">
</p>

<p align="center"><sub>📱 스마트폰 · 📖 폴더블 · 💻 태블릿 — 하나의 차분한 레이아웃이 모든 화면에 맞춰집니다</sub></p>

<p align="center">
  <img src="assets/screenshots/timeline.png" width="180" alt="타임라인">
  <img src="assets/screenshots/review.png" width="180" alt="삭제 목록">
  <img src="assets/screenshots/insights.png" width="180" alt="돌아보기">
  <img src="assets/screenshots/settings.png" width="180" alt="설정과 7가지 스타일">
</p>

<p align="center"><sub>🗓️ 타임라인 · 🗑️ 삭제 목록 · 📊 돌아보기 · 🎨 7가지 비주얼 스타일</sub></p>

<p align="center">
  ⭐ <b>Photidy가 마음에 드시나요?</b> 프로젝트에 별을 눌러 주세요. 더 많은 사람이 조용한 사진 정리 도구를 발견하는 데 도움이 되며, <a href="#-기여하기">새로운 기여자도 언제나 환영</a>합니다.
</p>

## 📥 다운로드

**[Releases](https://github.com/Foldable-Time/Photidy/releases/latest)** 에서 최신 `Photidy-x.y.z.apk`를 내려받으세요.

| 항목 | 내용 |
| --- | --- |
| 📱 Android | Android 10(API 29) 이상 |
| 📦 패키지 | arm64-v8a / armeabi-v7a / x86 / x86_64를 지원하는 단일 범용 APK |
| 🚀 첫 실행 | 사진 접근 권한을 허용하고 내 사진을 정리하세요 |
| 💚 가격 | 영원히 무료. 계정, 광고, 인앱 구매 없음 |

설치 방법:

1. 휴대폰에서 APK를 다운로드합니다.
2. Android가 요청하면 브라우저나 파일 관리자에 알 수 없는 앱 설치를 허용합니다.
3. Photidy를 실행하고 사진 권한 안내가 나타나면 허용합니다. 사진은 모두 기기 안에만 남습니다.

> 공식 빌드는 프로젝트 키로 서명됩니다. 서명 시크릿이 설정되지 않은 빌드는 파일 이름이 `-debug-signed`로 끝나며 테스트용입니다.

## ✨ 주요 기능

### 👆 정리

- ⬅️ **네 방향 스와이프**: 왼쪽은 삭제 목록, 오른쪽은 유지, 위는 즐겨찾기, 아래는 앨범 선택. 동작과 임계값은 설정에서 바꿀 수 있습니다.
- 🍃 **기본적으로 정리하지 않은 사진만**: 같은 앨범을 다시 열어도 처음부터 시작하지 않습니다. 필터에서 모든 사진으로 되돌릴 수 있습니다.
- 🗂️ **일괄 선택**: 스와이프 없이 그리드에서 여러 사진을 한 번에 유지하거나 표시할 수 있습니다.
- 🕘 **최근 필터**: 최근 세 번의 시작 조건을 기억해 한 번에 다시 쓸 수 있습니다.
- 🧭 **언제든 다시 선택**: 정리 화면에서 필터로 돌아가 앨범이나 정렬(무작위 포함)을 바꿀 수 있습니다.
- ↩️ **실행 취소**: 스와이프를 즉시 되돌릴 수 있고, 삭제 목록의 사진은 삭제 전에 복원할 수 있습니다.

### 🖼️ 둘러보기와 검색

- 🗓️ **타임라인**: 월별/일별 그룹화를 전환하고, 오른쪽 스크러버를 끌어 원하는 달이나 날짜로 바로 이동합니다(끌어서 탐색, 놓으면 그 자리에 머무름). 날짜가 없는 사진은 따로 모입니다.
- 🔍 **검색**: 파일 이름, 앨범 이름, 날짜(`2026-11` 등), 사진 내용으로 검색합니다. 선택적 로컬 AI를 켜면 “고양이”, “바다”, “자동차” 같은 단어로 사진을 찾을 수 있고 9개 언어 동의어를 지원합니다.
- ❤️ **즐겨찾기**: 좋아하는 사진을 모아 보거나 즐겨찾기만 정리할 수 있습니다.
- 🔎 **사진 상세**: 전체 화면으로 열어 핀치 확대, 두 번 탭 확대, 드래그 이동을 할 수 있습니다.
- 🔁 **앨범 선택**: 설정에서 정리할 기기 앨범을 고를 수 있으며, 선택은 재시작 후에도 유지됩니다.
- 💫 **스와이프 손맛**: 네 방향 모두 사진 위에 선명한 색상 테두리와 해당 아이콘(삭제·유지·즐겨찾기·앨범)을 보여주고, 손을 떼면 카드가 깔끔하게 밀려 나갑니다. 스와이프당 짧은 진동은 한 번뿐이며 설정에서 끌 수 있습니다.

### 🧠 스마트 정리

- 🏷️ **메타데이터 필터**: 스크린샷, 연사, 긴 동영상, 큰 파일, 중복 가능성. 파일 이름·크기·해상도·촬영 시간만 읽고 네트워크를 쓰지 않습니다(근사 중복만 아주 작은 로컬 썸네일을 디코딩해 해시를 계산).
- 👯 **중복 사진 비교**: 크기와 해상도로 완전히 같은 사본을 묶고, 기기에서 64비트 지각 해시를 계산해 크기 변경·재압축된 유사 사진도 찾습니다. 즐겨찾기를 우선으로, 그다음 최신 사진을 남기며 나머지는 한 번에 삭제 목록에 넣고 그 자리에서 되돌릴 수 있습니다.
- 🤖 **선택적 온디바이스 AI**: 3단계 모델(약 4 / 6 / 8 MB, 기본은 균형)이 사진을 36개 친화적인 카테고리로 분류합니다. 처음에는 백그라운드에서 전체 라이브러리를 스캔하고, 이후에는 새 사진만 처리합니다. 단계를 바꾸면 새 모델로 다시 분류합니다. 추론은 기기 안에서만 이루어지며 모델은 언제든 삭제할 수 있습니다.
- 📊 **돌아보기**: 사진 구성 링, 월별 분포, 저장 공간 사용량, 용량이 큰 앨범, 삭제 목록과 중복에서 회수 가능한 공간.

### 🎨 외관과 언어

- 🌗 **일곱 가지 시각 스타일**: Swiss Minimal, Liquid Glass(은은한 하이라이트의 부드러운 반투명 소재), Fluid Cloud, Editorial, Neo-Brutalist, 도라에몽, 명탐정 코난. 모든 스타일이 고유한 팔레트를 사용하며, 장식적 움직임 없이 즉시 전환됩니다.
- 🌙 **다크 모드**: 시스템 설정 따르기, 밝게, 어둡게의 3가지.
- 🫧 **기본은 차분하게**: 버튼·탭·장식 애니메이션이 없고, 짧은 막대·카드 전환만 시스템 “애니메이션 줄이기”를 따릅니다.
- 🌍 **9개 언어**: 중국어 간체, 중국어 번체, 영어, 독일어, 일본어, 한국어, 스페인어, 프랑스어, 이탈리아어. 앱 언어는 시스템 언어와 별도로 설정할 수 있습니다.

## 🔒 개인 정보 보호 및 권한

> **가입 없음, 업로드 없음, 광고 없음, 분석·충돌 보고 SDK 없음.** 네트워크를 쓰는 유일한 경우는 선택적 로컬 AI 모델을 내려받을 때뿐입니다.

| 권한 | 용도 |
| --- | --- |
| `READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` | Android 13+에서 사진과 동영상 읽기 |
| `READ_MEDIA_VISUAL_USER_SELECTED` | Android 14+의 “선택한 사진만” 지원 |
| `READ_EXTERNAL_STORAGE` | Android 10–12에서 사진 읽기 |
| `INTERNET` | 선택적 AI 모델 다운로드 전용 |
| `VIBRATE` | 선택적 스와이프 햅틱 전용, 설정에서 끌 수 있음 |

권한이 거부되거나 일부 사진만 공유된 경우, 앱은 빈 라이브러리나 잘못된 개수를 보여 주지 않고 상태를 분명히 설명합니다.

Photidy는 파일을 직접 수정하지 않습니다. 삭제와 앨범 이동은 UI에서 대기열에 넣은 뒤 Android 시스템 대화상자로 하나씩 확인합니다. 시스템이 성공을 알려 준 뒤에만 상태를 갱신하고 다시 스캔합니다. 시스템 휴지통의 사진은 Android가 허용하는 기간 동안 복원할 수 있고, 삭제 목록 화면에 복원 가능한 개수와 남은 날짜가 표시됩니다.

스마트 필터는 메타데이터만 사용합니다. 근사 중복 감지는 지각 해시를 계산하려고 아주 작은(9×8) 로컬 썸네일을 디코딩하며 결과는 기기를 떠나지 않습니다. 로컬 AI 추론은 전부 기기에서 실행되고 모델은 앱의 비공개 저장소에 있습니다. 앱을 삭제하면 모델도 사라집니다.

## ❓ 자주 묻는 질문

**사진이 어디로 업로드되나요?** 🌐
아니요. 업로드 코드 경로가 없습니다. 유일한 네트워크 요청은 선택적 AI 모델 파일을 가져오는 것입니다.

**삭제된 사진을 복원할 수 있나요?** 🗑️
삭제는 Android 시스템 휴지통을 거칩니다. 복원 가능 여부는 OS 버전과 남은 시간에 달려 있습니다. Photidy는 삭제 목록에 남은 날짜를 보여 주며, 시스템 갤러리의 휴지통에서도 복원할 수 있습니다.

**왜 사진 권한이 필요한가요?** 🔐
라이브러리를 읽으려면 필요합니다. 일부 사진만 허용해도 되며, 앱은 보이는 범위에서 동작하고 상태를 설명합니다.

**Android 10에서도 되나요?** 📱
네. 정리, 둘러보기, 검색, 즐겨찾기, 돌아보기가 모두 작동합니다. 시스템 확인 삭제와 앨범 이동은 Android 11 이상이 필요하며, 그보다 오래된 버전에서는 파일을 건드리지 않고 계획만 기록합니다.

**AI 기능을 건너뛰어도 되나요?** 🤖
네, 기본적으로 꺼져 있습니다. 켜기 전까지는 아무것도 내려받지 않고, 다른 스마트 필터는 메타데이터만 사용합니다.

**설치할 때 “알 수 없는 출처”가 뜨는 이유는?** ⚠️
APK가 앱 스토어가 아니라 GitHub Releases에서 직접 오기 때문에 Android가 한 번 확인을 요청합니다.

## ⚠️ 알려진 제한 사항

- Android 14 이상에서 '사진 일부만 허용'을 선택하면 Photidy는 공유한 사진만 보고 정리하며, 나머지는 모든 화면에서 숨겨집니다.
- 삭제는 Android 시스템 휴지통을 거칩니다. 시스템 보관 기간 내 복구 가능 여부는 Android 버전과 시스템 설정에 따라 다릅니다.
- 라이브러리 스캔은 최대 20,000장의 사진과 200개의 앨범까지 지원하며, 그 이상은 불러오지 않습니다.
- 앨범으로 이동하려면 Android 11 이상과 쓰기 가능한 시스템 앨범이 필요합니다. Android 10에서는 정리 계획만 기록됩니다.

## 🧑‍💻 개발자용

빌드 방법, 모듈 경계, 디자인 토큰, 릴리스 파이프라인은 **[DEVELOPMENT.md](DEVELOPMENT.md)**(중국어)에 정리되어 있습니다:

- 🛠️ 요구 사항, 빌드 및 테스트 명령
- 🧱 모듈 구조와 의존 방향
- 🎨 디자인 시스템과 모션 규칙
- 🔐 서명, `dev → main` 릴리스 흐름, GitHub Actions

## 🤝 기여하기

**새로운 기여자를 환영합니다!** 코드, 새로운 언어, 비주얼 스타일, 문서, 또는 신중한 버그 제보 등 어떤 도움이라도 Photidy를 더 좋게 만듭니다 🎉

Photidy가 유용하다면 GitHub에서 [⭐ 스타](https://github.com/Foldable-Time/Photidy/stargazers)를 눌러 주세요. 스타는 더 많은 사람이 프로젝트를 발견하도록 돕고 계속 발전시키는 힘이 됩니다.

먼저 [DEVELOPMENT.md](DEVELOPMENT.md)와 [../.trae/rules/project_rules.md](../.trae/rules/project_rules.md)를 읽어 주세요. 모듈 경계, 개인 정보 보호 규칙, 테스트는 필수입니다.

- 🌿 기능과 수정은 `dev`에 올리고 `main`에 직접 푸시하지 않습니다
- 🧪 세션 엔진, 필터, 통계, 중복, 타임라인 변경에는 단위 테스트가 필요합니다
- 🚫 분석 SDK, 사진 업로드, 불필요한 권한 없음

## 📄 라이선스 및 조직

Photidy는 **[MIT + NO CLAUDE License (MITNC-1.0)](../LICENSE)** © 2026 Foldable Time으로 배포됩니다.

**Anthropic, PBC**와 그 계열사(Claude, Claude Code 및 관련 크롤러·학습·평가 파이프라인 포함)를 제외한 모든 사람에게 MIT 수준의 권한을 부여합니다. 전체 내용은 [LICENSE](../LICENSE)를 참고하세요.

Photidy는 [Foldable Time](https://github.com/Foldable-Time)이 유지하는 오픈 소스 조직입니다. 좋은 도구는 조용하고 무료이며 개인 정보를 존중해야 한다고 믿습니다. 추적 없음, 구독 없음, 사진이 기기를 떠나지 않습니다. 조직 페이지에서 다른 프로젝트를 둘러보거나 Issue와 Pull Request로 Photidy를 개선해 주세요.
