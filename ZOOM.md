# Charts and countdowns in Bitcoin Pulse 1.9.0

Pinch horizontally in the app. In Android or Omalauncher widgets tap − for more candles, + for fewer, or tap the count to open the two-row picker. Choose 24, 36, 60, 90, 120, 180, 270, 360, 450 or 540. Tap the count again to cancel. The picker overlays the chart at normal sizes and temporarily occupies chart space on short Android tiles and never opens the app.

Zoom is saved separately per period and widget. Each chart has a countdown anchored to the last Kraken candle's opening time. It is independent of quote refreshes. Android uses a launcher chronometer and an inexact non-waking boundary alarm. Power saving or a sleeping device may delay rollover until Android delivers the alarm or another refresh. OWL uses the launcher clock.

The app and OWL retain up to 720 observations. The first 148 candles provide history for the cloud. When history is short, the earliest section has no cloud. No candles are invented. The cloud uses 20/60/120/30 with the same 29-bar plotting offset as before.

Replace older OWL imports with version 6.0. APK updates do not overwrite launcher data.
