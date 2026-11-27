package code.name.monkey.retromusic.service

import android.content.pm.PackageInfo
import android.content.pm.Signature
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import code.name.monkey.retromusic.model.Song
import code.name.monkey.retromusic.providers.MusicPlaybackQueueStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.stopKoin
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class MusicServiceRestoreTest {

    private val context = RuntimeEnvironment.getApplication()
    private val songs = listOf("Alpha", "Bravo", "Charlie").mapIndexed { i, title -> song(i + 1L, title) }

    @Before
    fun setUp() {
        // MusicService.onCreate reads the platform signature through PackageValidator.
        shadowOf(context.packageManager).installPackage(
            PackageInfo().apply {
                packageName = "android"
                @Suppress("DEPRECATION")
                signatures = arrayOf(Signature(byteArrayOf(1)))
            }
        )
    }

    @After
    fun tearDown() {
        // App.onCreate starts Koin for every test; it is global, so stop it between tests.
        stopKoin()
    }

    @Test
    fun savedPositionPastTheEndOfTheSavedQueueIsNotRestored() {
        // A one-song queue saved with a position from an older, longer queue (#2086).
        savedState(queue = songs.take(1), position = 13)

        val service = restoredService()

        assertEquals(1, service.playingQueue.size)
        assertEquals(0, service.position)
    }

    @Test
    fun savedPositionInsideTheSavedQueueIsRestored() {
        savedState(queue = songs, position = 2)

        val service = restoredService()

        assertEquals(2, service.position)
        assertEquals("Charlie", service.playingQueue[service.position].title)
    }

    private fun savedState(queue: List<Song>, position: Int) {
        MusicPlaybackQueueStore.getInstance(context).saveQueues(queue, queue)
        PreferenceManager.getDefaultSharedPreferences(context).edit {
            putInt(MusicService.SAVED_POSITION, position)
        }
    }

    // onCreate restores the saved queue on a background thread; wait until it has set a position.
    private fun restoredService(): MusicService {
        val service = Robolectric.buildService(MusicService::class.java).create().get()
        val deadline = System.currentTimeMillis() + 5_000
        while (service.position == -1 && System.currentTimeMillis() < deadline) {
            shadowOf(service.mainLooper).idle()
            Thread.sleep(10)
        }
        assertTrue("queue was not restored", service.position != -1)
        shadowOf(service.mainLooper).idle()
        return service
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
