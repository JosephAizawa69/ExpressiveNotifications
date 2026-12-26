# Expressive Notifications

A clean, privacy-first Android app that records notification history **only for the apps you manually select**, with automatic stacked conversation threads and a Liquid Glass UI.

## Features
- **Manual app selection** — Starts with 0 apps selected. Toggle any installed app on or off from **Apps** (with search, Selected filter, and System apps toggle).
- **Automatic stackable threads** — Messages from the same person, group, or channel automatically stack into a layered Liquid Glass card. Tap any card to view the full thread; **press & hold** any message to copy it (with haptic feedback).
- **People, Groups, Channels & Other** — Automatically classifies incoming notifications and keeps all four types enabled by default, with clean switches under **Settings → Notification Types** and quick filter chips on **History**.
- **Unlimited local storage** — Saves all received notifications locally in SQLite with no limits or auto-deletion until you manually delete a message, stack, app, or all history.
- **Theme menu (`Settings → Theme`)**:
  - **Light Liquid Glass** — bright blue & white optical glass with subtle diagonal fabric sheen.
  - **Dark Liquid Glass** — deep night-navy backdrop with glowing sapphire orbs and smoked translucent glass cards.
  - **AMOLED Black** — true `#000000` background with crisp smoked glass surfaces for OLED displays.
  - **System** — follows your device's light/dark mode.
- **Readability menu (`Settings → Readability`)** — Text Size (`Normal`, `Large`, `Extra Large`), High Contrast, Bold Text, Reduce Transparency, and Reduce Motion.
- **Broad compatibility** — Android 7.0+ (API 24–35), phones/foldables/tablets, listener auto-rebind, battery optimization shortcut, Android 13+ restricted settings tip, and highest supported display refresh rate.
- **No Internet Access. Built For Privacy** — Zero `INTERNET` permission and zero Google Play Services dependency.

## Google Play Store Notes
- **Privacy Policy URL (GitHub Pages):** `https://josephaizawa69.github.io/ExpressiveNotifications/privacy.html` (source in [`docs/privacy.html`](docs/privacy.html)).
- Run `gradle bundleRelease` to generate the unsigned Android App Bundle at `app/build/outputs/bundle/release/app-release.aab`, then sign with your own upload keystore in Android Studio or `jarsigner`/`apksigner`.
- In Play Console, complete the **Data Safety** form (no data collected, no data shared), provide the **Privacy Policy URL** above, and submit the **`QUERY_ALL_PACKAGES`** declaration explaining that users manually choose any installed app to record notifications from.

## Credits
Made by **Joseph Aizawa**
- GitHub: [JosephAizawa69](https://github.com/JosephAizawa69)
- Telegram: [@josephaizawa](https://t.me/josephaizawa)

## Build
```bash
gradle testDebugUnitTest assembleDebug bundleRelease
```
