package code.name.monkey.retromusic.service

import android.content.pm.PackageInfo
import android.content.pm.Signature
import androidx.preference.PreferenceManager
import code.name.monkey.retromusic.model.Song
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.stopKoin
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class MusicServiceShuffleTest {

    private lateinit var service: MusicService
    private val songs = listOf("Alpha", "Bravo", "Charlie", "Delta", "Echo", "Foxtrot")
        .mapIndexed { i, title -> song(i + 1L, title) }

    @Before
    fun setUp() {
        // MusicService.onCreate reads the platform signature through PackageValidator.
        shadowOf(RuntimeEnvironment.getApplication().packageManager).installPackage(
            PackageInfo().apply {
                packageName = "android"
                @Suppress("DEPRECATION")
                signatures = arrayOf(Signature(byteArrayOf(1)))
            }
        )
        service = Robolectric.buildService(MusicService::class.java).create().get()
        service.addSongs(songs)
        service.position = 3 // Delta, as if it was tapped with shuffle off
    }

    @After
    fun tearDown() {
        // App.onCreate starts Koin for every test; it is global, so stop it between tests.
        stopKoin()
    }

    @Test
    fun turningShuffleOnSavesTheCurrentSongsNewPosition() {
        service.setShuffleMode(MusicService.SHUFFLE_MODE_SHUFFLE)

        // The queue is saved here; the position must be saved with it, or a restart
        // applies the old index to the new queue and another song becomes current (#2085).
        assertEquals("Delta", service.playingQueue[savedPosition()].title)
    }

    @Test
    fun turningShuffleOffSavesTheCurrentSongsOriginalPosition() {
        service.setShuffleMode(MusicService.SHUFFLE_MODE_SHUFFLE)
        service.setShuffleMode(MusicService.SHUFFLE_MODE_NONE)

        assertEquals(3, savedPosition())
        assertEquals("Delta", service.playingQueue[savedPosition()].title)
    }

    private fun savedPosition(): Int {
        shadowOf(service.mainLooper).idle()
        return PreferenceManager.getDefaultSharedPreferences(service)
            .getInt(MusicService.SAVED_POSITION, -1)
    }

    private fun song(id: Long, title: String) = Song(
        id = id,
        title = title,
        trackNumber = id.toInt(),
        year = 0,
        duration = 1000,
        data = "/music/$title.mp3",
        dateModified = 0,
        albumId = 1,
        albumName = "",
        artistId = 1,
        artistName = "",
        composer = null,
        albumArtist = null
    )
}
