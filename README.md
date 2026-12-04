# Nijatva UniSearch

`in.nijatva.unisearch` — one field over the apps, shortcuts, contacts, files, calendar and
settings screens on the device, plus the two things a search box can answer without leaving
it: arithmetic and unit conversion.

No Compose, no AppCompat, no analytics, no network at runtime. The screens are built in code
and the only UI dependency is RecyclerView.

## Why a separate app

Three things a launcher can never do, and this app can:

- **Be the digital assistant.** It declares `ACTION_ASSIST`, so the system offers it in the
  assistant slot and it opens from anywhere with the assistant gesture.
- **Open over another app** (the overlay pill, behind the system's own permission).
- **Stay out of the launcher's permission budget.** Contacts, files and calendar live here,
  behind their own switches, not in the app that draws the home screen.

## Structure

```
app/src/main/java/in/nijatva/unisearch/
├── App.kt                      the container: prefs, permissions, repositories
├── SearchWidget.kt             AppWidgetProvider
├── constants/                  Constants, ThemeConstants
├── manager/                    PreferenceManager, PermissionManager
├── database/
│   ├── app/                    App, AppDao, AppDatabase, AppRepository
│   └── search/                 Search, SearchDao, SearchDatabase, SearchRepository
├── helper/
│   ├── TaskRunner.kt           two threads, a main-looper callback
│   └── sync/                   AppsTask, ShortcutsTask, ContactsTask, FilesTask, CalendarTask
├── utils/
│   ├── SearchUtils.kt          the ranking
│   ├── LaunchUtils.kt          every way a result opens
│   ├── Dialogs.kt
│   └── inline/                 CalculatorUtils, CalculateUnitUtils
├── views/                      SearchBarView, SettingsView, AppView — custom ViewGroups
├── activities/
│   ├── HomeActivity.kt         the search screen
│   ├── SettingsActivity.kt     the settings root
│   ├── adapter/search/         SearchAdapter, SearchViewHolder
│   ├── adapter/app/            AppAdapter, AppViewHolder
│   └── settings/               Appearance, SearchSources, LaunchIntegration
│       ├── search/             ManageSearchActivity
│       └── bottomsheet/        SeasonsSheetDialog, IconPackSheetDialog, SearchSheetDialog
└── service/TileService.kt      Quick Settings tile
```

The rule the tree follows: **a feature owns a folder at every layer.** Its screen lives in
`activities/`, its storage in `database/`, its indexer in `helper/sync/`, and anything it
shares goes to `utils/`. Nothing reaches across a folder it does not own.

## Permissions

`READ_CONTACTS`, `READ_CALENDAR`, `READ_MEDIA_IMAGES`, `READ_MEDIA_AUDIO`, and the system
overlay permission for the floating pill. Each is asked at the moment its feature is switched
on, never at launch, and a refusal turns the switch back off instead of leaving a lie.

Package visibility comes from `<queries>` intents, not `QUERY_ALL_PACKAGES`.

## Build

```
gradle :app:assembleDebug
```

No Gradle wrapper is committed, so either run `gradle wrapper` once or use the CI workflow,
which installs Gradle 8.9 itself.

## Known gaps

- **Room is not used.** Storage is `SQLiteOpenHelper` with the same Entity/Dao/Database/
  Repository shape, so it can be swapped for Room without touching a screen.
- **Icon packs** are listed but not applied: reading another app's drawables needs a pack
  engine (`appfilter.xml` parsing plus a drawable cache) that is not written yet.
- **Search overlay** asks for the system permission; on devices where the suite policy bans
  it, delete the one switch that starts it and nothing else changes.
