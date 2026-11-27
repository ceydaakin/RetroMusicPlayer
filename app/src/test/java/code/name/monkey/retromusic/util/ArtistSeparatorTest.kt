package code.name.monkey.retromusic.util

import org.junit.Assert.assertEquals
import org.junit.Test

class ArtistSeparatorTest {

    @Test
    fun splitsFeaturedArtistInParentheses() {
        assertEquals(listOf("Artist", "Guest"), ArtistSeparator.split("Artist (ft. Guest)"))
        assertEquals(listOf("Artist", "Guest"), ArtistSeparator.split("Artist (feat. Guest)"))
    }

    @Test
    fun splitsFeaturedArtistInSquareBrackets() {
        assertEquals(listOf("Artist", "Guest"), ArtistSeparator.split("Artist [feat. Guest]"))
    }

    @Test
    fun splitsSeveralFeaturedArtistsInParentheses() {
        assertEquals(
            listOf("Artist", "Guest1", "Guest2"),
            ArtistSeparator.split("Artist (feat. Guest1, Guest2)")
        )
    }

    @Test
    fun keepsBalancedParenthesesInNames() {
        assertEquals(listOf("Artist (UK)"), ArtistSeparator.split("Artist (UK)"))
        assertEquals(listOf("Artist (UK)", "Guest"), ArtistSeparator.split("Artist (UK) feat. Guest"))
    }

    @Test
    fun splitsPlainSeparators() {
        assertEquals(listOf("Artist", "Guest"), ArtistSeparator.split("Artist ft. Guest"))
        assertEquals(listOf("A", "B", "C"), ArtistSeparator.split("A, B; C"))
        assertEquals(listOf("A", "B"), ArtistSeparator.split("A / B"))
        assertEquals(listOf("AC/DC"), ArtistSeparator.split("AC/DC"))
        assertEquals(emptyList<String>(), ArtistSeparator.split(null))
    }
}
