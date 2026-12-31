# Open source to start from

Checked from their GitHub pages on 31 December 2026 (stored copies). None was built or run. All are small
projects, so read the code before relying on it.

| Project | What it is | Licence | Use it for |
|---|---|---|---|
| [NFC Pocket](https://github.com/leeauf-dev/nfcpocket) | Kotlin, Compose app that shares web links as a tag | Apache-2.0 | Closest starting point for the app |
| [PocketTag](https://github.com/ppiankov/pockettag) | Kotlin app: links, contacts, call, SMS; reports iPhone test results | Apache-2.0 | iPhone behaviour and link types |
| [ndef-emulator](https://github.com/LuigiVampa92/ndef-emulator) | Kotlin library for tag emulation | Apache-2.0 | The tag layer, if you prefer not to write it |

Official docs:
[Android HCE](https://developer.android.com/develop/connectivity/nfc/hce),
[iPhone background tag reading](https://developer.apple.com/documentation/corenfc/adding-support-for-background-tag-reading)

Recommendation: write the small tag service yourself, with NFC Pocket open beside you. It is how you learn it.
If you copy code, keep its licence and notices.
