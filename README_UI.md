# Android UI

SAHM uses Kotlin with XML Views. Its dark theme and rounded controls are shared
across the screen layouts in app/src/main/res/layout.

All 44 application Kotlin files are together in app/src/main/java/com/example/sahm,
using the single package com.example.sahm. There are no feature subfolders.

- Containers: LinearLayout, RelativeLayout and RecyclerView.
- Navigation: Activities and explicit Intents.
- Lists: RecyclerView adapters with XML rows.
- Stock history: XML candle rows driven by real daily prices.
- Bottom navigation sits below the weighted page viewport; system-bar and
  keyboard insets are handled separately.

See [README.md](README.md) to run the app and
[course concepts](docs/COURSE_CONCEPTS.md) for implementation details.
