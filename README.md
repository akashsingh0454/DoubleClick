# DoubleClick

**Double-tap your home screen to lock your phone**, like on Samsung phones.

Pixel phones (and many other Android phones) can't do this out of the box, and the apps on the
Play Store that add it are full of ads. DoubleClick is a tiny, open-source app that does just this.

- Double-tap an empty spot on the home screen and the phone locks.
- Locks the same way the power button does, so **fingerprint and face unlock keep working**.
- No ads, no analytics, no internet permission, no libraries.
- Works on Android 9 or later.

Optional extras: double-tap the **back** of a Pixel (Quick Tap) to lock from anywhere, or just tap
the DoubleClick app icon.

## Install

1. Download `DoubleClick.apk` from the [latest release](../../releases/latest) and open it on your phone.
   Allow installing from that source when Android asks.
2. **Allow restricted settings:** Android 13+ blocks the next step for apps installed outside the
   Play Store. Go to Settings → Accessibility → (Downloaded apps) → **DoubleClick screen lock** and tap it once
   (you'll see "App was denied access"; tap Close). Then go to Settings → Apps → DoubleClick → ⋮ (top right)
   → **Allow restricted settings**.
3. **Turn on the service:** Settings → Accessibility → **DoubleClick screen lock** → On → Allow.
4. Double-tap an empty spot on your home screen. The screen locks.

Opening the app before the service is on takes you to Accessibility settings.

### Optional: double-tap the back of the phone (Pixel)

Settings → System → Gestures → **Quick Tap** → turn it on → **Open app** → choose **DoubleClick**.
Now two taps on the back of the phone lock it from any app.

## How it works

Android only lets an **accessibility service** lock the screen like the power button does, so the
app includes one. It can't read what's on your screen
(`canRetrieveWindowContent="false"`, see [`lock_service.xml`](app/src/main/res/xml/lock_service.xml)).

- **Home-screen double tap:** the service keeps a 1×1 pixel invisible window and asks Android to tell
  it when a touch starts *outside* that window. Android only says that a touch started, never where or
  on what. The service also gets "window changed" events, which name the app in front, so it only counts
  taps while your home screen app is in front. A double tap only counts when it stands alone:
  a pause of at least 0.5 s before it, two touches within the system double-tap time (about
  300 ms), then no touch for 0.4 s. Fast typing is a stream of taps, so it doesn't count. The
  phone locks 0.4 s after your second tap.
- **Opening the app** (from Quick Tap or the icon) starts an invisible screen that asks the service to
  lock, then closes.

The whole app is three short files:
[`LockService.kt`](app/src/main/java/io/github/doubleclick/LockService.kt),
[`DoubleTapDetector.kt`](app/src/main/java/io/github/doubleclick/DoubleTapDetector.kt) and
[`LockActivity.kt`](app/src/main/java/io/github/doubleclick/LockActivity.kt).

## Notes

- Because Android doesn't say where you tapped, quickly tapping a home-screen widget twice also locks.
- Typing on the home screen (for example in its search bar) won't lock, with one exception: after
  a pause, a two-letter word typed quickly and then another pause can look exactly like a double tap.
- Some battery savers stop accessibility services. If locking stops working, turn the service off and on again.
- Updating: builds are signed with the public debug key in `app/debug.keystore`, so a new APK installs
  over the old one. Version 1.0 used a random key: uninstall it before installing a newer version.

## Build it yourself

Open the project in Android Studio, or run `./gradlew assembleDebug` with the Android SDK installed.
Every push is also built by GitHub Actions (**Actions → Build APK → Artifacts**), and publishing a
`v*` release attaches the APK to it. `./gradlew assembleRelease` makes a minified build that you sign
with your own key.

## License

MIT, see [LICENSE](LICENSE).
