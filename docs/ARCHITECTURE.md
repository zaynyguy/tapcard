# Architecture

## How it works
The Android app uses Host Card Emulation (HCE) to act as a read-only NFC Forum Type 4 tag holding one NDEF URL.
The reader sends: select app `D2760000850101`, select the capability file, read it, select the NDEF file, read it.

## Limits that shape the design
- iPhone XS and later read a URL tag without an app, while the phone is in use. Not while the camera or Wallet is
  in use, or in airplane mode.
- An iPhone reads at its top edge, so "back to back" does not line up with the Android phone's antenna.
- A phone on Send also looks for tags itself, which can get in the way of an iPhone. Android 15 and later let an app
  turn that off (`setDiscoveryTechnology`); older versions do not.
- iPhone background reading handles web, tel, sms, mailto, FaceTime, maps and HomeKit links. It does not list vCard
  contacts. One project reports contact records got no response on an iPhone.
  So a contact card is a **web page** with a "Save contact" button.
- Sending is Android only in this plan. iPhones receive.
- Another app using the same tag ID can clash. Phones differ (antenna position, maker restrictions).
- With Secure NFC on, the screen must be unlocked.

## As built (version 0.4)
| Part | Choice |
|---|---|
| App | Kotlin with plain Android views, no extra libraries |
| Send | `HostApduService`, AID category `other`; listen only on Android 15+; says when the link was read |
| Receive | NFC reader mode; a link opens only after the user taps Open |
| Minimum Android | 9 |
| Storage | On the phone (SharedPreferences) |
| Server, sign-in | None |

## Ideas not built yet
A card page with a "Save contact" button, with the card data in the URL after `#`; a QR code fallback; a
request-money page. The app should not move money or act as a payment card.
