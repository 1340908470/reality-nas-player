package com.therealityteam.videoplayer.ui.library

import com.therealityteam.videoplayer.data.model.MediaItem
import com.therealityteam.videoplayer.data.model.ScrapeStatus

/** Pure local selection. A date-stable order keeps the target still while someone reaches for it. */
data class FeaturedLibrary(val spotlight: List<MediaGroup>, val shelves: List<Shelf>) {
    data class Shelf(val section: LibSection, val cards: List<MediaGroup>)

    companion object {
        private const val LIMIT = 18

        fun of(groups: List<MediaGroup>, day: Long, showAdult: Boolean): FeaturedLibrary {
            val live = groups.asSequence()
                .filter { it.items.isNotEmpty() && (showAdult || it.category != LibCategory.ADULT) }
                .distinctBy { it.key }
                .map { g -> g to g.items.maxOf { it.addedAt } }
                .sortedByDescending { it.second }.map { it.first }.toList()
            val ranked = live.filterNot { it.category == LibCategory.ADULT || it.category == LibCategory.PERSONAL }
                .ifEmpty { live }
                .sortedWith(compareByDescending<MediaGroup> {
                    when {
                        it.backdropPath != null -> 3
                        it.posterPath != null -> 2
                        it.representative.scrapeStatus == ScrapeStatus.MATCHED -> 1
                        else -> 0
                    }
                }.thenBy { (it.key + "/" + day).hashCode() * -1640531527 })
            val shelves = buildList {
                if (live.isNotEmpty()) add(Shelf(LibSection.ALL, live.take(LIMIT)))
                val fav = live.filter { it.items.any(MediaItem::favorite) }
                if (fav.isNotEmpty()) add(Shelf(LibSection.FAVORITES, fav.take(LIMIT)))
                val perCategory = live.groupBy { it.category }
                for (section in LibSection.entries) {
                    val category = section.category ?: continue
                    val rows = perCategory[category].orEmpty()
                    if (rows.isNotEmpty() && (rows.size != live.size || rows.size > LIMIT)) {
                        add(Shelf(section, rows.sortedByDescending { it.year ?: 0 }.take(LIMIT)))
                    }
                }
            }
            return FeaturedLibrary(ranked.take(5), shelves)
        }

        fun start(group: MediaGroup): MediaItem =
            DetailPlay.choose(group.items.sortedBy { EpisodeNaming.sortKey(it, group.numberedRun) },
                group.numberedRun, group.seasonal)?.item ?: group.representative
    }
}
