package dev.zaynyguy.tapcard

import android.app.Activity
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.cardemulation.CardEmulation
import android.nfc.tech.Ndef
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import dev.zaynyguy.tapcard.nfc.NdefTag
import dev.zaynyguy.tapcard.nfc.TagService

private val INK = Color.parseColor("#161B26")
private val PANEL = Color.parseColor("#232A39")
private val MUTED = Color.parseColor("#98A1B3")
private val ACCENT = Color.parseColor("#E4572E")
private val GOOD = Color.parseColor("#3DCB84")

/** One screen with two modes: send what is saved, or receive from another phone. */
class MainActivity : Activity() {
    private lateinit var shared: TextView
    private lateinit var status: TextView
    private lateinit var input: EditText
    private lateinit var sendTab: TextView
    private lateinit var receiveTab: TextView
    private lateinit var sendPage: LinearLayout
    private lateinit var receivePage: LinearLayout
    private lateinit var received: TextView
    private lateinit var open: TextView
    private var receiving = false
    private var receivedLink: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = INK
        window.navigationBarColor = INK

        shared = label("", 20f, Color.WHITE).apply { setTypeface(typeface, Typeface.BOLD); maxLines = 4 }
        status = label("", 14f, MUTED)
        input = EditText(this).apply {
            hint = "Link, phone number or email"
            setHintTextColor(MUTED)
            setTextColor(Color.WHITE)
            textSize = 16f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            background = box(PANEL)
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = box(ACCENT)
            setPadding(dp(22), dp(22), dp(22), dp(26))
            addView(label("SHARING NOW", 12f, Color.parseColor("#FFD9CE")))
            addView(shared, spaced(10))
            addView(label("Hold the other phone to the back of this one.", 14f, Color.WHITE), spaced(18))
            addView(label("iPhone: touch its top edge here, with its screen on and camera closed.", 14f, Color.WHITE), spaced(6))
        }

        sendPage = column().apply {
            addView(card, spaced(20))
            addView(label("Change it", 14f, MUTED), spaced(28))
            addView(input, spaced(8))
            addView(button("Paste", PANEL) { paste() }, spaced(10))
            addView(button("Share this", ACCENT) { save() }, spaced(10))
        }

        received = label("", 20f, Color.WHITE).apply { setTypeface(typeface, Typeface.BOLD) }
        open = button("Open", GOOD) { openReceived() }.apply { visibility = View.GONE }
        receivePage = column().apply {
            val box = column().apply {
                background = box(PANEL)
                setPadding(dp(22), dp(22), dp(22), dp(26))
                addView(label("RECEIVING", 12f, MUTED))
                addView(received, spaced(10))
                addView(label("The other phone should be on Send. Hold them back to back.", 14f, Color.WHITE), spaced(18))
            }
            addView(box, spaced(20))
            addView(open, spaced(10))
        }

        sendTab = button("Send", PANEL) { setMode(false) }
        receiveTab = button("Receive", PANEL) { setMode(true) }
        val tabs = LinearLayout(this).apply {
            addView(sendTab, LinearLayout.LayoutParams(0, -2, 1f))
            addView(receiveTab, LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = dp(10) })
        }

        val page = column().apply {
            setPadding(dp(24), dp(32), dp(24), dp(24))
            addView(label("tapcard", 30f, Color.WHITE).apply {
                setTypeface(typeface, Typeface.BOLD)
                val logo = getDrawable(R.mipmap.icon)
                logo?.setBounds(0, 0, dp(44), dp(44))
                setCompoundDrawables(logo, null, null, null)
                compoundDrawablePadding = dp(12)
                gravity = Gravity.CENTER_VERTICAL
            })
            addView(tabs, spaced(20))
            addView(sendPage)
            addView(receivePage)
            addView(status, spaced(16))
        }
        setContentView(ScrollView(this).apply { setBackgroundColor(INK); isFillViewport = true; addView(page) })
        show(TagService.savedLink(this))
        receiving = savedInstanceState?.getBoolean("receiving") ?: false
        received.text = "Waiting for a tap…"
        paint()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("receiving", receiving)
    }

    private fun setMode(receive: Boolean) {
        if (receive == receiving) return
        stopRadio()
        receiving = receive
        receivedLink = null
        received.text = "Waiting for a tap…"
        open.visibility = View.GONE
        say("", MUTED)
        paint()
        startRadio()
    }

    private fun paint() {
        sendPage.visibility = if (receiving) View.GONE else View.VISIBLE
        receivePage.visibility = if (receiving) View.VISIBLE else View.GONE
        sendTab.background = box(if (receiving) PANEL else ACCENT)
        receiveTab.background = box(if (receiving) ACCENT else PANEL)
    }

    /** Called on a background thread when the other phone is in range. */
    private fun read(tag: Tag) {
        val link = try {
            Ndef.get(tag)?.cachedNdefMessage?.records?.firstOrNull()?.toUri()?.toString()
        } catch (e: RuntimeException) {
            null
        }
        runOnUiThread {
            if (!receiving) return@runOnUiThread
            if (link == null || !canOpen(link)) {
                say("Nothing to receive there. Is the other phone on Send?", ACCENT)
            } else {
                receivedLink = link
                received.text = link
                open.visibility = View.VISIBLE
                say("Received. Check it before you open it.", GOOD)
            }
        }
    }

    private fun openReceived() {
        val link = receivedLink ?: return
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link).normalizeScheme()))
        } catch (e: android.content.ActivityNotFoundException) {
            say("No app on this phone can open that.", ACCENT)
        }
    }

    private fun save() {
        val link = toLink(input.text.toString())
        when {
            link == null -> say("That is not a link, number or email.", ACCENT)
            NdefTag.uriRecord(link).size > NdefTag.MAX_MESSAGE -> say("That is too long.", ACCENT)
            else -> {
                TagService.saveLink(this, link)
                show(link)
                input.setText("")
                input.clearFocus()
                (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                    .hideSoftInputFromWindow(input.windowToken, 0)
                say("Saved.", GOOD)
            }
        }
    }

    private fun paste() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = clipboard.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this)
        if (text.isNullOrBlank()) say("Nothing to paste.", MUTED) else input.setText(text.toString().trim())
    }

    private fun show(link: String) {
        shared.text = link.removePrefix("tel:").removePrefix("mailto:").removePrefix("https://")
    }

    private fun say(message: String, color: Int) {
        status.text = message
        status.setTextColor(color)
    }

    override fun onResume() {
        super.onResume()
        startRadio()
    }

    override fun onPause() {
        stopRadio()
        super.onPause()
    }

    // Receive reads the other phone and stops this one acting as a tag. Send does the opposite, and takes
    // the tap even if another app uses the same tag id.
    private fun startRadio() {
        val adapter = NfcAdapter.getDefaultAdapter(this)
        if (adapter == null || !adapter.isEnabled) {
            say("Turn NFC on in the phone's settings.", ACCENT)
            return
        }
        if (receiving) {
            val flags = NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B
            adapter.enableReaderMode(this, NfcAdapter.ReaderCallback { read(it) }, flags, null)
        } else {
            CardEmulation.getInstance(adapter).setPreferredService(this, ComponentName(this, TagService::class.java))
            setListenOnly(adapter, true)
            TagService.onTap = { complete ->
                if (complete) say("Link read. On an iPhone, tap the notification that appears.", GOOD)
                else say("A phone connected but left too soon. Hold it still.", ACCENT)
            }
        }
    }

    private fun stopRadio() {
        val adapter = NfcAdapter.getDefaultAdapter(this) ?: return
        if (receiving) {
            adapter.disableReaderMode(this)
        } else {
            TagService.onTap = null
            setListenOnly(adapter, false)
            CardEmulation.getInstance(adapter).unsetPreferredService(this)
        }
    }

    /** While sending, stop this phone looking for tags itself, which can get in the way of an iPhone. Android 15+. */
    private fun setListenOnly(adapter: NfcAdapter, on: Boolean) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
        try {
            if (on) adapter.setDiscoveryTechnology(this, NfcAdapter.FLAG_READER_DISABLE, NfcAdapter.FLAG_LISTEN_KEEP)
            else adapter.resetDiscoveryTechnology(this)
        } catch (e: RuntimeException) {
            // Sending still works without this.
        }
    }

    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun box(color: Int) = GradientDrawable().apply { setColor(color); setCornerRadius(dp(16).toFloat()) }

    private fun label(value: String, size: Float, color: Int) =
        TextView(this).apply { text = value; textSize = size; setTextColor(color) }

    private fun button(value: String, color: Int, action: () -> Unit) = label(value, 16f, Color.WHITE).apply {
        gravity = Gravity.CENTER
        setTypeface(typeface, Typeface.BOLD)
        background = box(color)
        setPadding(dp(16), dp(16), dp(16), dp(16))
        isClickable = true
        isFocusable = true
        setOnClickListener { _: View -> action() }
    }

    private fun spaced(top: Int) = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(top) }
}
