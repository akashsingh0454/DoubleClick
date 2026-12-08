# DoubleClick

A tiny, open-source app that locks your screen. Nothing else.

Pixel phones can't double-tap to lock, but they *can* open an app when you double-tap the back
of the phone (**Quick Tap**). Point Quick Tap at DoubleClick and the double tap locks your phone.

- No ads, no analytics, no internet permission, no libraries.
- Locks the same way the power button does, so **fingerprint and face unlock keep working**.
- Works on any phone running Android 9 or later. You can also just tap the app icon.

## How it works

Opening the app starts an invisible screen that asks Android to lock the phone, then closes.
Android only lets an **accessibility service** lock the screen this way, so the app includes one.
That service doesn't listen to any events and can't read what's on your screen
(`canRetrieveWindowContent="false"`, see `app/src/main/res/xml/lock_service.xml`). It only
performs the system "lock screen" action.

The whole app is two short files:
[`LockActivity.kt`](app/src/main/java/io/github/doubleclick/LockActivity.kt) and
[`LockService.kt`](app/src/main/java/io/github/doubleclick/LockService.kt).

## Install

1. Download `app-debug.apk`: either from the **Releases** page, or from the latest run under
   **Actions → Build APK → Artifacts** (unzip it).
2. Open it on your phone and allow installing from that source when Android asks.

Or build it yourself with Android Studio, or with `./gradlew assembleDebug` if you have the Android SDK.

## Set up

1. **Turn on the service:** Settings → Accessibility → (Downloaded apps) → **DoubleClick screen lock** → On.
   - On Android 13+, a sideloaded app's accessibility toggle may be greyed out ("Restricted setting").
     Go to Settings → Apps → DoubleClick → ⋮ (top right) → **Allow restricted settings**, then try again.
   - Opening the app before the service is on takes you to Accessibility settings.
2. **Connect the double tap (Pixel):** Settings → System → Gestures → **Quick Tap** → turn it on
   → **Open app** → choose **DoubleClick**.
3. Double-tap the back of the phone. The screen locks.

## Notes

- Some battery savers stop accessibility services. If locking stops working, turn the service off and on again.
- Release builds are minified: `./gradlew assembleRelease` (you'll need to sign the APK yourself).

## License

MIT, see [LICENSE](LICENSE).
