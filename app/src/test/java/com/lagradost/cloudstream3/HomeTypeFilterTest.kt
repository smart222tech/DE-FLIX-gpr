package com.lagradost.cloudstream3

import com.lagradost.cloudstream3.ui.home.HomeTypeFilter
import com.lagradost.cloudstream3.ui.home.HomeViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeTypeFilterTest {
    private class Card(override val name: String, override var type: TvType?) : SearchResponse {
        override val url = name
        override val apiName = "Test"
        override var posterUrl: String? = null
        override var posterHeaders: Map<String, String>? = null
        override var id: Int? = null
        override var quality: SearchQuality? = null
        override var score: Score? = null
    }

    private fun row(name: String, vararg types: TvType?) = HomeViewModel.ExpandableHomepageList(
        HomePageList(name, types.map { Card("$name $it", it) }), 1, false
    )

    private val rows = listOf(
        row("Mixed", TvType.Movie, TvType.TvSeries, TvType.Live, null),
        row("Movies", TvType.Movie, TvType.AnimeMovie),
    )

    private fun sizes(filter: HomeTypeFilter) =
        filter.apply(rows).map { it.list.name to it.list.list.size }

    @Test
    fun filtersCardsAndHidesEmptyRows() {
        assertEquals(listOf("Mixed" to 4, "Movies" to 2), sizes(HomeTypeFilter.All))
        assertEquals(listOf("Mixed" to 1, "Movies" to 2), sizes(HomeTypeFilter.Movies))
        assertEquals(listOf("Mixed" to 1), sizes(HomeTypeFilter.Series))
        assertEquals("The source must be unchanged", 4, rows[0].list.list.size)
    }

    @Test
    fun tabsNeedBothTypes() {
        assertTrue(HomeTypeFilter.isUseful(rows))
        assertFalse(HomeTypeFilter.isUseful(rows.drop(1)))
        assertFalse(HomeTypeFilter.isUseful(emptyList()))
    }
}
