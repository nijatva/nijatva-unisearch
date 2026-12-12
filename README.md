# Nijatva Unisearch (Android Kotlin + Jetpack Compose)

Offline-first, zero-GMS universal Android search and settings suite built in Kotlin with Material 3 AMOLED Dark UI (`#000000` background, `#12131D` rounded cards).

## Included Screens & Modules
- **Universal Search Home** (`UniversalSearchHomeScreen`): Live app search (with fuzzy matching), inline math calculator, compact quick-search bar (Qmamu, Aekant, YouTube, Mappls, Indus Appstore, Sarvam AI).
- **App Settings** (`AppSettingsScreen`): Search Overlay toggle, Digital Assistant intent, Appearance, Search Results, Search Engine, Widget Options, Launch & Integration, and Nijatva Unisearch v2.4 credits card.
- **Appearance** (`AppearanceScreen`): Theme switcher, Seasonal Theme bottom sheet, Icon Pack picker sheet, Blur & Transparency sliders, Bottom searchbar/results toggles.
- **Search Engine & Quick Search Apps** (`SearchEngineScreen`, `QuickSearchAppsScreen`): Primary search engine picker sheet, custom search URL (`%s`), visibility toggles, and reordering.
- **Widget Options & Home Widget** (`WidgetOptionsScreen`, `UnisearchWidgetProvider`): Live interactive widget preview, 5 theme presets, transparency slider, New Design toggle, and native `requestPinAppWidget` support.
- **Search Results Sub-screens** (`AppsSettingsScreen`, `ExcludedAppsScreen`, `WebSearchScreen`, `ContactSearchScreen`, `FileSearchScreen`): Installed apps scanner (`PackageManager`), excluded apps eye toggle, web history manager, and default app pickers for contacts and files.

## How to Build in Android Studio
1. Extract `Nijatva-Unisearch-Android.zip`.
2. Open the extracted `NijatvaUnisearch` folder in **Android Studio (Ladybug / Meerkat or newer)**.
3. Let Gradle sync with JDK 17 (`compileSdk = 35`, `minSdk = 26`).
4. Run on emulator or physical device.

## Licence

Nijatva is free software: you can redistribute it and/or modify it under the terms of the
GNU General Public License as published by the Free Software Foundation, either version 3 of
the License, or (at your option) any later version.

It is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even
the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
[LICENSE](LICENSE) file for the full text.
