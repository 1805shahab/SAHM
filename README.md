# SAHM

**Invest in the PSX, together.**

SAHM is a native Android portfolio and social-investing project for the Pakistan
Stock Exchange. It combines a dark XML interface with Kotlin navigation, a
PHP/MySQL backend, delayed market data and Firebase Cloud Messaging.

## Quick links

- [Features](#features)
- [Project structure](#project-structure)
- [Run locally](#run-locally)
- [PHP backend and API reference](backend/README.md)
- [Course concepts](docs/COURSE_CONCEPTS.md)
- [Troubleshooting](docs/TROUBLESHOOTING.md)
- [Firebase setup checklist](docs/FIREBASE_SETUP.md)
- [Database upgrades](docs/DATABASE_UPGRADES.md)
- [Manual testing checklist](docs/MANUAL_TESTING.md)
- [Contributing](CONTRIBUTING.md)

## Features

| Area | What it includes |
| --- | --- |
| Accounts | Email/password registration and login, PHP sessions, editable profiles and Base64 profile-photo upload |
| Markets | Eight tracked PSX stocks, sector/sort controls, stock search and watchlists |
| Price history | Daily candlesticks, 1M/3M/1Y periods, selected-session OHLC details and cached history |
| Portfolio | Recorded buys/sells, weighted-average cost, realized/unrealized returns and transaction history |
| Community | Investor discovery, follows, theses, comments, likes and published trade ideas |
| Offline support | SQLite stock/watchlist snapshots, text drafts and manually synced pending trades |
| Notifications | In-app activity updates and opt-in FCM push notifications |
| Privacy | Position visibility controls and server-side ownership checks |

The UI uses **LinearLayout, RelativeLayout and RecyclerView**. Screens are defined
in **app/src/main/res/layout**; navigation uses Activities and Intents. The stock
chart is built from XML candle rows in a horizontal RecyclerView.

## Technology

| Android | Server |
| --- | --- |
| Kotlin and XML Views | PHP 8.2 with procedural mysqli |
| Volley HTTP requests | MySQL / MariaDB |
| SQLite and SharedPreferences | JSON REST-style endpoints |
| Firebase Messaging SDK | FCM HTTP v1 delivery worker |

## Project structure

    SAHM/
    ├── app/src/main/
    │   ├── java/com/example/sahm/
    │   │   ├── MainActivity.kt
    │   │   ├── ApiClient.kt
    │   │   ├── SahmDatabaseHelper.kt
    │   │   ├── ScreenNavigator.kt
    │   │   ├── SahmMessagingService.kt
    │   │   └── ...              # All 44 app Kotlin files in this single folder
    │   └── res/                 # XML layouts, icons, shapes, colours and theme
    ├── backend/
    │   ├── auth/                # Registration, login, logout and password changes
    │   ├── common/              # Database, validation, sessions and FCM helpers
    │   ├── schema.sql           # Fresh database schema
    │   ├── seed.sql             # Initial tracked stocks
    │   ├── migrate_*.php        # Additive upgrades for existing databases
    │   └── push_worker.php      # Queued FCM delivery
    ├── docs/COURSE_CONCEPTS.md
    └── gradle/                  # Gradle wrapper and version catalogue

All **44 application Kotlin files** are directly in **com.example.sahm**, with
no feature subfolders. Each class remains in its own file. Android test and unit
test files stay in their separate source sets.

## Run locally

### 1. Prepare the tools

- Android Studio with **JDK 21** selected as the Gradle JDK.
- Android SDK **37** and the project's Gradle wrapper (**9.5.0**).
- An Android device/emulator running API **24 or later**.
- XAMPP with Apache, PHP and MySQL/MariaDB. PHP needs mysqli, curl and openssl.
- A Firebase project with an Android app registered as **com.example.sahm**.

### 2. Start the PHP backend

1. Start **Apache** and **MySQL** in XAMPP.
2. Copy the complete **backend** folder to **C:\xampp\htdocs\sahm_api**.
3. Import **backend/schema.sql**, then **backend/seed.sql** in phpMyAdmin.
4. Open [the API health endpoint](http://localhost/sahm_api/health.php).

A healthy server returns:

    {"success":1,"msg":"SAHM PHP/MySQL API is ready.","data":[]}

The default database is **sahm** on **127.0.0.1:3306**, using the standard local
XAMPP root account with an empty password. Environment variables can override
this configuration. See [backend setup and API reference](backend/README.md).

**Upgrading an existing database:** run the additive migrations in the backend
guide. CREATE TABLE IF NOT EXISTS does not add new columns to existing tables.

### 3. Configure Firebase and build Android

1. Clone this repository and open its root folder in Android Studio.
2. Download your Android app's **google-services.json** from Firebase and put it in
   **app/google-services.json**. This local configuration is ignored by Git.
   The example file shows its expected structure.
3. Select JDK 21, install the required SDK, and sync Gradle.
4. Run the app configuration, or build a debug APK:

       .\gradlew.bat :app:assembleDebug

   macOS/Linux:

       ./gradlew :app:assembleDebug

### 4. Connect the app to the API

| Device | API base URL |
| --- | --- |
| Standard Android emulator | http://10.0.2.2/sahm_api/ |
| Physical phone | http://PC-LAN-IP/sahm_api/ |
| Apache on another port | http://HOST:PORT/sahm_api/ |

Set the URL through **Connection settings** on Login or Settings. A physical phone
must be able to reach the PC over the same local network. Allow local-network
access when Android requests it. The debug build permits local HTTP; release
builds require an HTTPS API.

### 5. Enable push notifications

1. Download a Firebase service-account JSON file and keep it **outside htdocs
   and outside the Android project**.
2. Set **SAHM_FIREBASE_CREDENTIALS** to its absolute path, or copy
   **backend/fcm.local.example.php** to **backend/fcm.local.php** and edit the path.
3. Keep the worker running alongside XAMPP:

       C:\xampp\php\php.exe C:\xampp\htdocs\sahm_api\push_worker.php --loop

   Windows shortcut: run **Start-Push-Worker.cmd** from the deployed backend folder.
4. Sign in, enable **Settings → Push notifications**, and accept Android's
   notification permission prompt.

Activity notifications are queued for registered devices. The worker sends them
through FCM HTTP v1, retries transient failures and removes unregistered tokens.
Sign-out removes this installation's registration. Restart the worker after
restarting the PC or stopping the server.

For a file-by-file setup and delivery check, use the
[Firebase configuration checklist](docs/FIREBASE_SETUP.md).

## Market data

Quotes and daily history come from [PSX Lens](https://psxlens.com/developers).
Public market endpoints currently work without a key; an optional provider key
can be configured on the PHP server using **PSX_LENS_API_KEY**.

Data is **delayed and session-based**. History is unadjusted and may contain gaps.
The app displays dates, attribution and saved/offline status. Initial seed prices
are marked as samples until provider data is available.

**Data by PSX Lens (psxlens.com).**

## Implementation scope

- Trades record an educational portfolio; broker order execution is outside scope.
- SMS verification, subscriptions/billing and thesis-image attachments remain
  prototype or unimplemented flows.
- Watchlist writes require the server. Pending trades sync when the user taps Sync.
- FCM is the explicitly added SDK feature beyond the original lecture topics.
  [Course concepts and constraints](docs/COURSE_CONCEPTS.md) explain the mapping.

## Validation

The Android debug app and instrumented test APK compile. Backend validation covers
authentication, ownership/privacy, duplicate trades, portfolio calculations,
profile photos, history/cache failures and push registration/queue behaviour.
Firebase OAuth and a validate-only HTTP v1 request were verified.

The current UI revision and actual OS push delivery still require a device run.
Private credentials, local database contents, APKs and generated build files are
excluded from the repository.
