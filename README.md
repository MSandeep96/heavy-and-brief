# Heavy & Brief

Native Android strength-training app built in **Kotlin**, **Jetpack Compose**, **Material 3 (dark mode)**, **MVVM**, **Hilt**, **Room**, and **Jetpack DataStore** targeting **Android SDK 36**.

Designed for focused **25–30 minute home dumbbell workouts** on an alternating **Workout A / Workout B** split (3 days/week).

## Features
- **Guided Warm-Up Engine (~4 min):** 4 auto-advancing 30s general mobility drills (Arm Circles, Torso Twists & Hip Hinges, Bodyweight Reverse Lunges, Band Pull-Aparts / Wall Slides) + auto-calculated **50% ramp-up sets** (rounded to nearest increment, min 5 lb) before the first 2 compound lifts of each session with a **60s transition rest**.
- **Workout A / B Full-Body Split:**
  - **Workout A:** Incline DB Bench Press, Single-Arm DB Row, DB Bulgarian Split Squat, Optional Lateral Raise finisher.
  - **Workout B:** DB Romanian Deadlift (RDL), Seated DB Overhead Press, Pull-Ups / Chest-Supported Incline Row, Optional Hammer Curl finisher.
- **Double Progression Auto-Engine:** Thumb-friendly rep tap chips + form quality selector (`Solid`, `1–2 RIR`, `Failure`). Automatically bumps working weight (`+2.5 lb` or `+5 lb`) for the next session only when **both** working sets hit the top of the rep range with solid form.
- **Size/Bulk Drop-Set Mode:** Toggleable `-25%` immediate drop set to failure after Set 2 on pressing and rowing movements.
- **Guided Workout Player:** Screen-awake (`FLAG_KEEP_SCREEN_ON`) player with custom looping Jetpack Compose `Canvas` movement demos for every warm-up drill and lift, auto-triggered circular rest timer (`+15s` / `-15s` / Skip), 3-second audio chime (`ToneGenerator`) + haptic cues, and a post-workout summary.
- **Local Persistence:** Room database for session history, completed sets, and exercise progression; DataStore for A/B split alternation, dumbbell increments, and feature toggles.

## Build & Download APK
- **GitHub Actions:** Every push to `main` runs `./gradlew testDebugUnitTest assembleDebug` and uploads `HeavyAndBrief-debug-apk` (`app-debug.apk`).
- **Local build:**
  ```bash
  ./gradlew testDebugUnitTest assembleDebug
  ```
