# Making your app searchable through nijatva-unisearch

`unisearch` answers Android's own search intents, so a search from anywhere on the phone can land in
the suite.

## What it handles

```
android.intent.action.SEARCH
android.intent.action.WEB_SEARCH
```

Any app or system surface that fires one of those gets a Nijatva result screen instead of a browser.

## Why it is separate from the hub

The **hub** is an index the suite queries directly. **Unisearch** is the door Android knocks on. Two
different jobs:

```
hub         inside the suite, no intent, fast
unisearch   from outside, via the system's search intent
```

An app that wants its content in the launcher's own search box publishes to the hub. An app that
wants to answer the phone's search button registers the intent.

## Declaring it

```xml
<intent-filter>
    <action android:name="android.intent.action.SEARCH" />
    <category android:name="android.intent.category.DEFAULT" />
</intent-filter>
<meta-data android:name="android.app.searchable"
           android:resource="@xml/searchable" />
```

## What to return

The same rows you publish to the hub. One source of truth, two doors.

## The rule

**Do not register the search intent unless you can answer it in under a second.** A search that
opens a spinner teaches the person to stop using that button, and they will not come back to it.
