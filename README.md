<div align="center">
  <img src="logo.png" alt="WArk Logo" width="140" />
  <h1>WArk — Winter Arc 101</h1>
  <p><strong>Offline-first native Android fitness, body recomposition & habit tracker for a 101-day Winter Arc (Dec 7, 2026 – Mar 18, 2027).</strong></p>

  <p>
    <img src="https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Room-SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white" alt="Room" />
    <img src="https://img.shields.io/badge/Health%20Connect-Synced-10B981?style=for-the-badge" alt="Health Connect" />
    <img src="https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Min SDK 26" />
  </p>
</div>

---

## Overview

**WArk** (*Winter Arc 101*) is a zero-bloat, offline-first Android app built in **Kotlin** and **Jetpack Compose** to track a 101-day cut and body recomposition from **December 7, 2026 (Day 1)** to **March 18, 2027 (Day 101)**.

It pairs a deep-navy Material 3 interface with **Google Health Connect** auto-sync (Steps, Nutrition, Sleep, and Lyfta/Exercise workouts), a **4:00 AM logical day rollover**, **Exam Mode** adaptive targets, interactive **Progress & Body** charts, and a customizable **Jetpack Glance** home screen widget.

---

## Key Features

### Today Dashboard & Goal Details
- **2×3 Circular Progress Grid:** Live animated rings for **Calories** (budget remaining), **Protein** (tiered color scale: Low / Fair / Close / Hit), **Steps** (Health Connect read-only), **Sleep** (Material 3 clock picker), **Direct Core** (weekly `2/2` target across Decline Crunches, Cable Crunches, and Hanging Leg Raises), and **Synced Workouts**.
- **3D Card Flip → Expand Details:** Long-pressing any goal card lifts, flips in 3D, and expands into **`GoalDetailScreen`** with `Day`, `Week` (7-day), and `Month` views, inline value & note editing, and a horizontally scrollable timeline.
- **4:00 AM Logical Day Rollover:** Late-night steps and logs between `00:00` and `03:59` count toward the active day rather than resetting prematurely at midnight.
- **Exam Mode:** Shifts the app accent to crimson/red and adjusts daily targets without breaking streaks:
  - Calories: `≤ 1,800 kcal` *(up from `1,600 kcal`)*
  - Protein: `60g+` *(scaled tiers, down from `80g+`)*
  - Steps: `8,000` *(down from `10,000`)*
  - Sleep: `6.0h+` *(down from `7.5h+`)*
- **Custom Goals & Meds Streak:** Add daily/weekly/monthly/custom-day goals in Settings and track twice-daily meds for 3-day Cheat Meal rewards.
- **Integrated Calendar & Directional Jump Pill:** Tap the date bar for a full-arc calendar with per-day completion dots and weekly Core outline borders, plus a directional `Jump to Today` floating pill.

### Google Health Connect & Lyfta Sync
- Auto-syncs **Steps**, **Nutrition** (Calories & Protein), **Sleep**, and **Exercise Sessions** (including **Lyfta** workouts) over the `04:00 → 04:00` logical day window.
- Deduplicates exercise sessions and overwrites edited workout durations/summaries on re-sync (plus a **Re-sync Workouts** action in Settings).

### Progress & Body Measurements
- **Progress Tab:** `Week` / `Month` timeframe toggle with `< [Range] >` paging and interactive tap tooltips across:
  1. **101-Day Consistency Heatmap**
  2. **Weight Trend** (7-day rolling average vs. raw weigh-ins)
  3. **Daily Calories, Sleep, and Steps** charts
  4. **Navel Waist vs. Checkpoints** (`Jan 10`, `Feb 14`, `Mar 18`)
  5. **Auto-Calculated Body Metrics** (BMI, WHtR, Golden V-Taper, U.S. Navy Body Fat %)
- **Body Tab:** **Day 1 vs. Latest** comparison table, **Checkpoint Roadmap**, partial single-metric logging with auto-timestamps, and interactive **Week / Month** trend charts for all **10** body metrics.

### Jetpack Glance Home Screen Widget
- Resizable **2×1, 2×2, 2×3, 4×1, and 4×2** widget layouts with circular progress rings, `<` / `>` day-switch arrows, deep-link tap to the viewed day, and customizable background/border/goal slots in Settings.

### Notifications & Local Backup
- Dedicated **Notification Settings** sub-screen for Evening Log, Pre-Bed Wind-Down, Sunday Morning Weigh-In (auto-muted in Exam Mode), Meds reminders, and Checkpoint alerts.
- Full **JSON Export / Import** (logs, measurements, goal notes, custom goals, and settings) with clipboard copy and in-app viewer.

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| **Language** | Kotlin (JVM 17) |
| **UI** | Jetpack Compose, Material 3, Custom `Canvas` Charts |
| **Persistence** | Room (`WinterArcDatabase` v13 with full migrations) + Kotlinx Serialization |
| **Health Sync** | Google Health Connect (`androidx.health.connect:connect-client`) |
| **Background Work** | WorkManager + AlarmManager + BootReceiver |
| **Home Widget** | Jetpack Glance (`GlanceAppWidget`) |

---

## Building & Installing

1. Clone the repository:
   ```bash
   git clone https://github.com/KayyTie/WArk.git
   cd WArk
   ```
2. Open in **Android Studio** (JDK 17+ / Android SDK 36) or build from the command line:
   ```bash
   ./gradlew assembleDebug
   ```
3. Install on a connected Android 8.0+ (`minSdk 26`) device:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
