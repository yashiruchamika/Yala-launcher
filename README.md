# Yala Launcher

**Yala** (`com.y_launcher`) is a customizable, search-first Android home screen launcher built with Kotlin, Jetpack Compose, and Material Design 3. Inspired by modern power-user launchers like Kvaesitso and One UI's flexible home controls, Yala combines universal instant search, modular live widgets, multiple drawer layouts, and automatic Material You wallpaper color adaptation.

---

## Screenshots

| Home Screen & Modular Widgets | Custom Mode (Manual Reorder, Spacing & Widgets) | Categories Mode | List Mode |
| :---: | :---: | :---: | :---: |
| ![Home Screen](public/assets/aistudio/screenshot_1_3e175e0b.png) | ![Custom Drawer Mode](public/assets/aistudio/screenshot_2_b7560723.png) | ![Categories Drawer Mode](public/assets/aistudio/screenshot_3_8fc3d7aa.png) | ![List Drawer Mode](public/assets/aistudio/screenshot_4_c1d5bfb3.png) |

---

## Features

### Material You Wallpaper Adaptation (MUI)
- **Live Wallpaper Palette Extraction**: Automatically analyzes built-in wallpaper presets (*Nordic Dusk*, *Obsidian Topo*, *Sage Glass*, *Mesh Gradient*) and custom device photos (`CUSTOM_PHOTO`) to extract seed, accent, container, and contrast-safe font colors.
- **Adaptive Fonts, Accents & Borders**: Adapts `MaterialTheme.colorScheme`, clock typography contrast, pill buttons, and card borders to match the active wallpaper and dim scrim.
- **Themed App Icons**: Toggleable duotone `ColorMatrix` icon tinting (`Themed App Icons`) maps app icons into the extracted wallpaper palette across home, dock, search, and drawer views.
- **Manual Override**: Includes curated preset palettes (*Nordic Frost*, *Warm Amber*, *Sage Emerald*, *Amethyst Dusk*, *Monochrome*) plus Android 12+ system dynamic color support.

### Search-First Home Screen
- **Universal Instant Search**: Search installed apps by name, custom alias, or tags, with instant inline **math expression evaluation** (e.g., `24 * 12`) and **unit conversions** (length, weight, temperature, data) plus quick web search fallback.
- **Flexible Placement**: Position the search bar at the **Top**, **Middle** (below the first widget), or **Dock Bottom**, and switch clock styles (*Editorial*, *Stacked Bold*, *Compact Pill*, or *Hidden*) with configurable alignment, 24-hour format, and seconds display.

### App Drawer & Layout Modes
- **Home & Apps** or **Home Only (One UI)** layout modes.
- **Four Drawer View Modes**:
  - **Vertical Grid**: Fast scrolling grid with optional A–Z or Category section headers.
  - **Custom**: Paged horizontal layout with manual icon reordering (**Reorder** + directional nudging), live horizontal/vertical icon spacing sliders (**Spacing**), and per-page modular widget placement (**+ Widget**).
  - **Categories**: Automatically groups apps by Android install category (*Social & Comms*, *Games*, *Productivity*, *Media & Audio*, *Utilities & Tools*, *News & Reading*, *Other*) inside dedicated folder cards.
  - **List**: Compact vertical list with category labels, custom `#tags`, pin indicators, and launch counts.
- **9 Sort Options**: Alphabetical (`A → Z`, `Z → A`), `Most Used`, `Recent`, `Newest`, `Updated`, `Pinned`, `By Category`, and `Custom Order (Manual)`.
- **App Customization**: Long-press any app to pin to favorites, rename with a custom alias, assign custom `#tags`, hide/unhide, move manually, open App Info, or uninstall.

### Modular Home Widgets
- **Pinned Favorites**: Quick-launch row/grid of starred apps.
- **Most Frequent**: Real-time widget tracking your most frequently opened apps with live launch badges and optional Android `UsageStatsManager` sync.
- **Tag & Category Bar**: One-tap filter chips for quick drawer filtering.
- **Device Pulse**: Live battery level & charging state, free internal storage, device uptime, and network connectivity status.
- **Focus Scratchpad**: Inline quick notes and checkable tasks saved locally.
- **System Shortcuts**: One-tap toggles/shortcuts to Wi-Fi, Bluetooth, Display, and Sound settings.

---

## Architecture & Project Structure

Yala uses **MVVM** with `StateFlow`, Kotlin Coroutines, and **Jetpack DataStore** (`Preferences`) for persistent configuration.

```text
app/src/main/java/com/example/
├── MainActivity.kt                     # Edge-to-edge host, theme wiring, broadcast receivers
├── data/
│   ├── InstalledAppsRepository.kt      # PackageManager query, categories, UsageStatsManager sync
│   ├── LauncherPreferencesRepository.kt# DataStore persistence for layout, MUI theme, tags & notes
│   └── SearchEngine.kt                 # Fuzzy app search, math evaluator & unit converter
├── model/
│   └── LauncherModels.kt               # Domain models, enums & LauncherPreferences
└── ui/
    ├── LauncherHomeScreen.kt           # Main home canvas, search dock & drawer overlay
    ├── LauncherViewModel.kt            # Reactive UI state, sorting, reordering & widget controls
    ├── components/
    │   ├── AppContextDialog.kt         # Long-press app actions (pin, alias, tags, hide, info)
    │   ├── AppDrawerSheet.kt           # Vertical, Custom, Categories & List drawer views
    │   ├── AppIconTile.kt              # Adaptive shapes & Material You duotone icon rendering
    │   ├── ClockHeader.kt              # Wallpaper-adaptive clock & date styles
    │   ├── CustomizeHomeSheet.kt       # Live tabbed studio sheet (Layout, Icons, Theme & Wall)
    │   ├── HomeWidgets.kt              # Modular widgets (Pinned, Most Frequent, Pulse, Notes)
    │   ├── SearchBarAndResults.kt      # Universal search bar & instant calculation cards
    │   └── WallpaperBackdrop.kt        # Bundled, procedural & custom photo wallpaper renderer
    └── theme/
        ├── Color.kt                    # Preset accent palettes
        ├── Theme.kt                    # KovaLauncherTheme & CompositionLocal tokens
        ├── Type.kt                     # Custom typography scale
        └── WallpaperPaletteExtractor.kt# Async bitmap color histogram & adaptive token generator
```

---

## Requirements & Setup

- **Android SDK**: `minSdk 24` (Android 7.0+), `targetSdk 36`
- **Tech Stack**: Kotlin, Jetpack Compose (BOM), Material 3, Jetpack DataStore, Coil, Coroutines
- **Key Permissions** (all optional / standard launcher scope):
  - `QUERY_ALL_PACKAGES` & `REQUEST_DELETE_PACKAGES` — discover launchable apps and trigger uninstall flows.
  - `PACKAGE_USAGE_STATS` *(optional)* — sync system-wide launch frequencies in the **Most Frequent** widget (can also work purely from in-launcher launches without extra permission).
  - `ACCESS_NETWORK_STATE` — display live network status in **Device Pulse**.
  - Custom wallpapers use the zero-permission Android Photo Picker (`PickVisualMedia`).

### Build

```bash
gradle assembleDebug
```

To set Yala as your default Android launcher, open **Customize Home → Layout → Set as Default Home App** or select **Yala** in Android system **Default Apps → Home app** settings.
