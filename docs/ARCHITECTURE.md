# Architecture

Four rules, and every file follows them.

## 1. A feature owns a folder at every layer

`database/app`, `database/search`; `helper/sync/AppsTask`, `helper/sync/ContactsTask`;
`activities/settings`, `activities/adapter/app`. A screen never queries SQL directly and a
DAO never touches a View.

## 2. Storage is one database per concern

The app index and the search history have different lifetimes: the index is a cache that can
be rebuilt in a second, the history is user data that must survive. Two databases, two
repositories, two owners.

## 3. Views are built in code

`views/` holds the three ViewGroups the screens are assembled from. There is no layout XML
for the app's own screens, which means a row type is defined once and every screen that shows
it looks the same by construction.

## 4. Background work is one runner

`helper/TaskRunner` is two threads and a main-looper callback. Every indexer returns a plain
list; the caller decides when to run it and what to do with the result. No coroutine runtime,
no observable soup.

## Adding a source

1. Write `helper/sync/<Source>Task.kt` returning a small data class.
2. Add a flag to `PreferenceManager`.
3. Add a row to `SearchSourcesActivity`.
4. Map its results to `SearchRow` in `HomeActivity.build`.

Four files, none of them the other three.
