# SAHM PHP/MySQL backend

Procedural PHP endpoints serve the Android app through form-encoded requests and
JSON responses. Authentication uses the **SAHMSESSID** PHP session cookie.

## Installation

1. Start Apache and MySQL in XAMPP.
2. Copy this folder to **C:\xampp\htdocs\sahm_api**.
3. For a new installation, import **schema.sql** followed by **seed.sql**.
4. Check http://localhost/sahm_api/health.php.

No accounts or passwords are seeded. Register through the app.

### Existing installations

Run these from the deployed backend directory:

    C:\xampp\php\php.exe migrate_market.php
    C:\xampp\php\php.exe migrate_profile_photo.php
    C:\xampp\php\php.exe migrate_modern.php

Migrations add fields/tables without dropping existing accounts, trades or profiles.
See the [existing-database upgrade checklist](../docs/DATABASE_UPGRADES.md) for
preparation and post-upgrade checks.

## Configuration

Configure Apache's environment for HTTP endpoints and the worker's environment
for CLI delivery. The PHP configuration files read these variables directly.

| Variable | Default / purpose |
| --- | --- |
| SAHM_DB_HOST | 127.0.0.1 |
| SAHM_DB_PORT | 3306 |
| SAHM_DB_NAME | sahm |
| SAHM_DB_USER | root |
| SAHM_DB_PASSWORD | Empty local XAMPP password |
| SAHM_MARKET_SYNC | Set to 0 to disable provider refresh |
| SAHM_MARKET_BASE_URL | https://api.psxlens.com |
| PSX_LENS_API_KEY | Optional server-side market API key |
| SAHM_FIREBASE_CREDENTIALS | Path to a private Firebase service-account JSON file |

For a local FCM path override, copy **fcm.local.example.php** to **fcm.local.php**
and edit the path. The local override is ignored by Git. Service-account JSON
files belong outside the public web directory and outside the Android app.

## API reference

Except health and account registration/login, endpoints require a session.
GET requests use query parameters; POST/PUT/DELETE requests use
application/x-www-form-urlencoded bodies. Responses contain success, msg and data.

| Endpoint | Methods | Purpose / principal fields |
| --- | --- | --- |
| health.php | GET | API/database readiness |
| auth/register.php | POST | full_name, email, password |
| auth/login.php | POST | email, password; returns user/session ID |
| auth/logout.php | POST | Ends session; optional installation_id removes device binding |
| auth/password.php | PUT | old_password, new_password |
| profile.php | GET, PUT | Optional read id; update own name, handle, bio, city and investing style |
| profile_photo.php | GET, POST, DELETE | Optional read id; upload own image_base64 JPEG or remove it |
| stocks.php | GET | symbol, q, sector, sort |
| history.php | GET | symbol, period=1M/3M/1Y |
| watchlist.php | GET, POST, DELETE | Own watchlist; symbol to add/remove |
| portfolio.php | GET | Optional investor id, subject to visibility |
| trades.php | GET, POST | client_id, symbol, side, quantity, price, fees, trade_date |
| investors.php | GET | Optional q; follower-based discovery |
| follows.php | POST, DELETE | Investor id |
| theses.php | GET, POST, PUT, DELETE | Read/search; owner-only updates/deletion |
| comments.php | GET, POST | thesis_id, body on writes |
| likes.php | POST, DELETE | thesis_id |
| calls.php | GET, POST | Stock, entry, target, stop loss and visibility |
| notifications.php | GET, PUT | Own notifications; mark read |
| settings.php | GET, PUT | Visibility, activity alerts and optional push_enabled |
| push_devices.php | POST, DELETE | installation_id; POST also accepts token |

## Stock history

PHP requests up to 250 daily bars per symbol and caches validated OHLC data for
five minutes. Failed refreshes fall back to cached history. Unknown high/low
values are flagged; unknown volume stays null. The Android client also caches
successful responses. Data is delayed, unadjusted and may contain gaps.

## Profile photos

Android selects an image with an Intent, corrects its orientation, centre-crops
and resizes it to at most 512 × 512, JPEG-compresses it and posts Base64 with
Volley. PHP checks the encoding, JPEG type, dimensions and 256 KB size limit.
Photos are stored in profile_photos; writes affect only the signed-in user.

## Push worker

    C:\xampp\php\php.exe push_worker.php --loop

The worker obtains a short-lived OAuth token using the service account and sends
queued data messages through FCM HTTP v1. A MySQL lock prevents concurrent workers
for the database. It retries transient errors up to five attempts and removes
tokens reported as unregistered.

The push_outbox state is pending, sent, cancelled or failed. Its last_error column
contains a non-secret error status. A successful FCM response means Google
accepted the message; delivery also depends on device connectivity and permission.

## Troubleshooting

| Symptom | Check |
| --- | --- |
| Cannot connect | Apache/MySQL, health endpoint, API URL, LAN reachability and Android local-network permission |
| PHP returns HTML | PHP logs, extensions and database configuration |
| No chart | Provider availability, cached history and a valid tracked symbol |
| Push registration fails | Android Firebase config, internet and notification permission |
| Push never arrives | Running worker, matching Firebase project, registered device, preferences and queue state |
| PHP changes have no effect | Copy edited files into the deployed XAMPP folder |
