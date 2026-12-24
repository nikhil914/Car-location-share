# Google Play store listing (en-US)

Paste each block into Play Console → Grow users → Store presence → Main store listing.
Character counts are checked; Play's limits are in brackets.

## App name (11 / 30)

```
Send to Car
```

## Short description (70 / 80)

```
Share a place on your phone and your car's head unit starts the route.
```

## Full description (2201 / 4000)

```
Send to Car sends a place from your phone to your car's Android head unit. Share a place on the phone, and the car shows it on a large "Navigate to" card and starts the route in your navigation app.

Install Send to Car on your phone and on the head unit. On the car, choose "The car". On the phone, scan the QR code that the car shows. That's the whole setup.

HOW TO SEND A PLACE
• Share from a map app, a browser or a chat: tap Share, then Send to car.
• Tap a map link in a message and open it with Send to Car.
• Copy a link or an address, then tap "Send the copied link".
• Coordinates and plain addresses work too.

ON THE CAR
• A full-screen card shows the place with a big Start navigation button.
• Choose a countdown that starts the route by itself, or wait for your tap.
• Pick the navigation app the car opens, or choose each time.
• A dashboard shows the newest place, recent places as one-tap chips, and whether the phone is connected.
• Save places you go to often, and see every place you received.
• Large touch targets, made for driving. Nothing on the dashboard scrolls.
• Themes: Clean, True black for night driving, Daylight for bright sun, or Auto.

THREE WAYS TO ARRIVE
Each place is sent over Wi-Fi (for example the phone's hotspot), Bluetooth and the internet at the same time. The car uses whichever copy arrives first, and the phone shows which one got through. A place sent while the car was off reaches its list when it next goes online, for up to 12 hours.

PRIVATE BY DESIGN
• No account, no ads, no tracking.
• The app never reads your GPS location.
• Phone and car are paired with a code only they know. Places sent over the internet are encrypted with that code.

MADE FOR HEAD UNITS
Send to Car runs on Android 6.0 and newer, including Android 8 head units. The car receiver runs in the background, starts with the unit, and comes back if Android stops it. Some head units close every app when the ignition goes off; the settings screen shows if yours does and what to change.

A full-screen card is easier to read than a notification, which many head units never show.

Please keep your eyes on the road. Send places before you drive, or let a passenger send them.
```

No brand names, rankings or keyword lists on purpose. If you want users to know which navigation
apps it opens, Play allows a factual line such as "Opens Waze, Google Maps, OsmAnd or Sygic if
installed", but you asked for no other brands, so it is left out.

## Graphics

| Asset | File | Play rule |
| --- | --- | --- |
| App icon | `graphics/icon-512.png` | 512 x 512 PNG, full square (Play rounds the corners) |
| Feature graphic | `graphics/feature-1024x500.png` | 1024 x 500, no transparency |
| Phone screenshots | `screenshots/01-car-navigate-card.png` … `07-car-daylight.png`, in file order | 24-bit PNG, 16:9 or 9:16, 320 to 3840 px |

The screenshots come from the release APK running on two emulators: a 1280 x 720 Android 8.1
"head unit" and an Android 16 phone. The phone really sends each place to the car over Wi-Fi (see
`tools/screenshots.sh`). The places in the car's history were posted to the car's receiver by the
script in the same wire format, dated a few hours earlier. For the shots the car's map app is set to "Ask every time", so no other company's app name appears.

## Category and tags

- App or game: **App**
- Category: **Maps & Navigation**
- Tags (pick up to 5 that Play offers): Navigation, Car, Travel & Local, Utilities. Pick only ones
  the Console lists; skip any that don't fit.

## Contact details (you fill in)

- Email: [FILL IN: the support address you want public; Play requires one]
- Phone: leave empty (optional)
- Website: `https://nikhil914.github.io/` (optional; it lists your privacy policies)

## Privacy policy URL

```
https://nikhil914.github.io/send-to-car/privacy/
```

## Release notes for 1.0.0 (368 / 500)

```
First release on Google Play.
• Share a place on your phone and your car's head unit shows it and starts the route.
• Sends over Wi-Fi, Bluetooth and the internet at once; the first copy that arrives is used.
• Places sent over the internet are encrypted with your pairing code.
• Pair by scanning the car's QR code.
• Car themes: Clean, True black, Daylight and Auto.
```
