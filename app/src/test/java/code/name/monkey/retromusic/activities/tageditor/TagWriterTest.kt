package code.name.monkey.retromusic.activities.tageditor

import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.audio.mp3.MP3File
import org.jaudiotagger.tag.FieldKey
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class TagWriterTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun addingLyricsToId3v1OnlyMp3KeepsTitleArtistAndAlbumInId3v2() {
        val file = id3v1OnlyMp3(title = "Song", artist = "Artist", album = "Album")

        val audioFile = AudioFileIO.read(file)
        audioFile.tagForWriting().setField(FieldKey.LYRICS, "la la la")
        audioFile.commit()

        val id3v2 = (AudioFileIO.read(file) as MP3File).iD3v2Tag
        assertEquals("la la la", id3v2.getFirst(FieldKey.LYRICS))
        assertEquals("Song", id3v2.getFirst(FieldKey.TITLE))
        assertEquals("Artist", id3v2.getFirst(FieldKey.ARTIST))
        assertEquals("Album", id3v2.getFirst(FieldKey.ALBUM))
    }

    @Test
    fun existingId3v2TagIsReusedAsIs() {
        val file = id3v1OnlyMp3(title = "Old", artist = "Artist", album = "Album")
        AudioFileIO.read(file).also {
            it.tagForWriting().setField(FieldKey.TITLE, "New")
            it.commit()
        }

        val audioFile = AudioFileIO.read(file)
        audioFile.tagForWriting().setField(FieldKey.LYRICS, "la")
        audioFile.commit()

        val id3v2 = (AudioFileIO.read(file) as MP3File).iD3v2Tag
        assertEquals("New", id3v2.getFirst(FieldKey.TITLE))
        assertEquals("la", id3v2.getFirst(FieldKey.LYRICS))
    }

    /** Silent MPEG-1 Layer III frames (128 kbit/s, 44.1 kHz) followed by a 128-byte ID3v1 tag. */
    private fun id3v1OnlyMp3(title: String, artist: String, album: String): File {
        val frameSize = 417
        val frame = ByteArray(frameSize).also {
            it[0] = 0xFF.toByte(); it[1] = 0xFB.toByte(); it[2] = 0x90.toByte(); it[3] = 0x00
        }
        fun field(value: String, length: Int) = value.toByteArray(Charsets.ISO_8859_1).copyOf(length)
        val id3v1 = "TAG".toByteArray() + field(title, 30) + field(artist, 30) + field(album, 30) +
            field("2020", 4) + field("", 30) + byteArrayOf(0xFF.toByte())
        return tmp.newFile("song.mp3").apply {
            writeBytes((1..40).flatMap { frame.asList() }.toByteArray() + id3v1)
        }
    }
}
