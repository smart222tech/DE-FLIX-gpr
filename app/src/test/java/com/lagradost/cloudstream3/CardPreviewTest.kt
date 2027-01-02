package com.lagradost.cloudstream3

import com.lagradost.cloudstream3.ui.search.CardPreview
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.ExtractorLinkType
import com.lagradost.cloudstream3.utils.newExtractorLink
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CardPreviewTest {
    private fun link(
        quality: Int,
        type: ExtractorLinkType = ExtractorLinkType.VIDEO,
        name: String = "Trailer"
    ): ExtractorLink =
        runBlocking {
            newExtractorLink("", name, "https://example.com/$quality", type) {
                this.quality = quality
            }
        }

    private fun pick(vararg links: ExtractorLink) =
        CardPreview.pickTrailer(links.toList())?.quality

    @Test
    fun picksTheBestTrailerForASmallPanel() {
        assertEquals(720, pick(link(360), link(2160), link(720), link(1080)))
        assertEquals(1080, pick(link(2160), link(1080)))
        assertNull(pick(link(720, ExtractorLinkType.TORRENT)))
        assertNull(pick())
    }

    @Test
    fun prefersH264AtTheSameQuality() {
        val links = listOf("YouTube AV1" to 720, "YouTube H264" to 720, "YouTube H264" to 360)
            .map { (name, quality) -> link(quality, name = name) }
        val picked = CardPreview.pickTrailer(links)
        assertEquals("YouTube H264" to 720, picked?.name to picked?.quality)
    }
}
