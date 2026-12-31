# Order of work

Done so far: first tap, unit-tested tag logic, editor, Send and Receive, publishing. The rest is still open.

1. **Check hardware.** An Android phone with NFC (it sends), and a second phone, ideally an iPhone XS or later.
   An emulator cannot test this.
2. **Project set up** in this repository.
3. **First tap:** HCE service serving one fixed web link. Done when both an Android phone and an iPhone open it.
4. **Tag logic with unit tests:** the APDU replies and NDEF encoding in plain Kotlin.
5. **Editor:** save your link and phone number; choose which one is shared.
6. **Card page:** contact details from the URL, "Save contact" button. Test on iPhone and Android.
7. **QR fallback**, then design.
8. **Try it on several phones.** Note which fail and why.
9. **Publish as open source** (Apache-2.0 fits the projects below), with a readme and screenshots.
10. Later: sync or short links, request-money page, iPhone app for managing cards.
