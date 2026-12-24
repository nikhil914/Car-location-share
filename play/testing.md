# Testing and production access

## The rule (checked 24 Dec 2026)

Google Play Console Help, "App testing requirements for new personal developer accounts"
(https://support.google.com/googleplay/android-developer/answer/14151465): before you can apply
for production, a **closed test** must have **at least 12 testers opted in, continuously for the
last 14 days**. A tester who opts out and back in starts their 14 days again. Internal testing does
not count. The application then asks about the closed test, the app, and production readiness.

Plan: internal test first (you and a few devices, a day or two), then the closed test with 14 or
more testers so a drop-out doesn't reset you below 12, then apply.

## Internal test

- Testers: an email list with your own Google account and any second account you use on the car.
- Purpose: check that the Play-installed app pairs with the car and updates over the Obtainium
  build (same signing key, see CHECKLIST step 5).

## Closed test

- Track name: `Closed testing - Alpha` (default).
- Testers: an email list or a Google Group. Each tester must open the opt-in link, accept, and
  install from Play.
- Countries: [FILL IN: where your testers are, at least United Arab Emirates].
- Feedback channel (Play asks for one): the form below, or your support email.

### Tester invite message

```
Hi! I'm testing my Android app Send to Car before it goes on Google Play, and I need testers for 14 days.

What it does: share a place on your phone and your car's Android head unit (or a second Android device) shows it and starts the route.

What I'm asking:
1. Open this link on your Android phone and tap "Become a tester": [FILL IN: opt-in link from Play Console]
2. Install Send to Car from the Play Store link on that page.
3. Keep it installed for at least 14 days. Please don't leave the test, or my 14 days start again.
4. If you have an Android head unit or a spare Android phone or tablet, install it there too, pick "The car", and pair by scanning its QR code. Then share a few places from a map app with "Send to car".
5. Tell me what worked and what didn't: [FILL IN: feedback form link]

No account, no ads, and it doesn't read your location. Thank you!
```

### Feedback form (Google Forms, 6 questions)

1. Which device did you install Send to Car on? (Phone only / Phone and a car head unit / Phone and a second phone or tablet)
2. Did pairing with the QR code work? (Yes / No / Didn't try)
3. Did a place you shared reach the other device? (Yes, every time / Sometimes / No / Didn't try)
4. Which way did it arrive, if the phone showed it? (Wi-Fi / Bluetooth / Internet / Not sure)
5. Anything confusing, broken or slow? (paragraph)
6. Your phone model and Android version (short answer, optional)

## Production access application (draft)

Only facts are filled in. Everything about testers and their feedback is yours to write after the
test. Do not submit made-up numbers.

**About your closed test**

- How easy was it to recruit testers? [FILL IN]
- How many testers took part, and how did you reach them? [FILL IN]
- How engaged were testers, and did they use all the features? [FILL IN: e.g. how many paired a
  second device and sent places]
- Summary of tester feedback and how you collected it: [FILL IN: from the feedback form answers]

**About your app**

- Intended audience:

```
Drivers who have an Android head unit in their car (common in aftermarket units) and an Android phone, and who want to send a destination from the phone instead of typing it on the car screen.
```

- How does your app provide value to users?

```
Typing an address on a head unit is slow and distracting. With Send to Car, the user shares a place from any map app, browser or chat on the phone, and the car shows it on a large card and starts navigation. It delivers over Wi-Fi, Bluetooth and the internet at the same time, so it works whether the car is on the phone's hotspot or not. There is no account, no ads, and internet messages are end-to-end encrypted.
```

- Expected installs in the first year: [FILL IN: pick the range you honestly expect]

**About your production readiness**

- What changes did you make based on the closed test? [FILL IN]
- How did you decide the app is ready for production?

```
[FILL IN: your own words, after the test.] Facts you can include: the release build runs end to end (phone sends, car shows the card) on an Android 8.1 head-unit emulator and an Android 16 phone emulator in CI, [FILL IN: how you use it on your own FYT head unit], and [FILL IN: tester results].
```

## Production rollout

When production access is granted: create the production release from the same bundle, choose
**staged rollout** and start at **10%** (Play offers any percentage). Watch Android vitals (crashes,
ANRs) and reviews for 2 to 3 days, then go 25%, 50%, 100%. You can halt a staged rollout at any time.
