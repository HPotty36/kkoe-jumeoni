<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/banner-ko-dark.png">
  <img alt="꾀주머니: 힘든 날에 하나씩 푸는 주머니" src=".github/assets/banner-ko-light.png" width="100%">
</picture>

<br>

**제갈량이 조운에게 준 비단 주머니처럼, 힘든 날에 하나씩 풀어 보는 안드로이드 앱**<br>
미리 싸 둔 주머니 15개가 들어 있고, 멀쩡한 날 내가 직접 싸 둘 수도 있습니다.

[![릴리스](https://img.shields.io/github/v/release/HPotty36/kkoe-jumeoni?style=flat-square&color=B83A28&label=release)](https://github.com/HPotty36/kkoe-jumeoni/releases/latest)
[![Android](https://img.shields.io/badge/Android-8.0%2B-1F3A73?style=flat-square&logo=android&logoColor=white)](#설치)
[![주머니](https://img.shields.io/badge/%EC%A3%BC%EB%A8%B8%EB%8B%88-15%EA%B0%9C-D9A63A?style=flat-square)](#미리-싸-둔-주머니)
[![저장](https://img.shields.io/badge/%EC%A0%80%EC%9E%A5-%EA%B8%B0%EA%B8%B0%EC%97%90%EB%A7%8C-2F6650?style=flat-square)](#저장과-인터넷)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-5B2140?style=flat-square&logo=kotlin&logoColor=white)](#직접-빌드하기)

[**APK 받기**](https://github.com/HPotty36/kkoe-jumeoni/releases/latest) · [설치](#설치) · [기능](#기능) · [디자인](DESIGN.md) · [직접 빌드하기](#직접-빌드하기) · [English](README.en.md)

</div>

<br>

![조각보 · 끈 풀기 · 쪽지 · 기록 화면](.github/assets/gallery-ko-light.png)

![같은 화면을 어두운 모드로: 조각보 · 끈 풀기 · 쪽지 · 기록](.github/assets/gallery-ko-dark.png)

## 설치

1. [릴리스](https://github.com/HPotty36/kkoe-jumeoni/releases/latest)에서 `kkoe-jumeoni-x.y.z.apk`를 받아 엽니다.
2. 브라우저나 파일 앱에 "알 수 없는 앱 설치"를 허용하라는 안내가 나오면 허용합니다.

> [!WARNING]
> **Google Play 프로텍트가 설치나 업데이트를 막을 수 있습니다.** 2026년 12월에 0.2.1을 에뮬레이터에서 검사해 보니 "유해할 수 있는 앱"으로 차단됐습니다. 이유는 따로 나오지 않았습니다. 코드는 모두 이 레포에 있으니, 살펴보고 [직접 빌드](#직접-빌드하기)해서 쓸 수도 있습니다.

Android 8.0 이상에서 동작합니다. 다음 버전부터는 [앱 안에서 업데이트](#앱-안에서-업데이트)합니다.

## 기능

### 끈 풀기
첫 화면은 주머니마다 천 한 조각씩 이어 붙인 조각보입니다. 조각에는 **언제 여는지**만 적혀 있습니다. 하나를 고르고 끈을 아래로 당기면 매듭이 풀리고 쪽지가 올라와 펼쳐집니다. 덜 당기고 놓으면 다시 묶입니다. 당기기 어려우면 주머니를 눌러도 됩니다.

### 쪽지
- **꾀 한 줄**: 세로로 적혀 있습니다.
- **고사**: 그 꾀가 나온 삼국지 이야기입니다. 삼국지연의와 정사 삼국지 원문에서 찾아 줄여 썼고, 쪽지마다 회차나 편명을 달았습니다.
- **지금 할 일**: 오늘 바로 할 수 있는 일입니다.
- **다음에 열 나에게**: 해 보니 어땠는지 적어 두면, 다음에 같은 주머니를 열 때 날짜와 함께 나옵니다.

### 미리 싸 둔 주머니
떨어졌을 때, 지쳐서 아무것도 하기 싫을 때, 면접이나 시험 직전, 결정을 못 하겠을 때처럼 상황별로 15개가 있습니다.

<details>
<summary><b>주머니 15개에 든 꾀</b> (열 때까지 모르고 싶다면 펼치지 마세요)</summary>

<br>

| 언제 | 꾀 | 출처 |
|---|---|---|
| 떨어졌을 때 | 울기는 성에 들어가서 | 삼국지연의 50회 |
| 지쳐서 아무것도 하기 싫을 때 | 군량이 떨어지면 물러난다 | 정사 삼국지 제갈량전 |
| 뭐부터 할지 모르겠을 때 | 첫 번째 주머니만 연다 | 삼국지연의 54~55회 |
| 화가 나서 못 참겠을 때 | 화난 날에는 출병하지 않는다 | 삼국지연의 81~85회 |
| 면접이나 시험 직전 | 성문을 열고 거문고를 탄다 | 삼국지연의 95회 |
| 나만 늦은 것 같을 때 | 마흔일곱에 시작했다 | 삼국지연의 34회 |
| 크게 실수했을 때 | 벌은 세 등급까지만 | 정사 삼국지 제갈량전 |
| 할 일이 너무 많을 때 | 장부는 남에게 맡긴다 | 삼국지연의 103회 |
| 혼자인 것 같을 때 | 안 보이는 데서 편들고 있다 | 삼국지연의 41회 |
| 그만둘지 말지 모르겠을 때 | 닭갈비는 내려놓는다 | 삼국지연의 72회 |
| 결정을 못 하겠을 때 | 꾀가 많아서 졌다 | 삼국지연의 18회 |
| 밥도 잠도 엉망일 때 | 적장도 그것부터 물었다 | 삼국지연의 103회 |
| 들은 말이 자꾸 떠오를 때 | 웃으며 받고 나가지 않는다 | 삼국지연의 103회 |
| 친한 사람과 멀어졌을 때 | 북 세 번은 기다린다 | 삼국지연의 28회 |
| 부탁하기가 어려울 때 | 세 번까지는 찾아간다 | 삼국지연의 37~38회, 출사표 |

</details>

### 내가 싸는 주머니
언제 열지, 꾀 한 줄, 덧붙일 말을 적고 천을 골라 묶습니다. 묶고 나면 열기 전까지 안에 적은 글이 보이지 않습니다. 열어 본 뒤에는 고쳐 싸거나 버릴 수 있습니다.

### 기록
푼 주머니와 그때 남긴 말이 날짜순으로 모입니다.

### 꾀로 안 되는 날
첫 화면 끝과 모든 쪽지 끝에 자살예방 상담전화 **109**와 정신건강 위기상담전화 **1577-0199**가 있습니다. 두 곳 모두 24시간 받고, 누르면 전화 앱이 열립니다.

### 앱 안에서 업데이트
하루에 한 번 새 릴리스가 있는지 확인하고, 있으면 업데이트할 때까지 첫 화면에 한 줄로 알립니다. **이 앱에 대해**에서 직접 확인할 수도 있습니다. 처음 한 번은 꾀주머니에도 "알 수 없는 앱 설치"를 허용해야 합니다.

설치 전에 다음을 확인하고, 하나라도 다르면 설치하지 않습니다.

- 파일 크기와 SHA-256이 GitHub 릴리스에 적힌 값과 같은지
- 지금 설치된 앱과 같은 키로 서명됐는지
- 지금보다 새 버전인지

### 저장과 인터넷
적은 글과 기록은 기기 안의 파일 하나에만 저장됩니다. 계정도 서버도 없습니다. 인터넷은 GitHub에서 새 버전을 확인하고 받을 때만 씁니다. 기기에서 안드로이드 백업을 켜 두었다면 그 백업에는 함께 들어갑니다.

## 직접 빌드하기

Android Studio와 Android SDK 37.2가 필요합니다.

```bash
git clone https://github.com/HPotty36/kkoe-jumeoni.git
cd kkoe-jumeoni
./gradlew testDebugUnitTest assembleDebug
```

디버그 빌드는 `dev.kkoejumeoni.debug`로 따로 깔려서 쓰던 기록을 건드리지 않습니다. 업데이트 확인은 릴리스 빌드에서만 동작합니다.

<details>
<summary><b>프로젝트 구조</b></summary>

<br>

```
app/src/main/java/dev/kkoejumeoni/
  Pouches.kt          미리 싸 둔 주머니 15개의 글과 출처
  Looks.kt            천과 끈 색, 짜임
  PouchArt.kt         접힌 천으로 주머니 그리기
  HomeScreen.kt       첫 화면의 조각보
  OpenScreen.kt       끈 풀기와 쪽지
  WrapScreen.kt       주머니 싸기
  RecordScreen.kt     기록, 이 앱에 대해
  VerticalLine.kt     세로쓰기
  Store.kt            기기 안 저장
  update/             새 버전 확인, 검사, 설치
app/src/test/         저장, 줄 나누기, 조각과 색 대비, 업데이트 테스트
tools/                README 배너와 갤러리 만들기
DESIGN.md             색, 글자, 주머니 그리는 규칙
```

</details>

## 만든 배경

삼국지연의 54회에서 제갈량은 오나라로 떠나는 조운에게 비단 주머니 세 개를 주며 언제 열지도 함께 일러 둡니다. 도착하면 첫 번째, 연말이 되면 두 번째, 달아날 길이 없을 때 세 번째. 꾀만큼이나 여는 때가 중요했습니다. 그래서 이 앱의 주머니에도 열 때가 먼저 적혀 있습니다.

첫 화면의 "급하지 않으면 열지 말고, 급하면 열라"는 50회에서 조조가 조인에게 봉한 계책을 맡기며 한 말입니다.

## 고지

개인 프로젝트입니다. 의료나 상담을 대신하지 않습니다. 글꼴은 [프리텐다드](https://github.com/orioncactus/pretendard)와 [송명](https://github.com/google/fonts/tree/main/ofl/songmyung)이고, 둘 다 SIL 오픈 폰트 라이선스를 따릅니다.
