package dev.anon.novatv.core.update

import java.io.File
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UpdateDownloadTest {

    @Test fun `hash tutmayinca dosya silinir`() = runTest {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("apk-bytes"))
        server.start()
        val target = File.createTempFile("nova", ".apk")
        val info = UpdateInfo("0.1.1", "", "m.apk", server.url("/m.apk").toString(), 9, null)
        val result = runCatching {
            UpdateDownloader(OkHttpClient()).fetch(
                info,
                target,
                "0000000000000000000000000000000000000000000000000000000000000000  m.apk",
            )
        }
        assertTrue(result.isFailure)
        assertFalse(target.exists())
        server.shutdown()
    }

    @Test fun `sums satiri bulunur`() {
        val sums = "abc123  NovaTV-Mobil-0.1.1-release.apk\n"
        assertEquals("abc123", Sha256.expected(sums, "NovaTV-Mobil-0.1.1-release.apk"))
        assertNull(Sha256.expected(sums, "baska.apk"))
    }
}
