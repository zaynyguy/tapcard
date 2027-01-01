# tapcard (working name)

Your Android phone becomes a digital card. Tap it on another phone (Android or iPhone) and it opens your link,
number or contact page. The other person installs nothing.

Status: version 0.4. Tried on real phones: an Android phone can send to another Android phone and to an iPhone.

## Try it on a Galaxy S9 (no Android Studio)

1. Copy `tapcard.apk` to the phone and open it. Allow installing from that source when Android asks.
2. Turn on NFC. Open tapcard, stay on "Send", type your link, press "Share this".
3. Keep the screen open and unlocked, and hold the other phone to its back.

The APK was built outside Gradle (aapt2, kotlinc, d8) and is signed with `tapcard-debug.keystore` (password `android`,
kept out of git). Updates must be signed with the same key. Needs Android 9 or later.

If the other phone has tapcard too, set it to "Receive". If not, it just needs to be unlocked.

## iPhones

- iPhone XS or later. Older ones do not read tags by themselves.
- Touch the iPhone's **top edge** to the back of the Android phone and move it slowly. Back to back does not line up.
- iPhone screen on, camera and Wallet closed, airplane mode off. A notification appears; tap it to open the link.
- Watch the Send screen. "Link read" means the iPhone has the link. "Left too soon" means hold it still. Nothing at
  all means the phones never connected: try another position.

- [Architecture](docs/ARCHITECTURE.md)
- [Order of work](docs/ROADMAP.md)
- [Open source to learn from](docs/OPEN_SOURCE.md)
