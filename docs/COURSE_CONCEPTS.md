# Course concepts and implementation boundaries

| Topic | Use in SAHM |
| --- | --- |
| Activities and Intents | Navigation, gallery selection and notification destinations |
| XML layouts | LinearLayout/RelativeLayout screens and reusable rows |
| Start activity for result | Profile-photo gallery selection |
| Runtime permissions | Local-network access and notification permission |
| RecyclerView | Stocks, investors, posts, comments, notifications and daily candles |
| SharedPreferences | Session/settings, API address and cached history |
| SQLite | Stock snapshots, drafts and pending trade requests |
| Volley / HTTP | Form-encoded requests and JSON responses |
| PHP APIs and MySQL | Accounts, privacy/ownership, CRUD and portfolio calculations |

Kotlin classes are separate files in the single com.example.sahm package.
PHP endpoints remain organized under backend. Both use four-space indentation. Layout XML is
stored under res/layout. No Compose, ConstraintLayout, FrameLayout, Space, WebView
or external chart library is used for screen UI.

Photo preparation uses Android Bitmap/EXIF helpers and Base64 for the requested
upload feature. Candles use arithmetic and RelativeLayout.LayoutParams.

FCM was explicitly added beyond the original lecture scope: the Firebase
Messaging SDK/service, notification channels, token registration, OAuth signing
and a PHP delivery worker. Password hashing, sessions, validation, transactions
and duplicate-write protection support the backend. These additions are not
claimed to appear verbatim in the supplied slides.
