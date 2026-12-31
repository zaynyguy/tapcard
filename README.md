# tapcard (working name)

Your Android phone becomes a digital card. Tap it on another phone (Android or iPhone) and it opens your link,
number or contact page. The other person installs nothing.

Status: first version of the app (0.1). The tag logic is unit tested; the app builds, but has not been tried on a phone.

## Try it on a Galaxy S9 (no Android Studio)

1. Copy `tapcard.apk` to the phone and open it. Allow installing from that source when Android asks.
2. Turn on NFC. Open tapcard, stay on "Send", type your link, press "Share this".
3. Keep the screen open and unlocked, and hold the other phone to its back.

The APK was built outside Gradle (aapt2, kotlinc, dx) and is signed with `tapcard-debug.keystore` (password `android`,
kept out of git). Updates must be signed with the same key. Needs Android 9 or later.

If the other phone has tapcard too, set it to "Receive". If not, it just needs to be unlocked.

- [Architecture](docs/ARCHITECTURE.md)
- [Order of work](docs/ROADMAP.md)
- [Open source to learn from](docs/OPEN_SOURCE.md)
