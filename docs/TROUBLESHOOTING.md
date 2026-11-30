# Setup troubleshooting

Start with the failing layer: Android build, local API, database, market provider
or Firebase. This guide covers the existing setup without changing app code.

## Android Studio cannot build

- Select a full JDK 21 installation in Android Studio's Gradle settings.
- Install Android SDK 37 and sync the project.
- Put the real Firebase Android configuration at **app/google-services.json**.
  The example file documents the structure; it is not a working Firebase config.
- If a terminal uses an older Java installation, reopen it after updating JAVA_HOME.
  A full JDK should include both javac and jlink.

From the project root, check the wrapper and build:

    .\gradlew.bat --version
    .\gradlew.bat :app:assembleDebug

## The app cannot reach the PHP server

1. Start Apache and MySQL in XAMPP.
2. Open http://localhost/sahm_api/health.php on the PC.
3. Confirm that the API files are inside **C:\xampp\htdocs\sahm_api**.
4. In the app's Connection settings, use the address appropriate to the device.

| Device | Example |
| --- | --- |
| Standard Android emulator | http://10.0.2.2/sahm_api/ |
| Physical phone on the same LAN | http://PC-LAN-IP/sahm_api/ |
| Apache using port 8080 | http://PC-LAN-IP:8080/sahm_api/ |

A phone's localhost address refers to the phone. Use the PC's reachable LAN
address, include Apache's port when needed, and allow local-network access when
Android requests it. Check that the PC firewall permits Apache on the intended
network. The debug app permits local HTTP; a release API requires HTTPS.

## PHP reports a missing table or column

Importing schema.sql creates missing tables but does not add new columns to an
existing table. Run the additive migrations from the deployed backend directory:

    C:\xampp\php\php.exe migrate_market.php
    C:\xampp\php\php.exe migrate_profile_photo.php
    C:\xampp\php\php.exe migrate_modern.php

Also check database environment variables against the configuration table in
[the backend guide](../backend/README.md#configuration).

## A stock chart is empty or shows saved data

- Confirm the PHP server can reach the market provider.
- Open a supported stock and allow the first history request to complete.
- Check the displayed dates and saved-history label.
- A cached response can remain available during a provider outage. A fresh
  installation may have no history to fall back to.

Charts use delayed daily sessions and may have gaps. Missing history is not
replaced with invented price bars.

## Push notifications do not arrive

1. Confirm the Android configuration and server service account belong to the
   same Firebase project.
2. Sign in, enable Push notifications in Settings, and allow Android's permission.
3. Keep XAMPP and **push_worker.php --loop** running.
4. Confirm the device has internet access as well as access to the PHP API.
5. Inspect the worker output and the **push_outbox** table in phpMyAdmin.

| Queue state | Meaning |
| --- | --- |
| pending | Waiting for an attempt or retry |
| sent | FCM accepted the message; device display still depends on connectivity and permissions |
| cancelled | The installation or account preferences no longer permit delivery |
| failed | Delivery exhausted retries or received a permanent error |

The **last_error** column contains a non-secret error status. A validate-only
FCM request checks authorization and message validity without delivering an alert.
Keep service-account keys outside the public web folder.

## A recorded trade is still pending

Pending trades are stored on the device until the user taps **Sync pending
trades**. Check the connection and read any server validation error. A rejected
trade is not included in the server portfolio until it is accepted.

## Reporting a reproducible problem

Include the screen, exact steps, visible error, Android version and whether the
API health check succeeds. Remove passwords, session cookies, device tokens and
private keys from logs or screenshots before sharing them.
