# Play Console checklist for Send to Car 1.0.1

Do these in order. Text to paste is in `listing.md`, `app-content.md` and `testing.md` (same folder).

> **The package name can never change.** The first bundle you upload fixes it as
> `com.redbrickdev.sendtocar` for this app forever. Every later update must use it, it can't be
> renamed, and it can't be reused by another app, even if you delete this one.

> **1.0.0 is a new app on your devices.** The package changed from `com.nik.sendtocar`, so
> Android treats 1.0.0 as a different app: the old one does not update to it. On the phone and the
> car: install 1.0.0 (Obtainium picks it up from the GitHub release), pair again, then uninstall
> the old Send to Car. If the car's FYT whitelist (`/oem/app/pwctl_config.xml`) lists
> `com.nik.sendtocar`, add `com.redbrickdev.sendtocar` there too.

## 1. Merge and get the bundle

1. Merge #6 (encrypted relay) and this PR into `main` (or just this PR, which contains #6).
2. CI on `main` publishes GitHub release `v1.0.1` for Obtainium and uploads the artifact
   **SendToCar-play-bundle** (Actions → the "Build and release" run on main → Artifacts). Download it.
   It holds `SendToCar-1.0.1-13.aab` and `mapping-1.0.1-13.txt`.
3. Keep `mapping-1.0.1-13.txt` with your release files. Play also reads it from inside the bundle.

Minimum Android version is 7.0 (API 24) since 1.0.1: Play's automatic protection needs it.

## 2. Create the app

Play Console → **Create app**:

- App name: `Send to Car`
- Default language: English (United States)
- App or game: App
- Free or paid: Free (this can't be changed to paid later)
- Tick the Developer Program Policies and US export laws declarations.

## 3. Store listing

Grow users → Store presence → **Main store listing**: paste the app name, short description and
full description from `listing.md`. Upload:

- App icon: `graphics/icon-512.png`
- Feature graphic: `graphics/feature-1024x500.png`
- Phone screenshots: `screenshots/01-…png` to `screenshots/07-…png`, in that order.

Store settings: category **Maps & Navigation**, tags from `listing.md`, contact email
[FILL IN], website `https://nikhil914.github.io/` (optional).

## 4. App content

Policy and programs → **App content**. Fill each form with the answers in `app-content.md`:

1. Privacy policy: `https://nikhil914.github.io/send-to-car/privacy/`
2. App access (paste the instructions)
3. Ads: No
4. Content rating (IARC questionnaire, your email for the certificate)
5. Target audience: 18 and over
6. News app: No
7. Data safety (two data types from the code scanner)
8. Government apps: No
9. Financial features: none
10. Health: none
11. Advertising ID: No
12. Foreground service permissions: connectedDevice. Record the short video first (see
    `app-content.md`), upload it to YouTube as unlisted, paste the link.

## 5. App signing: keep your existing key, register the new upload key

CI signs two ways (check the "Restore signing keys" step log):

- The GitHub/Obtainium APK: the original key, SHA-256 `5C:54:40:EC:…:FD:B7:EF`.
- The Play bundle: your new `RELEASE_*` key, SHA-256 `0F:E4:42:C5:…:75:14:ED:FA`. This is the
  **upload key**.

Recommended: make the original key the app signing key, so Play installs and Obtainium installs
have the same signature and can update each other. When you create the first release (step 6),
Play asks how to sign:

1. Choose **Use a different key** (or "Change app signing key") → **Export and upload a key from
   Java keystore**.
2. Download `pepk.jar` and `encryption_public_key.pem` from that page.
3. On your PC, with the original `release.jks` (project files `car-location-share/signing/`) in the
   same folder:

```
java -jar pepk.jar --keystore=release.jks --alias=sendtocar --output=sendtocar-signing-key.zip --include-cert --rsa-aes-encryption --encryption-key-path=encryption_public_key.pem
```

   Enter `SIGNING_PASSWORD` for both the store and the key password. Upload the zip.
4. Tick **upload a certificate for your upload key** and upload the certificate of the new key.
   Make it from the keystore you stored in `RELEASE_KEYSTORE_BASE64`:

```
keytool -export -rfc -keystore YOUR_NEW_KEYSTORE.jks -alias YOUR_RELEASE_KEY_ALIAS -file upload_certificate.pem
```

5. Delete `sendtocar-signing-key.zip` afterwards. Never commit it or either keystore.

Under Setup → App signing you should then see the app signing key `5C:54:40:EC:…` and the upload
key `0F:E4:42:C5:…`.

Simpler but not recommended: let Google generate the app signing key and use the bundle as is (the
new key becomes the upload key automatically). Then a phone with the Obtainium build can't update
from Play or back; it has to uninstall and pair again.

## 6. Internal testing

Test and release → Testing → **Internal testing**:

1. Testers tab: create an email list with your own account(s). Copy the opt-in link and accept it
   on your phone.
2. Create new release → signing (step 5) → upload `SendToCar-1.0.1-13.aab`.
3. Release name: `1.0.1 (13)`. Release notes: paste from `listing.md` inside `<en-US>` tags if
   Play shows them.
4. Next → Save → Start rollout to Internal testing.
5. Install from the opt-in link on your phone. Check it updates over the Obtainium build (it should
   say Update, not Install) and that pairing is kept.

## 7. Closed testing (counts toward production)

Test and release → Testing → **Closed testing** → Create track (or use "Alpha"):

1. Countries: [FILL IN].
2. Testers: an email list or Google Group with at least 14 people (12 are needed; spares cover drop-outs).
3. Feedback URL or email: your feedback form (questions in `testing.md`).
4. Create release → add from library → `1.0.1 (13)` → same notes → Save → Send for review.
5. After review, send the invite message from `testing.md` with the opt-in link.
6. Wait until 12 or more testers have been opted in for 14 days in a row. Dashboard shows the count.

## 8. Apply for production

Dashboard → **Apply for production**. Use the drafts in `testing.md`. Fill in every [FILL IN] with
what really happened in the test.

## 9. Production

After approval: Test and release → **Production** → Create release → add `1.0.1 (13)` from the
library (or the newest closed-test build) → **Staged rollout 10%** → Save → Send for review.
Raise to 25%, 50%, 100% over a few days if Android vitals and reviews look fine.

## Every update after this

1. Bump `versionCode` (must be higher than every code Play has seen) and `versionName` in
   `app/build.gradle.kts`, merge to `main`.
2. CI publishes the GitHub release and the **SendToCar-play-bundle** artifact.
3. Upload that `.aab` to the track you want, with release notes.
