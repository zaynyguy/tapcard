package dev.zaynyguy.tapcard.nfc

import android.content.Context
import android.nfc.cardemulation.HostApduService
import android.os.Bundle

/** Android calls this when another phone or reader taps this one. */
class TagService : HostApduService() {
    private var tag: NdefTag? = null

    override fun processCommandApdu(commandApdu: ByteArray, extras: Bundle?): ByteArray {
        val current = tag ?: NdefTag(savedLink(this)).also { tag = it }
        val readBefore = current.wasRead
        val reply = current.reply(commandApdu)
        if (current.wasRead && !readBefore) onTap?.invoke(true)
        return reply
    }

    override fun onDeactivated(reason: Int) {
        if (tag?.wasRead == false) onTap?.invoke(false)
        tag = null // the next tap reads the latest saved link
    }

    companion object {
        /** Set by the open Send screen: true when a phone has read the whole link, false when it left too soon. */
        var onTap: ((Boolean) -> Unit)? = null

        private const val PREFS = "card"
        private const val KEY = "link"
        private const val DEFAULT = "https://example.com"

        fun savedLink(context: Context): String =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, DEFAULT) ?: DEFAULT

        fun saveLink(context: Context, link: String) =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, link).apply()
    }
}
