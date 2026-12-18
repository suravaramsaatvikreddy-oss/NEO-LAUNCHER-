# NEO Launcher

A lightweight, monochrome, dot-matrix styled Android home launcher inspired by the Nothing OS look.
Independent project: it is **not** affiliated with Nothing and uses no Nothing logo or assets.

Target: JioPhone Next (Android 11 Go, 2 GB RAM). minSdk 26, compile/target SDK 34, Kotlin, native Views, no UI libraries beyond AppCompat/RecyclerView.

## Architecture

| Piece | Role |
|---|---|
| `HomeActivity` | The real HOME screen (`MAIN` + `HOME` + `DEFAULT`, `singleTask`). Clock, date, battery, weather, 4 favourites, 4-slot dock. Swipe up opens the drawer, long-press opens the menu. |
| `AppDrawerActivity` | Grid of all launchable apps, live search, alphabetical, hide / app info on long-press. |
| `SettingsActivity` | Clock style, 24h, date, wallpaper, weather + city, favourites, dock, icon size, grid spacing, monochrome icons, hidden apps, reset. |
| `MainActivity` | Setup screen shown when opened from another launcher; requests the HOME role / opens default-home settings. Shows detected API level. |
| `widgets/` | `DotMatrixView` + `DotFont` (own 5x7 dot font, no font files), `ClockWidget`, `WeatherWidget`. |
| `utils/` | `Prefs` (SharedPreferences), `AppRepository` (PackageManager, cached), `IconLoader` (bounded LruCache, 2 threads), `WeatherRepository` (Open-Meteo), `PackageChangeReceiver`, `AppPicker`. |

Performance notes: no services, no polling (clock uses `ACTION_TIME_TICK`, receivers only registered while visible), icons rendered off the main thread at the exact size needed and cached under a hard memory cap (cleared on `onTrimMemory`), weather refreshed at most every 30 minutes.

Android 11 package visibility is handled with a narrow `<queries>` block (launcher intents plus dial / camera / messaging / browser for the automatic dock). No `QUERY_ALL_PACKAGES`. Only permission: `INTERNET` (optional weather).

## What it deliberately does not do

- It cannot open the notification shade or quick settings; Android does not allow launchers to.
- "Hidden apps" only hides them inside NEO's drawer; Android does not let a launcher truly hide apps system-wide.
- Wallpaper: choose pure black or the system wallpaper (picked via the system picker).
- Weather uses the free Open-Meteo API (no key, no location permission): enter a city in Settings. Offline it shows the last cached reading marked `CACHED`.

## Build with GitHub Actions

1. Create a new GitHub repository (e.g. `NEOLauncher`) and upload **the contents** of this folder so `app/`, `build.gradle.kts` and `.github/` sit at the repo root (make sure the hidden `.github` folder is included). With git:
   ```
   git init
   git add .
   git commit -m "NEO Launcher"
   git branch -M main
   git remote add origin https://github.com/<you>/NEOLauncher.git
   git push -u origin main
   ```
2. The push to `main` starts the workflow automatically. You can also open the **Actions** tab, pick **Build debug APK** and press **Run workflow**.
3. When the run is green, open it and download the artifact **NEO-Launcher-debug-apk** (a zip containing `app-debug.apk`).

The workflow installs JDK 17, the Android SDK and Gradle 8.7 itself, so no Gradle wrapper file is needed. To build locally: open the folder in Android Studio (Koala or newer), or run `gradle assembleDebug` with Gradle 8.7+.

## Install on JioPhone Next

1. Copy `app-debug.apk` to the phone (USB, or download it from the GitHub artifact link in the phone's browser).
2. Open it with the Files app; allow "install from this source" if asked; tap Install.
3. Alternatively with USB debugging: `adb install app-debug.apk`.

## Make it the default home app

- Open **NEO Launcher** once and tap **SET AS DEFAULT HOME** (system dialog on Android 10+), or
- Press the Home button, choose **NEO Launcher** and tap **Always**, or
- Settings > Apps > Default apps > Home app > NEO Launcher.

To go back: choose your previous launcher in the same place.
