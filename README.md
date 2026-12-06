# Smart Edge Gestures — Kotlin Android Project

An offline-first native Android project starter for the Smart Edge Gestures app. The floating panel is styled from the user's reference screenshot: a translucent rounded panel, vertical brightness/volume controls, media controls, and a compact 4×3 shortcut grid.

## Build configuration
- Android Gradle Plugin: 8.2.2
- Kotlin: 1.9.22
- Compile SDK: 34 (Android 14)
- Target SDK: 28
- Minimum SDK: 21 (Android 5.0)
- Language: Kotlin

**SDK 34 does not mean Android 14 is the minimum.** `minSdk 21` is the minimum supported OS. Some system controls are restricted or differ by Android version/manufacturer.

## Included source modules
- Main activity with feature entry points and local settings.
- Floating overlay panel with drag-to-move, brightness/volume sliders, media keys, Wi-Fi/mobile-data/Bluetooth settings shortcuts, flashlight, alarm, display settings, screenshot action hook, and screen-record entry.
- Left/right edge touch zones with simple swipe mapping (up = Home, down = Recents, short = Back), requiring overlay permission and enabled Accessibility service for global actions.
- Accessibility service configuration for global system actions.
- Android Quick Settings tile that opens the floating panel (add it manually from the system Quick Settings edit screen on Android 7+).
- Screen recording flow using MediaProjection permission and a foreground notification with a stop action; saves MP4 in the app's private `Recordings` directory.
- SAF JSON export of basic edge settings.

## Important limitations
This is a **starter project/source**, not a finished, tested release APK. It was not built on an Android SDK in this environment, and no APK has been verified. Before daily use, open it in an Android Gradle/Kotlin-capable IDE, sync Gradle, build, install, and test on the target device.

- The screenshot is used as a visual reference; the panel is a native approximation, not a pixel-identical copy.
- Internal playback audio capture and mixed internal+microphone audio are not implemented in this version; the recording screen labels those choices as not currently active. Microphone recording requires runtime permission and should be added/verified before release.
- Android 10+ restricts direct toggling of Wi-Fi/mobile data; the panel opens system settings where direct control is blocked.
- Some quick controls (brightness write, Bluetooth, screenshot, Home/Back/Recents) require permissions, accessibility enablement, or device/version support.
- Full customizable per-gesture action mapping, backup restore/ZIP, recording gallery/share/delete, pause/resume, screen recorder tile, and manufacturer-specific compatibility still need implementation/testing.
- Edge touch zones are a basic implementation; their height/position/sensitivity settings are stored but not yet fully applied to the overlay geometry.

## Build
Open the project folder in an Android IDE that supports Gradle projects, sync, then choose **Build APK**. If using a phone-only IDE, import the extracted project folder and let it download the Gradle/Android build components. Gradle 8.2-era builds generally require a compatible JDK (17).
