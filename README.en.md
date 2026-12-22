<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/banner-en-dark.png">
  <img alt="Kkoe-jumeoni: sealed pouches for bad days" src=".github/assets/banner-en-light.png" width="100%">
</picture>

<br>

**An Android app of sealed pouches, each marked with when to open it**<br>
Fifteen come ready. You can tie your own on a good day and leave them for a bad one.

[![Release](https://img.shields.io/github/v/release/HPotty36/kkoe-jumeoni?style=flat-square&color=B83A28&label=release)](https://github.com/HPotty36/kkoe-jumeoni/releases/latest)
[![Android](https://img.shields.io/badge/Android-8.0%2B-1F3A73?style=flat-square&logo=android&logoColor=white)](#install)
[![Pouches](https://img.shields.io/badge/pouches-15-D9A63A?style=flat-square)](#features)
[![Storage](https://img.shields.io/badge/storage-on%20device-2F6650?style=flat-square)](#storage-and-network)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-5B2140?style=flat-square&logo=kotlin&logoColor=white)](#build)

[**Get the APK**](https://github.com/HPotty36/kkoe-jumeoni/releases/latest) · [Install](#install) · [Features](#features) · [Build](#build) · [한국어](README.md)

</div>

<br>

![Pouches, pulling the cord, the slip, and the record](.github/assets/gallery-en-light.png)

![The same screens in dark mode](.github/assets/gallery-en-dark.png)

*Kkoe-jumeoni* (꾀주머니) means "pouch of clever plans". In *Romance of the Three Kingdoms*, Zhuge Liang gives the general Zhao Yun three silk pouches before a dangerous trip and tells him when to open each one. This app works the same way. The app itself is in Korean.

## Install

1. Download `kkoe-jumeoni-x.y.z.apk` from the [latest release](https://github.com/HPotty36/kkoe-jumeoni/releases/latest) and open it.
2. If your browser or file app asks for permission to install unknown apps, allow it.

> [!WARNING]
> **Google Play Protect may block installs and updates.** When 0.2.1 was scanned on an emulator in December 2026, it was blocked as an app that "may be harmful", with no further reason given. All of the code is in this repository, so you can read it and [build it yourself](#build).

Needs Android 8.0 or later. After that, updates install from inside the app.

## Features

- **Pull to open.** The home screen is a patchwork cloth, one patch per pouch, and shows only when each one is for: "after a rejection", "right before an interview", "when I can't decide". Pull the cord down and the slip rises and unfolds. Let go early and it ties itself again.
- **The slip.** One line written vertically, the Three Kingdoms story it comes from with its chapter, and one thing to do today.
- **A note to next time.** Write how it went. It appears the next time you open that pouch.
- **Your own pouches.** Write when to open it and what to say, pick a cloth, and tie it. The text stays hidden until you open it.
- **When a plan isn't enough.** Korean crisis lines (109 and 1577-0199, both 24 hours) are at the end of the home screen and of every slip.
- **In-app updates.** Once a day the app checks GitHub for a new release and shows it on the home screen until you update. The first time, Android asks you to let the app install updates. Before installing, it checks the file's size and SHA-256 against the release, that it is signed with the same key as the installed app, and that it is newer.

### Storage and network

What you write stays in one file on the device. There is no account and no server. The network is used only to check for and download updates. If Android backup is on, that backup includes your pouches.

## Build

Needs Android Studio and Android SDK 37.2.

```bash
git clone https://github.com/HPotty36/kkoe-jumeoni.git
cd kkoe-jumeoni
./gradlew testDebugUnitTest assembleDebug
```

## Notes

A personal project. It does not replace medical care or counselling. Fonts are [Pretendard](https://github.com/orioncactus/pretendard) and [Song Myung](https://github.com/google/fonts/tree/main/ofl/songmyung), both under the SIL Open Font License.
