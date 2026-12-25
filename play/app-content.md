# App content answers (Play Console → Policy and programs → App content)

Each answer says which file or library proves it. Version checked: 1.0.1 (versionCode 13).

## Privacy policy

`https://nikhil914.github.io/send-to-car/privacy/`

Matches the code: no server of the developer's (`Core.kt` `Wire`: only `ntfy.sh` and the car's own
IP), relay sealed with AES-GCM (`RelayCrypto.kt`), local storage in `Prefs` (`Core.kt`), backups
off (`AndroidManifest.xml` `allowBackup="false"`, `res/xml/data_extraction_rules.xml`).

## Ads

**No, my app does not contain ads.**
Proof: `app/build.gradle.kts` has no ad SDK (dependencies: Compose, activity-compose, ZXing core,
play-services-code-scanner). The merged manifest has no `com.google.android.gms.permission.AD_ID`
(see `qa/permissions.txt` from the screenshot run).

## Advertising ID

**No**, the app does not use an advertising ID. Same proof as above.

## App access

Choose **All or some functionality is restricted**, then add one instruction set:

- Name: `Two-device setup (no login)`
- Username / password: leave empty
- Any other information:

```
No account or login. The app connects a phone to a car's Android head unit. To try it with two Android devices: 1) Install the app on both. 2) On device A tap "The car (head unit)". It shows a pairing QR code and an 8-character code (Settings, Pairing & debug). 3) On device B tap "My phone", then "Scan the car's QR code" or type the code. 4) Put both on the same Wi-Fi (or turn on B's hotspot and join it from A). 5) On B, share any place from a map app or browser and pick "Send to car", or tap "Send the copied link" after copying a map link. Device A shows a "Navigate to" card. With only one device, the phone screens and the share sheet can still be opened; sending then reports that the car was not found.
```

Reason: nothing is behind a login, but the main feature needs a second device.

## Content rating (IARC questionnaire)

- Category: **All other app types** (utility, not a game, not social).
- Violence, fear, sexuality, language, controlled substances, crude humour: **No** to all.
- Gambling or simulated gambling: **No**.
- Does the app let users interact or exchange content with other users? **No.** Places go only
  between the user's own paired devices (pairing code check in `Inbox.handle`, `Inbox.kt`).
- Does the app share the user's current physical location with other users? **No.** The app never
  reads GPS (no location API calls; `ACCESS_FINE_LOCATION` has `maxSdkVersion="30"` and is requested
  only for Bluetooth discovery on Android 11 and older, `Ui.kt` `buildPhone`, `Pairing.kt`).
- Does the app allow purchases of digital goods? **No.**
- Unrestricted internet or web browsing? **No.**

Expected result: Everyone / PEGI 3 / USK 0.

## Target audience and content

- Target age groups: **18 and over** only. It is a driving tool.
- Could the app unintentionally appeal to children? **No.**
- Not in the Designed for Families program.

## Data safety

Start: **Does your app collect or share any of the required user data types?** **Yes**, because
of Google's code scanner (below). The app's own code sends nothing to the developer.

- Is all of the user data collected by your app encrypted in transit? **Yes** (ML Kit uses HTTPS).
- Account creation: **My app does not allow users to create an account.**
- Do you provide a way for users to request that their data is deleted? **No** (the developer
  holds no data; the scanner data is Google's).

Data types to tick:

| Data type | Collected | Shared | Ephemeral | Required or optional | Purpose |
| --- | --- | --- | --- | --- | --- |
| App info and performance → Diagnostics | Yes | No | No | Optional (only when the user taps Scan; typing the code works) | Analytics |
| Device or other IDs | Yes | No | No | Optional (same) | Analytics |

Proof: `play-services-code-scanner:16.1.0` in `app/build.gradle.kts`, used in `Ui.kt` `scanQr()`.
Google's ML Kit data disclosure lists device information, app information, device or other
identifiers and performance metrics, sent over HTTPS for diagnostics and usage analytics, not
transferred to third parties: https://developers.google.com/ml-kit/android-data-disclosure

Not declared, and why (Play's definitions at https://support.google.com/googleplay/android-developer/answer/10787469):

- **Places sent over the internet relay** (`Sender.kt` `relay`, `CarService.kt` `relayLoop`): sealed
  end to end with AES-GCM under a key derived from the pairing code (`RelayCrypto.kt`). Play exempts
  end-to-end encrypted data that no intermediary, including the developer, can read.
- **Places sent over Wi-Fi and Bluetooth**: go straight from the user's phone to the user's car
  (`Sender.kt` `wifi`/`bt`). No developer or third party receives them.
- **Diagnostics report** (`Sender.kt` `Report`): only when the user taps it; shown as QR, shared
  through the share sheet (user-initiated), or sent sealed over the relay.
- **Location**: the app has no location API calls. The places it moves are destinations the user
  picks, not the device's location.
- **Short-link lookups** (`Core.kt` `Http.resolve`): the phone requests the link the user shared
  from its own host to read the full address, as a browser does. This is a judgment call: if you
  prefer to over-declare, add "Other user-generated content", collected, not shared, ephemeral,
  required, purpose App functionality.

## Foreground service permissions

Declaration for **FOREGROUND_SERVICE_CONNECTED_DEVICE** (`CarService`, `foregroundServiceType="connectedDevice"`):

- Use case: **Continuous data transfer to an external device** (network and Bluetooth).
- Description:

```
On the car's Android head unit, Send to Car runs a receiver that keeps a Wi-Fi socket, a Bluetooth RFCOMM socket and an internet relay connection open, waiting for places sent from the user's paired phone. When a place arrives it opens a full-screen card so the driver can start navigation. The service shows an ongoing notification and runs only on the device the user set up as "The car".
```

- User impact if deferred or interrupted:

```
If the system stops or delays the receiver, places sent from the phone do not reach the car while it is driving, so the driver has to type the destination by hand on the head unit.
```

- Video link: [FILL IN: YouTube link, unlisted is fine]. Show, in the app only: on the car tap "The
  car (head unit)", the pairing QR, on the phone "Scan the car's QR code", then sharing a
  place and the car's "Navigate to" card appearing. About 30 to 60 seconds.

No other foreground service types are used. `USE_FULL_SCREEN_INTENT` and
`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` were removed in 1.0.0, so no declaration is needed for them.

## Other declarations

- News app: **No**.
- COVID-19 contact tracing or status: **No**.
- Government app: **No**.
- Financial features: **My app doesn't provide any financial features**.
- Health apps: **No** health features.
- Data deletion for accounts: not applicable, no accounts.
- Photo and video permissions: not applicable (`READ_EXTERNAL_STORAGE` has `maxSdkVersion="32"`,
  used only to read a text file received by Bluetooth on the car, `Inbox.checkBluetoothFiles`).
- Location permissions declaration: not needed (no background location; fine location only up to
  Android 11 for Bluetooth discovery).
- Exact alarm: not used (`KeepAlive.kt` uses inexact `set`).
