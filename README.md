# VyomAcre — Android App

Native Android client for **VyomAcre**, the AI + satellite-powered rooftop leasing marketplace by **Team Devdoots**.

Property owners list an idle rooftop, Google Earth Engine verifies the usable area from satellite imagery, and businesses (solar, telecom, logistics) discover those rooftops on a live map and send lease requests.

This repository contains the **Android application only**. The web frontend, FastAPI backend and geospatial engine live in the main project repo: [`Devdootjii/Devdoots_VyomAcre`](https://github.com/Devdootjii/Devdoots_VyomAcre).

---

## Contents

- [Status](#status)
- [Screens & features](#screens--features)
- [Architecture](#architecture)
- [Tech stack](#tech-stack)
- [Getting started](#getting-started)
- [Backend configuration](#backend-configuration)
- [Permissions](#permissions)
- [Project structure](#project-structure)
- [Release history](#release-history)
- [Known limitations](#known-limitations)
- [Roadmap](#roadmap)
- [Team](#team)
- [Credits & licensing](#credits--licensing)

---

## Status

| | |
|---|---|
| Package | `com.devdoots.vyomacre` |
| Version | **5.0** (versionCode 6) |
| Min SDK | 26 (Android 8.0) |
| Target / Compile SDK | 34 (Android 14) |
| Language | Kotlin 1.9.24 |
| UI | Jetpack Compose (Material 3) |
| Build | AGP 8.5.2, Gradle 8.7, JDK 17 |
| Signing | Debug keystore (see [Known limitations](#known-limitations)) |

Every screen is native Compose — there is no WebView wrapper.

---

## Screens & features

**Onboarding (logged out)**
First-run explainer: what VyomAcre is, what it does for property owners vs. businesses, and a four-step "How it works" walkthrough before sign-in.

**Authentication**
Sign in / sign up against the live backend, with owner and business (seeker) roles. `POST /api/auth/login`, `POST /api/auth/signup`. The JWT is stored locally and attached to every subsequent request. Includes a "Forgot password?" entry point (see [Roadmap](#roadmap)).

**Home**
Greeting header, live counters (listings / verified / scanned zones), and the verified rooftop feed.

**Explore**
Searchable rooftop list with server-side filters — roof type (`?roof_type=`) and minimum area (`?min_area=`).

**Listing detail**
Full record: owner, contact, claimed area, GEE-verified area, verification note, coordinates and status. Business accounts can send a lease request from here.

**Map dashboard**
Native map (osmdroid) with two tile layers — **ArcGIS World Imagery** (satellite) and **CARTO Dark** — matching the web map. Includes zoom in/out, locate-me, a satellite ⇄ dark toggle, on-map filters (roof type chips, minimum area, reset, fit-to-location), scanned-zone overlays and marker → detail cards.

**VyomAI**
Gemini-backed assistant. Shows an animated "thinking" bubble with an elapsed-seconds counter, auto-retries once, and surfaces the backend's error message with a Retry button.

**Profile**
Account card, role-aware tool shortcuts, Help centre, About, and sign out.

**Owner tools**
My listings (verification + approval status per rooftop), Add a rooftop (area, roof type, coordinates, or "use my current location"), and the lease-request inbox with accept / reject.

**Business (seeker) tools**
My lease requests with live status.

**Admin panel**
Platform counters and the verification queue with approve / reject.

**Help centre & About**
Expandable FAQs taken from the web Help page, quick actions, the platform story, live feature list, roadmap and team.

**Photos & video**
Owners attach photos and a video to a listing. Files go straight from the phone to Cloudinary with the unsigned preset from `GET /api/roofs/media-config`, then the returned URL is attached with `POST /api/roofs/{id}/media`. Limits (min/max photos and videos) come from the same config call. The listing detail screen shows the gallery.

**Digital agreements**
An accepted lease has a real agreement, read from `GET /api/lease-requests/{id}/agreement`: parties, property, terms, status. The app renders it and can generate a **PDF** on-device and hand it to the Android share sheet.

**Rent ledger**
`GET /api/lease-requests/{id}/rent` gives the month-by-month list with a paid/due summary. Owners can generate the schedule from the agreed terms (`POST .../rent/schedule`) and mark a month paid or due. The owner's UPI ID is shown with a one-tap "Pay via UPI" link.

**Settings**
Change password (`POST /api/auth/change-password`) and set the payout UPI ID (`POST /api/auth/upi-id`).

**Forgot / reset password**
`POST /api/auth/forgot-password` sends the reset link; the token from the email can be entered with a new password (`POST /api/auth/reset-password`).

**Privacy & consent**
Sign-up requires a consent checkbox linked to an in-app privacy policy, matching the backend's `consent` field.

**Lease terms on accept**
When an owner accepts a request they can set monthly rent, lease length and start date in the same call (`PATCH /api/lease-requests/{id}`).

**Admin extras**
Beyond the verification queue, admins see every account (`GET /api/admin/users`) and every lease request (`GET /api/admin/leases`).

---

## Architecture

```
┌───────────────────────┐      HTTPS/JSON      ┌────────────────────────────┐
│  Android app          │ ───────────────────► │  FastAPI backend           │
│  Kotlin + Compose     │                      │  devdoots-vyomacre-y0gr    │
│                       │ ◄─────────────────── │  .onrender.com             │
│  Retrofit + OkHttp    │   {status, code,     └────────────┬───────────────┘
│  StateFlow view model │     message, data}                │
└──────────┬────────────┘                                   │
           │                                     ┌──────────▼───────────────┐
           │ tiles                               │ PostgreSQL + Google      │
           ▼                                     │ Earth Engine + Gemini    │
   ArcGIS imagery / CARTO dark                   └──────────────────────────┘
```

All backend responses share one envelope:

```json
{ "status": "success", "code": 200, "message": "...", "data": { } }
```

### Endpoints used

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/auth/signup` | Create owner / seeker account |
| `POST` | `/api/auth/login` | Sign in, receive JWT |
| `GET` | `/api/auth/me` | Current profile |
| `GET` | `/api/roofs` | List rooftops (`status`, `verification`, `min_area`, `roof_type`, `owner_id`) |
| `GET` | `/api/roofs/verified` | Verified rooftops |
| `GET` | `/api/roofs/owner/{phone}` | An owner's listings |
| `GET` | `/api/roofs/{id}` | Single listing |
| `POST` | `/api/roofs/add` | Submit a rooftop |
| `PATCH` | `/api/roofs/{id}/status` | Admin approve / reject |
| `POST` | `/api/lease-requests` | Send a lease request (seeker) |
| `GET` | `/api/lease-requests/mine` | My sent requests |
| `GET` | `/api/lease-requests` | Incoming requests (owner) |
| `PATCH` | `/api/lease-requests/{id}` | Accept / reject |
| `GET` | `/api/zones/scanned` | Scanned grid zones |
| `POST` | `/api/ai/ask` | Gemini assistant |
| `GET` | `/api/admin/stats` | Admin counters |
| `GET` | `/api/admin/roofs` | Admin verification queue |
| `GET` | `/api/roofs/media-config` | Upload config (Cloudinary preset + limits) |
| `POST` | `/api/roofs/{id}/media` | Attach an uploaded photo / video |
| `DELETE` | `/api/roofs/{id}/media/{mediaId}` | Remove media |
| `PATCH` | `/api/roofs/{id}/verify` / `/reject` | Admin verification override |
| `GET` | `/api/lease-requests/{id}/agreement` | Agreement for an accepted lease |
| `GET` | `/api/lease-requests/{id}/rent` | Rent ledger + summary |
| `POST` | `/api/lease-requests/{id}/rent/schedule` | Create the monthly schedule |
| `PATCH` | `/api/lease-requests/{id}/rent/{entryId}` | Mark a month paid / due |
| `GET` | `/api/auth/capabilities` | Which auth features the server has on |
| `POST` | `/api/auth/forgot-password` | Send a reset link |
| `POST` | `/api/auth/reset-password` | Set a new password from the token |
| `POST` | `/api/auth/change-password` | Change password while signed in |
| `POST` | `/api/auth/upi-id` | Save the owner's payout UPI ID |
| `GET` | `/api/ai/status` | Which AI provider is live |
| `GET` | `/api/admin/users` | Every account |
| `GET` | `/api/admin/leases` | Every lease request |
| `DELETE` | `/api/admin/roofs/{id}` | Admin delete a listing |

---

## Tech stack

| Layer | Choice |
|---|---|
| Language | Kotlin 1.9.24 |
| UI | Jetpack Compose, Material 3 |
| State | `ViewModel` + `StateFlow` |
| Networking | Retrofit 2.11 + OkHttp 3 (4.12) + Gson |
| Async | Kotlin coroutines |
| Maps | osmdroid 6.1.18 (ArcGIS World Imagery, CARTO Dark) |
| Images | Coil 2.7 (photo / video thumbnails) |
| Media upload | Cloudinary unsigned upload (direct from device) |
| Storage | `SharedPreferences` (JWT + profile) |
| PDF | `android.graphics.pdf.PdfDocument` + `FileProvider` |
| Type | Space Grotesk (display) + Inter (body), bundled |

No third-party UI kit, no WebView, no analytics SDK.

---

## Getting started

### Requirements

- Android Studio (Koala or newer) **or** JDK 17 + Android SDK 34 + Gradle 8.7
- An Android device or emulator running **Android 8.0 (API 26)** or newer
- Internet access (the app talks to a hosted backend)

### Option A — Android Studio

1. **File → Open** and select the repository root (the folder containing `settings.gradle.kts`).
2. Let Gradle sync. Android Studio will generate the Gradle wrapper automatically.
3. Create `local.properties` in the repo root with your SDK path:
   ```properties
   sdk.dir=/path/to/Android/Sdk
   ```
4. Select the `app` configuration and press **Run**.

### Option B — Command line

```bash
# from the repository root
echo "sdk.dir=$ANDROID_HOME" > local.properties

gradle assembleDebug          # build the APK
gradle installDebug           # install on a connected device
```

The debug APK lands at:

```
app/build/outputs/apk/debug/app-debug.apk
```

> The Gradle wrapper is generated on first sync in Android Studio. If you build from the
> command line, use a local Gradle 8.7 installation or run `gradle wrapper` once.

### Installing the APK on a phone

1. Uninstall any previously installed VyomAcre build (the debug signing key changes between
   local builds, so Android will refuse to update over a differently-signed copy).
2. Copy `app-debug.apk` to the device and open it.
3. Allow "install unknown apps" for the file manager / browser you opened it from.

---

## Backend configuration

The API base URL is a single constant in
[`data/Api.kt`](app/src/main/java/com/devdoots/vyomacre/data/Api.kt):

```kotlin
object ApiClient {
    const val BASE_URL = "https://devdoots-vyomacre-y0gr.onrender.com/"
}
```

Point it at your own backend deployment to run against a local or staging server
(e.g. `http://10.0.2.2:8000/` from the Android emulator, which maps to the host machine).

Two HTTP clients are configured:

| Client | Connect | Read | Used for |
|---|---|---|---|
| `api()` | 30 s | 60 s | normal REST calls |
| `ai()` | 30 s | 240 s | `/api/ai/ask` — Gemini + cold-start headroom |

The AI request sends `context = "landing"`, the same cache namespace the web client uses,
so repeated questions are served from the backend's 5-minute answer cache.

---

## Permissions

| Permission | Why |
|---|---|
| `INTERNET` | All API and map tile traffic |
| `ACCESS_NETWORK_STATE` | Connection checks |
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | "Use my current location" on the Add-rooftop form and locate-me on the map. Requested at runtime, never in the background. |

---

## Project structure

```
.
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/devdoots/vyomacre/
│       │   ├── MainActivity.kt            # Compose entry point
│       │   ├── VyomAcreApp.kt             # Application: API init + osmdroid config
│       │   ├── data/
│       │   │   ├── Api.kt                 # DTOs, Retrofit service, session store, clients
│       │   │   └── MediaUploader.kt       # Cloudinary upload (photo / video)
│       │   ├── vm/
│       │   │   └── MainViewModel.kt       # Auth, listings, leases, admin, AI state
│       │   └── ui/
│       │       ├── App.kt                 # Root navigation + bottom dock
│       │       ├── Components.kt          # Shared cards, badges, logo, version tag
│       │       ├── theme/Theme.kt         # Palette + typography
│       │       └── screens/
│       │           ├── Onboarding.kt      # First-run explainer
│       │           ├── AuthScreen.kt      # Sign in / sign up
│       │           ├── HomeExplore.kt     # Home, Explore, listing detail
│       │           ├── MapScreen.kt       # Native map + filters + controls
│       │           ├── AiProfile.kt       # VyomAI chat, Profile
│       │           ├── RoleScreens.kt     # Owner / seeker / admin screens
│       │           ├── HelpAbout.kt       # Help centre, About, roadmap
│       │           ├── MediaScreen.kt     # Photos & video for a listing
│       │           └── Extras.kt          # Agreement + PDF, rent ledger, settings, forgot password, privacy
│       └── res/
│           ├── font/                      # Space Grotesk + Inter
│           ├── mipmap-*/                  # Launcher icons
│           ├── values/                    # Theme + strings
│           └── xml/file_paths.xml         # FileProvider paths for PDF sharing
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── CHANGELOG.md
└── README.md
```

---

## Release history

See [CHANGELOG.md](CHANGELOG.md) for the full log. Summary:

| Version | Highlights |
|---|---|
| **5.0** | Photos & video (Cloudinary), agreement + rent ledger from the API, lease terms on accept, settings (password, UPI), forgot/reset password, privacy consent, admin users & leases, provider-agnostic AI |
| 4.0 | Glass/animated bottom dock, AI cache sharing + retry + elapsed timer, full map controls (zoom, locate, satellite/dark, on-map filters), PDF digital agreements, roadmap section |
| 3.0 | Onboarding screen, Help centre, About, bundled Space Grotesk + Inter, "thinking" indicator, v-badge in-app |
| 2.1 | Redesigned native UI, help/onboarding content, AI timeout handling |
| 2.0 | First native Kotlin + Compose client (auth, listings, map, AI, role dashboards) |

---

## Known limitations

- **Free hosting cold start.** The backend runs on Render's free tier, so the first request
  after idle can take 30–60 seconds. The UI shows loading states and retries accordingly.
- **AI rate limits.** Gemini's free tier allows a small number of requests per minute. The
  app shares the backend's answer cache and retries once, but heavy use can still be throttled.
- **Debug signing.** Builds are signed with the local debug keystore, so they are not
  Play-Store distributable and each machine produces a different signature.
- **Automatic payouts** are not implemented — the rent ledger and a UPI pay link exist, but money
  still moves through the owner's own UPI app.
- **Google sign-in** exists on the web only; the app uses email + password.
- **Plots & farmland** are not supported by the backend schema yet; rooftops only.

---

## Roadmap

Taken from the VyomAcre website's roadmap:

| Item | Status |
|---|---|
| Satellite verification | ✅ Live (backend) |
| Lease marketplace | ✅ Live (backend + app) |
| AI assistant | ✅ Live (backend + app) |
| Digital agreements | ✅ Live (API + on-device PDF) |
| Rent ledger & UPI pay link | ✅ Live (API + app) |
| Photos & video on listings | ✅ Live (Cloudinary + app) |
| Account recovery & verification | ✅ Live (forgot / reset password) |
| Beyond rooftops — plots & farmland | ⏳ Needs backend schema |
| Payments & payouts | 🟡 Rent ledger + UPI pay link live; automatic payouts still need a gateway |

---

## Team

**Team Devdoots**

| Member | Responsibility |
|---|---|
| Divyansh | TPM & Backend |
| Balram | Geospatial Engine |
| Aryan | Frontend UI/UX |
| Ritesh | Map Dashboard |
| Harsh | Scrum Master & QA |
| Khushi | Cloud & Resource Management |

---

## Credits & licensing

- **Space Grotesk** and **Inter** are bundled under the SIL Open Font License 1.1
  (via Google Fonts).
- Map tiles: **Esri World Imagery** (ArcGIS) and **CARTO** basemaps.
- Application code © Team Devdoots. A license will be added as the project progresses —
  see the main repo's licensing note.
