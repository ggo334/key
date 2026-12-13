# QwertyKeyboard — Android Custom Keyboard (QWERTY + Emoji)

![Build Android APK](https://github.com/ggo334/key/actions/workflows/android-ci.yml/badge.svg)

A simple Android soft keyboard with a **computer-style QWERTY layout**, an **emoji panel**,
and a number/symbol page. It is a real Android **Input Method (IME)**, so once enabled it can
be selected as the **default keyboard** system-wide.

## Features

- QWERTY rows like a physical keyboard (`q w e r t y u i o p` …)
- Shift key for uppercase (`⇧`)
- Number & symbol page (`?123`)
- Modifier keys on the main QWERTY row: **Esc** sends the real `KEYCODE_ESCAPE` event; **Ctrl** and **Alt** are sticky toggles — tap to highlight green, then tap a letter/digit to send a meta-modified key (e.g. Ctrl+C, Alt+X) that terminal apps such as Termux recognize. They release automatically after the following key.
- Math symbol page (key `∑` on the symbol page): Greek/constants, arithmetic, relations
  (`≠ ≈ ≤ ≥ ∈ ⊆ ⇒ → …`), set theory, logic, brackets and operators
- Emoji panel with 5 categories: Smileys, Gestures, Animals, Hearts & Symbols, Objects
- Indonesian word prediction strip: up to 6 suggestions above the keyboard from a
  bundled ~32k-word dictionary; tap a chip to replace the word being typed
  (dictionary normalized from the public-domain `geovedi/indonesian-wordlist`
  myspell + ivanlanin lists)
- Backspace, space, enter keys
- Works in every app that accepts text (messengers, browser, notes, etc.)
- Zero third-party dependencies (framework `Keyboard` / `KeyboardView` only)

## Requirements

- Android SDK Platform 33 (compileSdk 33), minSdk 21 (Android 5.0+)
- JDK 11+ to build
- Gradle 7.6.4 (Gradle wrapper included)

## Build

```bash
# Point local.properties to your SDK (already set for this machine)
./gradlew assembleDebug
```

The APK is produced at:

```
app/build/outputs/apk/debug/app-debug.apk
```

A copy of the built APK is also published under [`apk/`](apk/).

## Install on a phone

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Or copy the APK to the phone and tap it (allow “Install unknown apps” for your file manager).

## Enable & set as default keyboard (important)

Android does **not** let an app enable itself silently; two manual steps are required:

1. Open the **QWERTY Keyboard** app → tap **“1. Aktifkan Keyboard”** → enable
   **QWERTY Keyboard** in the system settings list.
2. Tap **“2. Jadikan Keyboard Default”** → pick **QWERTY Keyboard** in the chooser
   (or go to *Settings → System → Languages & input → On-screen keyboard* and change default).
3. Open any text field; the keyboard appears. Use the `😀` key for emoji and `?123` for
   numbers/symbols.

## Project structure

```
app/src/main/
├── AndroidManifest.xml          # BIND_INPUT_METHOD IME service declaration
├── java/com/dola/qwertykeyboard/
│   ├── KeyboardIME.java         # InputMethodService + QWERTY/emoji logic
│   └── MainActivity.java        # Enable / pick-default helper screen
└── res/
    ├── xml/
    │   ├── method.xml           # IME subtype metadata
    │   ├── keyboard_qwerty.xml
    │   ├── keyboard_qwerty_upper.xml
    │   ├── keyboard_symbols.xml
    │   └── keyboard_math.xml
    ├── layout/                  # input_view, emoji panel, main screen
    └── values/                  # strings, colors, theme
```

## Push to GitHub

```bash
git init
git add .
git commit -m "Initial commit: QWERTY keyboard with emoji support"
git branch -M main
git remote add origin https://github.com/<your-account>/QwertyKeyboard.git
git push -u origin main
```

## License

MIT — use, modify, and redistribute freely.
