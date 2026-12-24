# Not tested, and what Play may reject

## Not tested

- **On the real FYT head unit.** 1.0.0 was run only on emulators (Android 8.1 at 1280 x 720 as the
  car, Android 16 as the phone). Please install the 1.0.0 GitHub release on the car before the
  internal test and check: the card still opens from the background, the receiver comes back
  after ignition off and on, and the battery row in Settings → Receiver → Keep running opens the
  battery list.
- **Bluetooth delivery.** Emulators have no working Bluetooth link, so only Wi-Fi (through the
  emulator host) and the internet relay were exercised end to end. Both delivered.
- **The QR scanner.** The phone was paired with the `sendtocar://pair` link instead of a camera
  scan. Google's code scanner itself was not run.
- **Play-installed app updating over the Obtainium app** (and back). This depends on step 5 of
  `CHECKLIST.md` (Play App Signing with your existing key) and can only be checked after the first
  internal release.
- **Phones on Android 14 and 15 specifically.** The phone emulator was Android 16; the car side
  was Android 8.1. Nothing in between was run.
- **The launcher icon on a real launcher.** The QA run's app-drawer shot didn't open the drawer.
  The 512 px icon is rendered from the same vector as the adaptive launcher icon.

What was checked in CI (`play-screenshots-output` branch, folder `qa/`): no crashes on either
emulator; Back from the phone home returns to the launcher; rotation to
landscape; text at 130%; a 360 x 640 dp small screen; offline (airplane mode) sharing shows a clear
"no internet" result per channel instead of hanging; the merged manifest has no AD_ID permission;
the bundle has no native libraries (so the 16 KB page rule doesn't apply).

## Changed in 1.0.0 that you will notice

- **The battery prompt is gone.** Play allows `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` only for a few
  app types. The Keep running row now opens Android's battery optimisation list; pick Send to Car,
  Don't optimise. On the FYT unit (Android 8.1) the effect is the same, one more tap.
- **Full-screen intent removed.** Play keeps `USE_FULL_SCREEN_INTENT` for alarm and calling apps.
  On Android 8.1 the notification still opens the card without it. On Android 10 to 16 used as a
  car, the notification shows as a heads-up instead (the direct card and the overlay banner are
  unchanged).
- **Edge to edge.** Targeting Android 16 draws every screen under the status and navigation bars.
  The screens now pad themselves; the status bar icons turn dark on light themes.
- **Relay needs 0.7.0+ on both ends** (from #6). Update the car and the phone together.
- Release builds no longer write to logcat. The in-app log is unchanged.

## Likely review problems, most likely first

1. **Foreground service declaration (connectedDevice).** Reviewers want a video that shows the
   in-app pairing and the connection. Without a clear video, the update is rejected. The car
   receiver listening for a phone fits "continuous data transfer to an external device", but a
   reviewer may see it as a server. If rejected, reply with the video and the description in
   `app-content.md`.
2. **Notification access used only to restart the receiver** (`KeepAliveListener`). Play has no
   form for it, but its policy says sensitive access must serve the app's core purpose and be
   disclosed. The app says on screen that it reads nothing, and the privacy policy says so too.
   If Play objects, the fix is to drop it from the Play build.
3. **Two devices needed.** If the reviewer can't test, Play may reject for "app access". The App
   access instructions explain the two-device setup.
4. **Display over other apps** (`SYSTEM_ALERT_WINDOW`). No form, user-granted, explained on
   screen. Low risk.
5. **Data safety mismatch.** The answers rely on Play's end-to-end encryption exemption for the
   relay and treat Wi-Fi and Bluetooth as device to device. If Play's automated check disagrees,
   add "Other user-generated content" (see `app-content.md`). The pairing code is 8 characters
   from a 31-letter alphabet, so a determined attacker holding relay messages could in theory try
   every code; that's a security limit, not a policy one.
6. **Name.** "Send to Car" is a plain description, but some carmakers use similar names for their
   own features. A trademark complaint is unlikely but possible; renaming the listing (not the
   package) is always allowed.
7. **Cleartext HTTP** (`usesCleartextTraffic="true"`) for the local Wi-Fi link. Allowed; the
   pre-launch report may warn about it.
8. **Closed test.** 12 testers for 14 days in a row is the gate. Few testers own a head unit, so
   ask each to try it with a second Android device. Don't count anyone who hasn't opted in.

## Things you might trip on

- The first upload fixes the package name `com.redbrickdev.sendtocar` for good.
- The package changed from `com.nik.sendtocar`: existing installs don't update to 1.0.0. Install 1.0.0 next to the old app, pair again, then uninstall the old one. While both are installed, Android asks which one opens the pairing link and which one gets Share.
- If you choose "Google-generated key" in Play App Signing, Play and Obtainium installs can't
  update each other.
- The Obtainium APK must stay on the original key; CI keeps it there. Only the Play bundle uses the new `RELEASE_*` key.
- The PR description shows a footer line added automatically by the tool that opened the PR.
  Delete it in the GitHub editor if you like; GitHub keeps the first version in the edit history.
