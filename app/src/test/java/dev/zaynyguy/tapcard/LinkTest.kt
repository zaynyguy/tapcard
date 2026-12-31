package dev.zaynyguy.tapcard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LinkTest {
    @Test fun aNumberBecomesACall() = assertEquals("tel:+251911000000", toLink(" +251 911 000 000 "))
    @Test fun aLocalNumberWorks() = assertEquals("tel:0911000000", toLink("0911-000-000"))
    @Test fun anAddressGetsHttps() = assertEquals("https://youtu.be/abc?si=1", toLink("youtu.be/abc?si=1"))
    @Test fun anEmailBecomesMail() = assertEquals("mailto:a@b.com", toLink("a@b.com"))
    @Test fun aFullLinkIsKept() = assertEquals("https://youtube.com/watch?v=1", toLink("https://youtube.com/watch?v=1"))
    @Test fun wordsAreRefused() {
        assertNull(toLink("hello there"))
        assertNull(toLink("hello"))
        assertNull(toLink("https://"))
    }

    @Test fun onlyKnownKindsAreOpened() {
        org.junit.Assert.assertTrue(canOpen("https://a.example"))
        org.junit.Assert.assertTrue(canOpen("tel:0911"))
        org.junit.Assert.assertFalse(canOpen("intent://x"))
        org.junit.Assert.assertFalse(canOpen("file:///sdcard/a"))
    }
}
