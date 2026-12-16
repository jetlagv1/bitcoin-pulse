# Bitcoin Pulse — Build App test

Native Android Bitcoin dashboard and home-screen widget.

## Build the current source

Current version: **1.9.0**, versionCode **25**. Open this repository in Android Studio with Java 17 and Android SDK 36 installed, or configure your SDK path in a local `local.properties` and run:

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

On Windows, use `gradlew.bat`. Release bundles require your own upload key and the `PULSE_UPLOAD_*` environment variables described in [PLAY-STORE.md](PLAY-STORE.md). Signing keys, passwords, SDK paths, build caches, generated APK/AAB files, and private design context are excluded from Git. Store-asset export helpers in `tools/` are optional and are not needed to build the Android app.

## Optimized releases (1.8.2)

Release builds now enable R8 code optimization, shrinking, obfuscation and resource shrinking using the standard optimized Android rules and dependency consumer rules. No broad application keep rules or optimizer-disabling flags are added. Existing scheduled worker names remain stable for upgrades. The AAB includes the R8 mapping metadata for Play.

`tools/build-play-release.ps1` builds the upload-signed AAB and an optimized `localRelease` APK signed with the existing direct-install certificate. The latter updates APKs previously shared through Dropbox; both variants are non-debuggable and use the same optimization settings. Do not use an ordinary debug APK to assess release optimization. See VALIDATION.md for measured DEX size and testing limits. Play's own percentages must be checked on the new upload in App Bundle Explorer.

## Mini tap (1.8.1)

Tapping a mini tile swaps block height and BTC price in the primary slot, keeping the fee estimate and the instance's currency unchanged. If there is room for the secondary value, it swaps into that slot. The price can therefore be viewed even on the smallest tile. This works in Android and OWL 6.0; compact/network behavior and resizing are unchanged.

## Adaptive widgets (1.8.0)

Mini, compact and network are now starting sizes of the same adaptive behavior, in standard Android and Omalauncher. Resizing changes the content stage while retaining the same instance's currency, intervals, chart count, cloud and zoom. Compact adds information progressively; network appears at 250×320 dp. Mini settings are below compact settings in the app, and the Omalauncher section remains last. See [ADAPTIVE-WIDGETS.md](ADAPTIVE-WIDGETS.md).

The three OWL 5.0 imports share one canonical program. After editing bitcoin-pulse.owl, run python tools/sync-owl-variants.py. Replace previously imported OWL copies once; an APK update cannot replace Omalauncher's independent stored copy.

## Miniwidget (1.7.0)

A new 1×1 widget shows the full block height, next-block fee estimate in sat/vB and a compact BTC price when space permits. Add multiple instances from the app's Widgets tab or your launcher's widget picker; select EUR or USD independently for each in the app. The miniwidget uses the existing cache and background updater. See [MINIWIDGET.md](MINIWIDGET.md) for installation, resizing and currency settings. The same miniwidget is available for Omalauncher as an independent OWL 1.0 widget: choose its starting currency in the app and tap an imported tile to switch only that instance. The adaptive OWL 5.0 update described above supersedes the original fixed-size behavior. Feature and appearance changes must ship for both launcher implementations together; see AGENTS.md.

## Interface language (1.6.2)

The specifically marked network section now reads Netwerkactiviteit, Laatste blok, Blokleeftijd and Blokken. Other existing headings and labels remain as requested.

## Explanatory text (1.6.1)

English explanatory paragraphs, empty/error-state explanations and widget-installation instructions are now in Dutch. The Add to home screen button is translated as Toevoegen aan startscherm; other headings, buttons, short labels, chart terminology, numeric/date formatting and widget design are retained. OWL remains version 4.5 and does not need reimporting for this text-only app update.

## Resizable widgets (1.6.0)

Choose one or two widget charts in the app's **Widgets** tab or toggle the compact **1 / 2** button beside refresh inside an individual widget. The widget no longer has a graph-count row. The app setting updates existing standard widgets and defaults for newly added widgets. The widget button changes only its own count and remembers the selected periods. For Omalauncher, choose the count and reimport OWL 4.5 from the app; imported OWL copies remain independent.

The graph widget starts at 4×5 cells and remains vertically and horizontally resizable, including 4×6. Actual cell dimensions depend on the launcher. A single chart receives all remaining height at every size while retaining median block fee, mempool, fee advice, source, candle status and cloud parameters. Both widget types use an inline period row, without opening an activity. Two-chart layouts retain their compact presentation. The Android minimum resize height is 320 dp; exceptionally short two-chart layouts omit the fee row. Larger layouts include median block fee and mempool data. The separate network-only widget is unchanged. Dashboard charts still support three Multi intervals and two-finger zoom.

Both widget types offer EUR/USD, one/two charts, periods, cloud and zoom directly in the widget. Tap the number between − and + for 24/36/60/90/120/180/270/360/450/540 candles. Up to 720 records are kept. At 540 candles the full cloud requires 688 records. With shorter histories the cloud starts at the first valid point. App charts use two-finger zoom over the same range.

See [WIDGET-GRAPHS.md](WIDGET-GRAPHS.md) and [WIDGET-APPEARANCE.md](WIDGET-APPEARANCE.md).

## Omalauncher support (1.2.3)

In 1.2.5, OWL widget version 2.0 implements the approved compact design: opaque blue-charcoal background, sans-serif text, explicit colors, stable row widths, hollow green/filled red candles with reserved axes, grouped block details and three fee estimates. Import the new copy from the Widgets tab; updating the Android app does not update a previously imported OWL file. The native renderer check in `tools/verify-omalauncher.ps1` validates text bounds, candle colors and controls at three phone widths using upstream rendering code and recorded public responses.

In 1.2.4 the Omalauncher panel appears at the bottom of the Widgets tab, after both standard Android widget previews and their instructions.

The Widgets tab can import a separate OWL widget into Omalauncher (`dev.omalauncher`). It fetches public Kraken and mempool.space data directly using Android HTTP, without Linux, shell commands, accounts or API keys. EUR/USD and 4-hour/daily/weekly candles are selected within that widget. Last values survive failed requests; timestamps refer to observed value changes, not every successful HTTP check. Repeated unchanged responses may therefore show an older-value warning. Sources run while the widget page or a neighbouring page is visible; the launcher controls scheduling and storage. Its settings are independent of this app's standard Android widgets.

The source is [bitcoin-pulse.owl](app/src/main/assets/bitcoin-pulse.owl). The app creates Omalauncher's documented `owl1` raw-DEFLATE/base64url import link locally and opens it explicitly in Omalauncher; the user confirms the launcher's import review. See [OMALAUNCHER.md](OMALAUNCHER.md) for installation and validation limits.

## Google Play bundle 1.2.1

A separately upload-signed, non-debuggable AAB targets Android 16 / API 36. It adds an in-app privacy statement and removes the unused foreground-worker service/permission; normal periodic widget jobs remain enabled. See [PLAY-STORE.md](PLAY-STORE.md) for upload, signing-key backup, privacy hosting, store assets and testing. Public upload artifacts are in `deliverables/play-store/`; no Play Console upload or publication has been performed.

## Version 1.2

Applies the approved stronger palette across the native app, charts, both widgets, refresh controls and launcher icon: deep blue-charcoal surfaces, vivid Bitcoin orange, brighter green/red candles and restrained cyan network headings. The selected widget interval now uses a solid orange fill with dark text and an accessible selected label. Data behavior and widget dimensions are unchanged from 1.1.

## Version 1.1

The approved compact layout now includes real Kraken 4-hour, daily, and weekly OHLC candles, configurable two/three-chart combinations, and independent interval controls on each large widget. App charts provide candle selection, OHLC, opening time in UTC, and BTC volume. Extended mempool.space block data adds pool attribution, median/range of actual fees, total fees, reward, and weight-based fullness. Difficulty estimates and a 250vB fee example appear in the app. No demonstration data is embedded in production code.

## Implementation brief

- Kotlin, Jetpack Compose, Material 3; Android 8.0 or later.
- Main screen: Bitcoin spot price, selected currency, fee recommendations, latest block, mempool size and pending transaction count.
- EUR and USD selector, persisted across app launches and shared with widgets.
- Compact and expanded widget layouts with price first, then fees and network status.
- Pin-widget action inside the app, where supported by the launcher.
- Refresh while the app is visible; background widget refresh through WorkManager, plus manual refresh.
- Show source attribution, retrieval timestamps, loading state, offline state, and stale data explicitly.
- Cache each source independently so a price outage does not hide blockchain statistics.
- No accounts, API keys, wallet access, or analytics required.

## Data contracts

| Data | Endpoint | Interpretation |
| --- | --- | --- |
| Fee recommendations | `https://mempool.space/api/v1/fees/recommended` | `fastestFee`, `halfHourFee`, `hourFee`, `economyFee`, `minimumFee`, in sat/vB |
| Mempool | `https://mempool.space/api/mempool` | `count` pending transactions; `vsize` in virtual bytes |
| Recent blocks | `https://mempool.space/api/v1/blocks` | First item; height, timestamp, tx_count, weight and extras: medianFee, feeRange, totalFees, reward, pool.name |
| Spot prices | `https://api.kraken.com/0/public/Ticker?pair=XBTEUR,XBTUSD` | `c[0]` last trade price; `h[1]` and `l[1]` rolling 24-hour range |
| Candles | `https://api.kraken.com/0/public/OHLC?pair=XBTEUR&interval=240` | Also XBTUSD; intervals 240/1440/10080 minutes; last row is provisional; keep latest 36 |
| Difficulty estimate | `https://mempool.space/api/v1/difficulty-adjustment` | difficultyChange, progressPercent, remainingBlocks; estimates, not guaranteed outcomes |

The ticker's `o` field is today's opening price at midnight UTC, not a rolling 24-hour opening price. Any comparison using it must be labelled "Today (UTC)" rather than "24h change".

## Update behavior

Target a 30-second interval while the app is visible and a 15-minute WorkManager interval for the widget. Android may defer background refresh to conserve battery. A widget is a periodically refreshed snapshot, not a continuously streaming view. Show the time of each successful source retrieval and allow manual refresh. Keep the last successful values on errors; never replace missing prices or fee rates with zero.

## Design direction

Charcoal background, softly elevated cards, warm Bitcoin orange, off-white primary text, muted secondary text, and green for fresh status. Large tabular price numerals, clear sat/vB labels, generous touch targets, rounded widget corners, and accessible contrast. Use the same hierarchy in the app and on the home screen.

## Status

Interactive design preview is available: [Bitcoin Pulse preview](https://p.superdesign.dev/draft/a63c2245-3f52-47d1-a868-4654af291497). Switch between Dashboard and Widgets, or select EUR/USD on the dashboard. Preview values are samples, not live data.

Design version 2 was approved and implemented as a native Android application with two real home-screen widgets. The Android app uses live API responses; its separate Superdesign preview continues to use sample data.

The source includes Gradle wrapper scripts, JVM data tests, native Android widget layout tests, and device smoke tests. See [INSTALL.md](INSTALL.md) for installation and build instructions and [VALIDATION.md](VALIDATION.md) for verification results and limits. Installable APK and source bundle are in `deliverables/`.

The native network widget now targets a 4×5 area (minimum 280×360dp) and the compact widget a 2×2 area, subject to launcher sizing. Two-chart combinations require 460dp height, three-chart combinations 580dp. Existing undersized widgets retain a compact view with resizing instructions. The chart uses the remaining height, with a fixed 48dp refresh control rather than a stretched footer.

## References

- [mempool.space REST API](https://mempool.space/docs/api/rest)
- [Kraken ticker documentation](https://docs.kraken.com/api-reference/market-data/get-ticker-information)
- [Android widget update guidance](https://developer.android.com/develop/ui/views/appwidgets/advanced)
