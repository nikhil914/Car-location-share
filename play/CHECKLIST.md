# Play Console checklist for Send to Car 1.0.0

Do these in order. Text to paste is in `listing.md`, `app-content.md` and `testing.md` (same folder).

> **The package name can never change.** The first bundle you upload fixes it as
> `com.nik.sendtocar` for this app forever. Every later update must use it, it can't be renamed,
> and it can't be reused by another app, even if you delete this one. It is also what Obtainium
> installs, so keeping it lets Play and Obtainium update the same app.

## 1. Merge and get the bundle

1. Merge #6 (encrypted relay) and this PR into `main` (or just this PR, which contains #6).
2. CI on `main` publishes GitHub release `v1.0.0` for Obtainium and uploads the artifact
   **SendToCar-play-bundle** (Actions → the "Build and release" run on main → Artifacts). Download it.
   It holds `SendToCar-1.0.0-12.aab` and `mapping-1.0.0-12.txt`.
3. Keep `mapping-1.0.0-12.txt` with your release files. Play also reads it from inside the bundle.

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

## 5. App signing: use your existing key

This keeps Play installs and your Obtainium installs signed with the same key, so either can
update the other and pairing is kept. If you let Google generate a new key instead, the Play app
and the GitHub app can't update each other; switching means uninstalling and pairing again.

When you create the first release (step 6), Play asks how to sign:

1. Choose **Use a different key** (or "Change app signing key") → **Export and upload a key from
   Java keystore**.
2. Download `pepk.jar` and the encryption public key (`encryption_public_key.pem`) that the page offers.
3. On your PC, with `release.jks` (project files `car-location-share/signing/`) in the same folder:

```
java -jar pepk.jar --keystore=release.jks --alias=sendtocar --output=sendtocar-signing-key.zip --include-cert --rsa-aes-encryption --encryption-key-path=encryption_public_key.pem
```

   Enter `SIGNING_PASSWORD` for both the store and the key password.
4. Upload `sendtocar-signing-key.zip`. Don't register a separate upload key: CI signs the bundle
   with this same key.
5. Delete `sendtocar-signing-key.zip` afterwards. Never commit it or the keystore.

The key's SHA-256 certificate fingerprint should read
`5C:54:40:EC:D3:2A:ED:53:05:D6:F0:8D:53:62:FB:0C:3B:86:69:23:C8:06:F9:15:3B:72:47:AC:04:FD:B7:EF`
under Setup → App signing once it's done.

## 6. Internal testing

Test and release → Testing → **Internal testing**:

1. Testers tab: create an email list with your own account(s). Copy the opt-in link and accept it
   on your phone.
2. Create new release → signing (step 5) → upload `SendToCar-1.0.0-12.aab`.
3. Release name: `1.0.0 (12)`. Release notes: paste from `listing.md` inside `<en-US>` tags if
   Play shows them.
4. Next → Save → Start rollout to Internal testing.
5. Install from the opt-in link on your phone. Check it updates over the Obtainium build (it should
   say Update, not Install) and that pairing is kept.

## 7. Closed testing (counts toward production)

Test and release → Testing → **Closed testing** → Create track (or use "Alpha"):

1. Countries: [FILL IN].
2. Testers: an email list or Google Group with at least 14 people (12 are needed; spares cover drop-outs).
3. Feedback URL or email: your feedback form (questions in `testing.md`).
4. Create release → add from library → `1.0.0 (12)` → same notes → Save → Send for review.
5. After review, send the invite message from `testing.md` with the opt-in link.
6. Wait until 12 or more testers have been opted in for 14 days in a row. Dashboard shows the count.

## 8. Apply for production

Dashboard → **Apply for production**. Use the drafts in `testing.md`. Fill in every [FILL IN] with
what really happened in the test.

## 9. Production

After approval: Test and release → **Production** → Create release → add `1.0.0 (12)` from the
library (or the newest closed-test build) → **Staged rollout 10%** → Save → Send for review.
Raise to 25%, 50%, 100% over a few days if Android vitals and reviews look fine.

## Every update after this

1. Bump `versionCode` (must be higher than every code Play has seen) and `versionName` in
   `app/build.gradle.kts`, merge to `main`.
2. CI publishes the GitHub release and the **SendToCar-play-bundle** artifact.
3. Upload that `.aab` to the track you want, with release notes.
