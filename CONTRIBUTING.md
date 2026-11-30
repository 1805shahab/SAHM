# Contributing to SAHM

Keep changes focused and easy to review. Follow the current project structure
and explain the user-visible result in the commit or pull request.

## Source organization

- Keep app Kotlin classes directly in **app/src/main/java/com/example/sahm**,
  using the single **com.example.sahm** package.
- Keep each class in its own file. Do not recreate feature subfolders.
- Define screens and reusable rows in **app/src/main/res/layout**.
- Use the project's existing LinearLayout, RelativeLayout and RecyclerView patterns.
- Keep PHP endpoint and helper files under **backend**.
- Use four-space indentation and preserve existing code style.

The app uses XML Views and basic Activity/Intent navigation. Follow the
[course constraints](docs/COURSE_CONCEPTS.md) when considering another dependency.

## Local configuration

Use your own Firebase Android configuration and private server credentials as
described in [the README](README.md#run-locally). Keep ignored local configuration,
service-account JSON files, signing keys, database contents and generated build
output out of commits.

Use **backend/fcm.local.example.php** and **app/google-services.json.example**
as documentation examples. Do not replace their placeholders with real keys.

## Verification

Choose checks relevant to the change.

For Kotlin or XML changes, compile the Android app:

    .\gradlew.bat :app:assembleDebug

For changes affecting Android tests, compile those sources too:

    .\gradlew.bat :app:assembleDebugAndroidTest

For PHP changes, check syntax from PowerShell:

    Get-ChildItem .\backend -Recurse -Filter *.php |
        ForEach-Object { & "C:\xampp\php\php.exe" -l $_.FullName }

Exercise changed behaviour with test accounts and an isolated database where
possible. Depending on the change, check the affected flow: account/profile,
watchlist/history, trade calculation or sync, thesis ownership, or notification
registration and delivery.

For UI changes, check the affected screens with the keyboard open and confirm
that complete buttons can scroll into view above navigation and system bars.

## Commit and review notes

Use a short title describing the result. Include the relevant validation and any
remaining limitation. Keep separate fixes in separate commits when each one can
be understood on its own. Update setup or API documentation alongside changes
that affect how the project runs.
