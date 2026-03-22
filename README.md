# TrackMe (WIP)

**TrackMe** is a personal, experimental **Android (mobile-only)** app that aims to help users understand and improve their daily habits by tracking:

- **App screen time / usage**
- **Step tracking** (bonus feature)

The project is still in development and the codebase is evolving.

---

## Goals

- **Offline-first**: the app should work without an internet connection.
- **Room as the source of truth**: local persistence is authoritative.
- **Supabase sync**: cloud backend is used to back up and/or sync data when available.

---

## Tech Stack

- **Kotlin** (Android)
- **Room** (local database) + **KSP** for annotation processing
- **Hilt** (dependency injection)
- **Kotlinx Serialization** (JSON)
- **Supabase** (backend):
  - PostgREST
  - Auth
  - Realtime
  - Functions
- **Ktor Android client** (network layer used by Supabase libs)

---

## Project Structure (high-level)

The app package is:

- `com.newme.trackme`

Notable entry points:

- `TrackMeApplication` — Application class annotated for **Hilt**
- `MainActivity` — current launcher activity

---

## Supabase Configuration

This project reads Supabase credentials from `local.properties` and exposes them via `BuildConfig`.

Create (or edit) a `local.properties` file at the **root** of the project and add:

```properties
SUPABASE_URL=your_supabase_project_url
SUPABASE_PUBLISHABLE_KEY=your_supabase_anon_or_publishable_key
```

Notes:
- Keep `local.properties` out of version control (recommended).
- If these are missing, the build will still succeed but the values may be empty at runtime depending on your implementation.

---

## Build / Run

Open the project in **Android Studio** and run the `app` configuration.

Minimum/target SDK (current):
- minSdk: **24**
- targetSdk: **36**

---

## Features (Planned / In Progress)

### Screen Time Tracking
Planned capabilities may include:
- Daily/weekly usage totals
- Per-app usage breakdown
- Basic insights (e.g., most-used apps, peak hours)

### Step Tracking (Bonus)
Planned capabilities may include:
- Daily step totals
- Simple trends over time

> Exact implementations may change as the project develops.

---

## Data Model & Sync (Planned Direction)

- **Room** stores local entities and is the **source of truth**.
- **Supabase** is used to:
  - Sync user data across installs/devices (optional direction)
  - Backup data
  - Support accounts/auth (optional direction)

Typical flow (intended):
1. Write/read from **Room**
2. Background sync attempts to push/pull changes with **Supabase**
3. Conflicts resolved with a defined strategy (TBD)

---

## Roadmap Ideas (Optional)

Some additions that could fit well:
- Local-first “insights” screen (charts, summaries)
- Notifications for usage limits / reminders
- Export data (CSV/JSON)
- Privacy controls (opt-in sync, local-only mode)

---

## Status

This repository is a **work in progress** and may have breaking changes.

---

## License

No license specified yet. (Add one if/when you’re ready.)
