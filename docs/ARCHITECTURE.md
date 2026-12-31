# Architecture

## How it works
The Android app uses Host Card Emulation (HCE) to act as a read-only NFC Forum Type 4 tag holding one NDEF URL.
The reader sends: select app `D2760000850101`, select the capability file, read it, select the NDEF file, read it.

## Limits that shape the design
- iPhone XS and later read a URL tag without an app, while the phone is in use. Not while the camera or Wallet is
  in use, or in airplane mode.
- iPhone background reading handles web, tel, sms, mailto, FaceTime, maps and HomeKit links. It does not list vCard
  contacts. One project reports contact records got no response on an iPhone.
  So a contact card is a **web page** with a "Save contact" button.
- Sending is Android only in this plan. iPhones receive.
- Another app using the same tag ID can clash. Phones differ (antenna position, maker restrictions).
- With Secure NFC on, the screen must be unlocked.

## Choices
| Part | Choice | Why |
|---|---|---|
| App | Kotlin, Jetpack Compose | HCE is a native Android service; no wrapper layer to fight |
| NFC | `HostApduService`, AID category `other` | Standard tag behaviour, not a payment card |
| Minimum Android | 10 | Matches existing open source tag apps |
| Storage | On the phone (DataStore) | Works offline, no account |
| Card page | One static HTML page on free static hosting | No server to run |
| Card data | In the URL after `#` | The part after `#` is not sent to the host; the page builds the contact file itself |
| Fallback | QR code of the same link | For phones with NFC off or awkward antennas |
| Server, sign-in | None in version 1 | Add Firebase or Supabase only if you want short links, edits after sharing, or sync |

Trade-off of no server: the link gets long and an old link cannot be changed. Keep it well under 1 KB.
The receiving phone needs internet to open the card page. Phone number (`tel:`) links do not.

## Code layout (to create)
    app/src/main/java/.../nfc/   TagService (HCE), NdefTag (pure Kotlin, unit tested)
    app/src/main/java/.../ui/    card list, editor, share screen
    app/src/main/res/xml/        apduservice.xml
    web/                         the card page

## Later ideas
"Ask for money" can be a link to a page showing your account and amount. The app should not move money or act as a
payment card.
