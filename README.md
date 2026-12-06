# YESMIN AI – Phase 1

Female AI companion + Jarvis-style Android assistant.
**Phase 1 = project architecture + functional Material 3 UI (dark/light), 5 bottom-nav screens, Settings.**
AI, voice, phone control and YouTube features come in Phases 2–8.

## Project structure
```
YesminAI/
├── settings.gradle.kts / build.gradle.kts / gradle.properties
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/yesmin/ai/
        │   ├── YesminApp.kt
        │   ├── MainActivity.kt
        │   ├── data/
        │   │   ├── model/ChatMessage.kt
        │   │   └── assistant/ (AssistantEngine, StubAssistant)
        │   └── ui/
        │       ├── theme/       (Color, Theme – dark + light)
        │       ├── navigation/  (YesminRoot, bottom nav)
        │       ├── viewmodel/   (YesminViewModel)
        │       ├── components/  (YesminAvatar, MessageBubble, ChatInputBar, StatusChip)
        │       ├── home/ chat/ phone/ coding/ settings/
        └── res/  (strings, themes, adaptive launcher icon)
```

## Build options

### Option A – Android Studio (sabse aasan)
1. Android Studio kholen → **Open** → `YesminAI` folder select karein.
2. Gradle sync hone dein → **Build > Build APK(s)**.
3. APK: `app/build/outputs/apk/debug/app-debug.apk`

### Option B – Termux (command line)
Termux mein full Android build ke liye zyada setup chahiye (aapt2 aur Android SDK arm64 par mushkil hote hain).
Recommended flow:
1. Termux mein code edit/manage karein.
2. Build ke liye GitHub Actions ya PC/Android Studio use karein.

Agar Termux mein try karna ho:
```bash
pkg update && pkg upgrade -y
pkg install -y openjdk-17 gradle git
# Android SDK command-line tools aur build-tools 34 install karein (Termux ke liye alag guide)
cd YesminAI
gradle wrapper --gradle-version 8.7     # gradlew bana dega
./gradlew assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk` → install karne se pehle
Settings > Security mein "Unknown sources" allow karein.

> Note: `gradle-wrapper.jar` binary file is zip mein shamil nahi; upar wali
> `gradle wrapper` command ya Android Studio se khud ban jayegi.

## Permissions (declared, asked lazily)
- INTERNET – Gemini API (Phase 2)
- RECORD_AUDIO – voice (Phase 3)
- POST_NOTIFICATIONS – reminders (Phase 7)
- CAMERA – camera assistant (Phase 7)

Accessibility Service Phase 4 mein add hogi, user manually Settings se enable karega.

## Roadmap
| Phase | Scope | Status |
|---|---|---|
| 1 | Architecture + functional UI + Settings | ✅ this zip |
| 2 | Gemini API, AI personality, memory | next |
| 3 | Voice input + female TTS | |
| 4 | App launching + Accessibility Service | |
| 5 | YouTube search & music | |
| 6 | Coding Studio (Gemini) | |
| 7 | Memory, notes, reminders, tools | |
| 8 | Testing, optimization, release APK | |
