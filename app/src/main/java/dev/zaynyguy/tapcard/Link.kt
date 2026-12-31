package dev.zaynyguy.tapcard

/** Turns what a person types into a link a phone can open, or null if it cannot. */
fun toLink(typed: String): String? {
    val text = typed.trim()
    val scheme = listOf("https://", "http://", "tel:", "mailto:").firstOrNull { text.startsWith(it, ignoreCase = true) }
    if (scheme != null) {
        val rest = text.substring(scheme.length)
        return if (rest.isEmpty() || rest.any { it.isWhitespace() }) null else scheme + rest
    }
    if (Regex("""\+?[0-9 ()-]{6,}""").matches(text)) {
        val number = text.filter { it.isDigit() || it == '+' }
        return if (number.length >= 6) "tel:$number" else null
    }
    if (text.any { it.isWhitespace() }) return null
    if (Regex("""[^@/]+@[^@/]+\.[^@/]+""").matches(text)) return "mailto:$text"
    return if (Regex("""[\p{L}\p{N}-]+(\.[\p{L}\p{N}-]+)*\.\p{L}{2,}([/?#].*)?""").matches(text)) "https://$text" else null
}

/** A link from another phone is only opened if it is one of the kinds tapcard sends. */
fun canOpen(link: String): Boolean =
    listOf("https://", "http://", "tel:", "mailto:").any { link.startsWith(it, ignoreCase = true) && link.length > it.length }
