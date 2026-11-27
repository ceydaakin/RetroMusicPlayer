package code.name.monkey.retromusic.util

/**
 * Utility for splitting multi-artist strings into individual artist names.
 * 
 * Handles common separators used in audio tags like "/", ";", ",", "feat.", "ft."
 */
object ArtistSeparator {

    /**
     * Array of separators commonly used to delimit multiple artists in metadata.
     */
    val SEPARATORS: Array<String> = arrayOf("/", ";", ",", "feat.", "ft.")

    // A "/" only separates artists when it has whitespace around it ("A / B").
    // Without spaces it is usually part of a name, like "AC/DC" or "K/DA".
    // "Artist (feat. Guest)": an opening bracket right before "feat."/"ft." belongs to
    // the separator, and the closing bracket is dropped in [dropUnmatchedClosingBracket].
    private val regex = SEPARATORS.joinToString("|") {
        when (it) {
            "/" -> "\\s+/\\s+"
            "feat.", "ft." -> "[(\\[]?\\s*" + Regex.escape(it)
            else -> Regex.escape(it)
        }
    }.toRegex(RegexOption.IGNORE_CASE)

    /**
     * Splits artist names by common separators.
     * 
     * Examples:
     * - `"Artist1 / Artist2"` → `["Artist1", "Artist2"]`
     * - `"AC/DC"` → `["AC/DC"]`
     * - `"Artist1 feat. Artist2"` → `["Artist1", "Artist2"]`
     * - `"Artist1, Artist2, Artist3"` → `["Artist1", "Artist2", "Artist3"]`
     * 
     * @param artistString The artist name(s) to split
     * @return List of individual artist names, trimmed and deduplicated. 
     *         Returns empty list if input is null or empty.
     */
    fun split(artistString: String?): List<String> {
        if (artistString.isNullOrEmpty()) {
            return emptyList()
        }

        return artistString.split(regex)
            .map { dropUnmatchedClosingBracket(it.trim()) }
            .filter { it.isNotEmpty() }
            .distinct()
    }

    private fun dropUnmatchedClosingBracket(name: String): String {
        val last = name.lastOrNull() ?: return name
        val open = when (last) {
            ')' -> '('
            ']' -> '['
            else -> return name
        }
        return if (name.count { it == open } < name.count { it == last }) {
            name.dropLast(1).trim()
        } else {
            name
        }
    }
}
