package dev.zaynyguy.tapcard.nfc

/**
 * A read-only NFC Forum Type 4 tag holding one link. Plain Kotlin, so it can be tested without a phone.
 * The reader selects the application, then the capability file (E103), then the data file (E104), and reads them.
 */
class NdefTag(link: String) {
    private val file: ByteArray
    private val capability: ByteArray
    private var appSelected = false
    private var selected: ByteArray? = null

    /** True once the reader has the whole link. What it does with it is then up to that phone. */
    var wasRead = false
        private set

    init {
        val message = uriRecord(link)
        require(message.size <= MAX_MESSAGE) { "Link is too long" }
        file = byteArrayOf((message.size shr 8).toByte(), message.size.toByte()) + message
        capability = bytes(
            0x00, 0x0F, 0x20,        // length 15, mapping version 2.0
            0x00, 0x3B, 0x00, 0x34,  // largest read and write in one command
            0x04, 0x06, 0xE1, 0x04,  // one NDEF file, id E104
            file.size shr 8, file.size and 0xFF,
            0x00, 0xFF,              // anyone may read, nobody may write
        )
    }

    fun reply(command: ByteArray): ByteArray {
        if (command.size < 4 || command[0] != 0.toByte()) return NOT_SUPPORTED
        return when (command[1].toInt() and 0xFF) {
            0xA4 -> select(command)
            0xB0 -> read(command)
            else -> NOT_SUPPORTED
        }
    }

    fun reset() {
        appSelected = false
        selected = null
        wasRead = false
    }

    private fun select(c: ByteArray): ByteArray {
        if (c.size < 5) return NOT_FOUND
        val length = c[4].toInt() and 0xFF
        if (c.size < 5 + length) return NOT_FOUND
        val id = c.copyOfRange(5, 5 + length)
        if (c[2] == 0x04.toByte()) {
            appSelected = id.contentEquals(AID)
            selected = null
            return if (appSelected) OK else NOT_FOUND
        }
        if (!appSelected) return NOT_FOUND
        selected = when {
            id.contentEquals(bytes(0xE1, 0x03)) -> capability
            id.contentEquals(bytes(0xE1, 0x04)) -> file
            else -> null
        }
        return if (selected != null) OK else NOT_FOUND
    }

    private fun read(c: ByteArray): ByteArray {
        val data = selected ?: return NOT_FOUND
        if (c.size < 5) return NOT_SUPPORTED
        val offset = ((c[2].toInt() and 0xFF) shl 8) or (c[3].toInt() and 0xFF)
        if (offset >= data.size) return BAD_OFFSET
        val wanted = (c[4].toInt() and 0xFF).let { if (it == 0) 256 else it }
        val end = minOf(data.size, offset + wanted)
        if (data === file && end == data.size) wasRead = true
        return data.copyOfRange(offset, end) + OK
    }

    companion object {
        const val MAX_MESSAGE = 1024
        val OK = bytes(0x90, 0x00)
        val NOT_FOUND = bytes(0x6A, 0x82)
        val BAD_OFFSET = bytes(0x6B, 0x00)
        val NOT_SUPPORTED = bytes(0x6D, 0x00)
        private val AID = bytes(0xD2, 0x76, 0x00, 0x00, 0x85, 0x01, 0x01)

        // The standard short forms for the start of a link.
        private val PREFIXES = listOf("https://www." to 2, "http://www." to 1, "https://" to 4, "http://" to 3, "tel:" to 5, "mailto:" to 6)

        fun uriRecord(link: String): ByteArray {
            val (prefix, code) = PREFIXES.firstOrNull { link.startsWith(it.first) } ?: ("" to 0)
            val payload = byteArrayOf(code.toByte()) + link.removePrefix(prefix).toByteArray(Charsets.UTF_8)
            val n = payload.size
            val header = if (n < 256) bytes(0xD1, 0x01, n, 0x55)
            else bytes(0xC1, 0x01, 0, 0, n shr 8, n and 0xFF, 0x55)
            return header + payload
        }

        private fun bytes(vararg v: Int) = ByteArray(v.size) { v[it].toByte() }
    }
}
