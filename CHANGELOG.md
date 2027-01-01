# Changelog

All notable changes to the VyomAcre Android app are recorded here.
Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/); versions use
`MAJOR.MINOR` to match `versionName` in `app/build.gradle.kts`.

---

## [5.0] — versionCode 6

Synced with the updated VyomAcre web repo (photos + video, agreement, rent ledger,
account recovery, privacy consent, admin users & leases, provider-agnostic AI).

### Added
- **Photos & video on listings** — owners pick images/video from the phone; the app uploads
  them straight to Cloudinary with the unsigned preset from `GET /api/roofs/media-config`
  and attaches the URL via `POST /api/roofs/{id}/media`. Min/max limits come from the same
  call. The listing detail screen shows the gallery (Coil).
- **Agreement screen from the API** — `GET /api/lease-requests/{id}/agreement` renders
  parties, property, terms and status; the PDF is generated from that record.
- **Rent ledger** — month-by-month list with paid/due summary, "create schedule" for owners,
  mark a month paid or due, and a one-tap UPI pay link with the owner's UPI ID.
- **Lease terms on accept** — owner sets monthly rent, lease length and start date in the
  accept dialog.
- **Settings** — change password and save the payout UPI ID.
- **Forgot / reset password** — request a reset link and set a new password with the token.
- **Privacy policy + consent checkbox** on sign-up (matches the backend `consent` field).
- **Admin: accounts and all lease requests** lists, alongside the verification queue.
- **AI status** — subtitle is now provider-agnostic ("ask in any language").

### Changed
- Lease accept/reject now sends the optional term fields (`monthly_rent`, `lease_months`,
  `start_date`).
- Listing detail shows the admin-measured area and who verified it.

### Removed
- The old local-only "draft agreement" screen — replaced by the API-backed agreement.

---

## [4.0] — versionCode 5

### Added
- **Digital agreements** — generate a PDF draft lease agreement on-device from any lease
  request and share it via the Android share sheet (`PdfDocument` + `FileProvider`).
  Reachable from the owner inbox and from "My lease requests".
- **Map controls** — zoom in / zoom out, locate-me (runtime permission), and a
  satellite ⇄ dark layer toggle (ArcGIS World Imagery / CARTO Dark).
- **On-map filters** — roof type chips, minimum-area slider, reset, and "fit to my location",
  with a live rooftop count and filter-active indicator.
- **Roadmap section** in About, mirroring the website's roadmap with per-item status.
- **Forgot password?** entry point on the sign-in screen (explains the backend dependency).

### Changed
- **AI reliability.** `/api/ai/ask` now sends `context = "landing"` — the same cache
  namespace the web client uses — so the app shares the backend's 5-minute Gemini answer
  cache instead of always paying a live round trip.
- AI read timeout raised to **240 s**, with a single automatic retry.
- The "thinking" bubble now shows an **elapsed-seconds counter**.
- AI header subtitle changed from "Hindi & English" to **"ask in any language"**; suggestion
  chips now include Hindi (Devanagari) and English examples.
- Bottom dock restyled as a translucent frosted-glass pill with a green hairline highlight,
  animated colour transitions, spring icon scaling and lift.

---

## [3.0] — versionCode 4

### Added
- **Onboarding screen** before sign-in: what VyomAcre is, owner vs. business value,
  and a four-step "How it works".
- **Help centre** with expandable FAQs (ported from the web Help page) and quick actions.
- **About** screen: the problem, live features, team and tech stack.
- In-app **version badge** so a build can be identified on the device.
- Animated "VyomAI is thinking…" indicator and a Retry button on failed AI calls.

### Changed
- Bundled **Space Grotesk** and **Inter**; typography and palette aligned with the web app
  (`#00E585` / `#050A08` / `#F4F8F5` / `#93A096`).
- Dock redesigned to echo the web navbar (rounded pill, green capsule for the active item).
- Friendly timeout / network error messages instead of raw exception text.

---

## [2.1] — versionCode 3

### Changed
- Complete visual pass: hero panels, rounded cards, status pills, consistent spacing.
- AI calls given a longer read window plus a visible loading state.

### Fixed
- Empty AI answers now surface a clear message instead of a blank bubble.

---

## [2.0] — versionCode 2

### Added
- First native Android client (Kotlin + Jetpack Compose) — replaces the earlier WebView
  wrapper experiment.
- Authentication (sign up / sign in, owner and business roles, JWT persisted locally).
- Home feed, Explore list with roof-type and minimum-area filters, listing detail.
- Native map (osmdroid) with rooftop markers and scanned-zone overlays.
- VyomAI chat screen.
- Role-aware screens: owner listings, add rooftop, lease inbox; business requests;
  admin stats and verification queue.

---

## Pre-2.0 (prototype)

- `VyomAcre-debug.apk` — demo build produced from an unrelated sample Android project;
  never part of this app.
- `VyomAcre-full-app.apk` — WebView wrapper around the React web app. Superseded by the
  native client in 2.0 and kept only as history.
