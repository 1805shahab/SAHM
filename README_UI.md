# SAHM static Android UI

All 24 supplied screens are in `app/src/main/res/layout/screen_*.xml`.
`activity_main.xml` contains the shared RecyclerView and five-tab bottom bar.
Only LinearLayout, RelativeLayout, and RecyclerView containers are used.
Text, shapes, icons, and static chart illustrations are Android XML resources.
There is no Compose, ConstraintLayout, FrameLayout, WebView, backend, trading,
authentication, persistence, permissions, camera, upload, or real notification logic.

`MainActivity.kt` only inflates a selected XML screen and handles explicit Intents.
Clickable XML views use `android:tag` for the destination. Android Back returns
to the previous Activity. RecyclerView lets longer static layouts scroll.
Form fields are static TextViews, and their displayed values do not change.
Buttons such as Save/Post/Publish only navigate; they do not save or publish.

## Run
Open the SAHM project in Android Studio, sync Gradle, and run app.
Tap the splash screen to enter onboarding. Continue through signup/login,
verification and profile setup to Home. Bottom icons open Home, Markets, Feed,
Discover and My Profile. Rows open their static detail screen.

## Secondary screen paths
- Markets or Discover search bar -> Search -> Stock or Thesis
- Stock star/Watchlist button -> offline Watchlist
- Home Call a trade -> Call form -> Feed
- Home/My Profile Record a trade -> Record form -> My Profile
- Feed New thesis -> New thesis -> Feed
- Bell -> Notifications -> Settings
- Discover See all -> Leaderboard; investor rows -> Investor Profile
- My Profile Edit profile -> Edit Profile; gear -> Settings
- Settings Push notifications -> simulated lock-screen notification preview
- Settings Log out -> Welcome

## Scope and reference
Recreated from the eight supplied screenshots, including all 24 named screens.
Charts are static XML illustrations. The phone lock-screen preview is inside the
app; it does not change the actual device lock screen. Camera/Gallery and other
business controls are decorative. No network permission is requested.

The existing Gradle daemon requirement was changed from JDK 25 to JDK 21,
which is already installed on this machine. Existing SDK and AGP versions remain.
