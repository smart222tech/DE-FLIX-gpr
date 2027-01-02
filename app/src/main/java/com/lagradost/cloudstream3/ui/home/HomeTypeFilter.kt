package com.lagradost.cloudstream3.ui.home

import androidx.annotation.StringRes
import com.lagradost.cloudstream3.R
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.TvType

/** The tabs on the TV homepage, decides which cards are shown */
enum class HomeTypeFilter(@StringRes val title: Int, private val types: Set<TvType>?) {
    All(R.string.all, null),
    Movies(R.string.movies, setOf(TvType.Movie, TvType.AnimeMovie)),
    Series(
        R.string.tv_series,
        setOf(TvType.TvSeries, TvType.Anime, TvType.OVA, TvType.Cartoon, TvType.AsianDrama)
    ),
    Documentaries(R.string.documentaries, setOf(TvType.Documentary));

    fun matches(card: SearchResponse): Boolean = types == null || card.type in types

    /** Removes the cards of other types, and the rows that end up empty */
    fun apply(
        rows: Collection<HomeViewModel.ExpandableHomepageList>
    ): List<HomeViewModel.ExpandableHomepageList> = rows.map { row ->
        row.copy(list = row.list.copy(list = row.list.list.filter(::matches).toMutableList()))
    }.filter { this == All || it.list.list.isNotEmpty() }

    companion object {
        /** The tabs with something in them, empty when there is nothing to choose between */
        fun available(
            rows: Collection<HomeViewModel.ExpandableHomepageList>
        ): List<HomeTypeFilter> {
            val cards = rows.flatMap { it.list.list }
            val tabs = entries.filter { it == All || cards.any(it::matches) }
            return if (tabs.size > 2) tabs else emptyList()
        }
    }
}
