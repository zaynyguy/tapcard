package dev.zaynyguy.tapcard.nfc

import android.content.Context
import android.nfc.cardemulation.HostApduService
import android.os.Bundle

/** Android calls this when another phone or reader taps this one. */
class TagService : HostApduService() {
    private var tag: NdefTag? = null

    override fun processCommandApdu(commandApdu: ByteArray, extras: Bundle?): ByteArray {
        val current = tag ?: NdefTag(savedLink(this)).also { tag = it }
        return current.reply(commandApdu)
    }

    override fun onDeactivated(reason: Int) {
        tag = null // the next tap reads the latest saved link
    }

    companion object {
        private const val PREFS = "card"
        private const val KEY = "link"
        private const val DEFAULT = "https://example.com"

        fun savedLink(context: Context): String =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, DEFAULT) ?: DEFAULT

        fun saveLink(context: Context, link: String) =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, link).apply()
    }
}
