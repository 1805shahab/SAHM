# Firebase configuration checklist

SAHM uses two different Firebase JSON files. Keep their roles separate.

## Which file goes where?

| File | Where it is used | Location |
| --- | --- | --- |
| google-services.json | Android app configuration | app/google-services.json |
| Service-account JSON | PHP worker authorization for FCM HTTP v1 | A private directory outside htdocs and outside this repository |

Download both files from the same Firebase project. The Android app must be
registered with package name **com.example.sahm**.

The repository includes **app/google-services.json.example** and
**backend/fcm.local.example.php** as configuration examples.

## Android checklist

- [ ] Download the real Android configuration from the Firebase console.
- [ ] Save it with the exact name **app/google-services.json**.
- [ ] Sync Gradle and build the app.
- [ ] Sign in and confirm that the app can reach the PHP API.
- [ ] Enable **Settings → Push notifications**.
- [ ] Accept Android's notification permission prompt.

The Google Services Gradle plugin reads the Android configuration during the
build. The Firebase Messaging SDK obtains a device token, and SAHM registers
that token with the authenticated PHP API.

## PHP worker checklist

- [ ] Store the service-account file in a private directory.
- [ ] Set **SAHM_FIREBASE_CREDENTIALS** in the worker process environment, or copy
      **fcm.local.example.php** to **fcm.local.php** and set its private file path.
- [ ] Confirm that the worker connects to the same database as the API.
- [ ] Start Apache and MySQL, then run the worker.

Example from the deployed backend folder:

    C:\xampp\php\php.exe push_worker.php --loop

The worker's ready message confirms that it obtained Firebase authorization.
Check **push_outbox** for delivery attempts and non-secret error status values.

## Check actual delivery

Keep test account A signed in on one device with push enabled. Use test account B
on a second device or emulator to follow A or comment on A's thesis.

Press Home on device A to leave the app in the background. Trigger the event
from B, check for an Android notification on A, and tap it to open SAHM.

A successful validate-only request checks Firebase authorization and payload
validity. To verify delivery, also complete the device check above.

## When changing accounts or credentials

Signing out removes this installation's user binding and clears its displayed
alerts. After signing into another account, enable push for that account/device.

If the service-account path or file changes, restart the PHP worker so it uses
the updated credentials. Keep private keys and device tokens out of commits,
issue reports and screenshots.

See [the main setup guide](../README.md#5-enable-push-notifications) and
[notification troubleshooting](TROUBLESHOOTING.md#push-notifications-do-not-arrive).
