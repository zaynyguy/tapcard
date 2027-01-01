package dev.zaynyguy.tapcard.nfc

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NdefTagTest {
    private fun hex(s: String) = s.replace(" ", "").chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    /** Do what a phone does when it reads a tag, and return the message it ends up with. */
    private fun read(tag: NdefTag): ByteArray {
        assertArrayEquals(NdefTag.OK, tag.reply(hex("00A4040007D276000085010100")))
        assertArrayEquals(NdefTag.OK, tag.reply(hex("00A4000C02E103")))
        assertEquals(17, tag.reply(hex("00B000000F")).size)
        assertArrayEquals(NdefTag.OK, tag.reply(hex("00A4000C02E104")))
        val head = tag.reply(hex("00B0000002"))
        val length = ((head[0].toInt() and 0xFF) shl 8) or (head[1].toInt() and 0xFF)
        var message = ByteArray(0)
        while (message.size < length) {
            val offset = 2 + message.size
            val command = byteArrayOf(0, 0xB0.toByte(), (offset shr 8).toByte(), offset.toByte(), 0x3B)
            message += tag.reply(command).dropLast(2).toByteArray()
        }
        return message
    }

    @Test fun aWebLinkIsReadBack() {
        assertArrayEquals(hex("D1010C5504") + "example.com".toByteArray(), read(NdefTag("https://example.com")))
    }

    @Test fun aPhoneNumberUsesItsShortForm() {
        assertArrayEquals(hex("D1010E5505") + "+251911000000".toByteArray(), read(NdefTag("tel:+251911000000")))
    }

    @Test fun aLongLinkIsReadInPieces() {
        val link = "https://example.com/c#" + "a".repeat(500)
        assertArrayEquals(NdefTag.uriRecord(link), read(NdefTag(link)))
    }

    @Test fun nothingCanBeReadBeforeSelecting() {
        assertArrayEquals(NdefTag.NOT_FOUND, NdefTag("https://a.example").reply(hex("00B0000002")))
    }

    @Test fun knowsWhenTheWholeLinkWasRead() {
        val tag = NdefTag("https://example.com/" + "a".repeat(100))
        assertFalse(tag.wasRead)
        read(tag)
        assertTrue(tag.wasRead)
        tag.reset()
        assertFalse(tag.wasRead)
    }

    @Test fun aReadThatStopsEarlyDoesNotCount() {
        val tag = NdefTag("https://example.com/" + "a".repeat(100))
        tag.reply(hex("00A4040007D276000085010100"))
        tag.reply(hex("00A4000C02E103"))
        tag.reply(hex("00B000000F"))
        tag.reply(hex("00A4000C02E104"))
        tag.reply(hex("00B0000002"))
        tag.reply(hex("00B000023B"))
        assertFalse(tag.wasRead)
    }

    @Test fun writingIsRefused() {
        assertArrayEquals(NdefTag.NOT_SUPPORTED, NdefTag("https://a.example").reply(hex("00D6000002FFFF")))
    }
}
