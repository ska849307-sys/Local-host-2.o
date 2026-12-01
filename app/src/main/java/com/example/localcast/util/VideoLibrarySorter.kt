package com.example.localcast.util

import com.example.localcast.model.MediaItem

/**
 * Sorting modes for the Video Library on both TV and Mobile.
 * Default is [A_TO_Z], which applies smart natural A-to-Z ordering with
 * automatic Season & Episode detection so series episodes never play out of order.
 */
enum class VideoSortOrder(
    val key: String,
    val label: String,
    val shortLabel: String
) {
    A_TO_Z("a_to_z", "A → Z (Season & Ep)", "A-Z"),
    Z_TO_A("z_to_a", "Z → A", "Z-A"),
    RECENT("recent", "Recent", "Recent");

    fun next(): VideoSortOrder = when (this) {
        A_TO_Z -> Z_TO_A
        Z_TO_A -> RECENT
        RECENT -> A_TO_Z
    }

    companion object {
        fun fromKey(key: String?): VideoSortOrder =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: A_TO_Z
    }
}

data class SeriesEpisodeInfo(
    val normalizedSeriesTitle: String,
    val season: Int?,
    val episode: Int?,
    val badgeLabel: String?
) {
    val isEpisodic: Boolean get() = episode != null
}

/**
 * Smart Video Library sorter that handles:
 * 1. Natural A-to-Z ordering (`2` before `10`, case-insensitive).
 * 2. Series Season & Episode grouping and numeric ordering:
 *    - `S01E01`, `S1E10`, `S01.E02`, `S01 - EP03`, `S2 E05`
 *    - `Season 1 Episode 2`, `Season.02.Ep.10`
 *    - `1x02`, `02x12`
 *    - `Episode 5`, `Ep 03`, `EP12`, `E04`
 *    - Anime dash numbering: `[AnimeDubHindi] Blue Lock - 01 [1080p].mkv`
 * 3. Strips leading release-group tags (`[AnimeDubHindi]`, `[BollyFlix]`, `{Hindi}`)
 *    when deriving the alphabetical sort key so episodes of the same show always stay together.
 */
object VideoLibrarySorter {

    private val EXTENSION_REGEX = Regex("\\.[A-Za-z0-9]{2,5}$")
    private val LEADING_BRACKETS_REGEX = Regex("^(?:\\s*(?:\\[[^\\]]*]|\\([^)]*\\)|\\{[^}]*\\})\\s*)+")
    private val MULTI_SPACE_REGEX = Regex("[._\\s]+")
    private val TRAILING_SEP_REGEX = Regex("[\\s\\-_.:,;|/\\\\]+$")

    // Pattern 1: S01E02 / S1.E10 / S01 - EP03 / S02_E04
    private val S_E_REGEX = Regex(
        "(?i)(?:^|[\\s._\\-\\[(])S(?:eason)?[\\s._\\-]*0?(\\d{1,3})[\\s._\\-]*(?:E|Ep|Episode)[\\s._\\-]*0?(\\d{1,4})(?:\\b|[^\\d])"
    )

    // Pattern 2: 1x02 / 02x14
    private val X_FORMAT_REGEX = Regex(
        "(?i)(?:^|[\\s._\\-\\[(])0?(\\d{1,2})x0?(\\d{1,4})(?:\\b|[^\\d])"
    )

    // Pattern 3: Standalone Season (e.g. Season 2, S02)
    private val SEASON_ONLY_REGEX = Regex(
        "(?i)(?:^|[\\s._\\-\\[(])(?:Season[\\s._\\-]*0?(\\d{1,3})|S0?(\\d{1,2}))(?=[\\s._\\-\\])]|$)"
    )

    // Pattern 4: Standalone Episode (e.g. Episode 05, Ep.12, EP 3, E04)
    private val EPISODE_ONLY_REGEX = Regex(
        "(?i)(?:^|[\\s._\\-\\[(])(?:Episode|Ep\\.?|E)[\\s._\\-]*0?(\\d{1,4})(?=[\\s._\\-\\])]|$)"
    )

    // Pattern 5: Anime dash episode number ("Title - 01 [1080p]" or "Title - 12 (Hindi)")
    private val ANIME_DASH_EP_REGEX = Regex(
        "(?:\\s+-\\s+|\\s+#)0?(\\d{1,4})(?:v\\d)?(?=[\\s._\\-\\[(]|$)"
    )

    private val IGNORED_NUMBERS = setOf(240, 360, 480, 720, 1080, 1440, 2160, 4320)

    fun extractSeriesInfo(fileName: String): SeriesEpisodeInfo {
        val withoutExt = fileName.trim().replace(EXTENSION_REGEX, "")
        val strippedLeading = withoutExt.replace(LEADING_BRACKETS_REGEX, "").ifBlank { withoutExt }

        var season: Int? = null
        var episode: Int? = null
        var titleCutIndex = strippedLeading.length

        val seMatch = S_E_REGEX.find(strippedLeading)
        if (seMatch != null) {
            season = seMatch.groupValues[1].toIntOrNull()
            episode = seMatch.groupValues[2].toIntOrNull()
            titleCutIndex = seMatch.range.first
        } else {
            val xMatch = X_FORMAT_REGEX.find(strippedLeading)
            if (xMatch != null) {
                season = xMatch.groupValues[1].toIntOrNull()
                episode = xMatch.groupValues[2].toIntOrNull()
                titleCutIndex = xMatch.range.first
            } else {
                val epMatch = EPISODE_ONLY_REGEX.find(strippedLeading)
                if (epMatch != null) {
                    val epNum = epMatch.groupValues[1].toIntOrNull()
                    if (epNum != null && !isLikelyResolutionOrYear(epNum)) {
                        episode = epNum
                        titleCutIndex = epMatch.range.first
                    }
                } else {
                    val dashMatch = ANIME_DASH_EP_REGEX.find(strippedLeading)
                    if (dashMatch != null) {
                        val epNum = dashMatch.groupValues[1].toIntOrNull()
                        if (epNum != null && !isLikelyResolutionOrYear(epNum)) {
                            episode = epNum
                            titleCutIndex = dashMatch.range.first
                        }
                    }
                }

                val seasonMatch = SEASON_ONLY_REGEX.find(strippedLeading)
                if (seasonMatch != null) {
                    val sNum = (seasonMatch.groupValues[1].ifEmpty { seasonMatch.groupValues[2] }).toIntOrNull()
                    if (sNum != null && sNum in 0..99) {
                        season = sNum
                        if (seasonMatch.range.first < titleCutIndex) {
                            titleCutIndex = seasonMatch.range.first
                        }
                    }
                }
            }
        }

        val rawSeriesTitle = if (titleCutIndex > 0 && (season != null || episode != null)) {
            strippedLeading.substring(0, titleCutIndex)
        } else {
            strippedLeading
        }

        val normalizedTitle = rawSeriesTitle
            .replace(MULTI_SPACE_REGEX, " ")
            .replace(TRAILING_SEP_REGEX, "")
            .trim()
            .ifBlank { strippedLeading.replace(MULTI_SPACE_REGEX, " ").trim() }
            .lowercase()

        val badge = when {
            season != null && episode != null -> "S%02d • E%02d".format(season, episode)
            episode != null -> "EP %02d".format(episode)
            season != null -> "S%02d".format(season)
            else -> null
        }

        return SeriesEpisodeInfo(
            normalizedSeriesTitle = normalizedTitle,
            season = season,
            episode = episode,
            badgeLabel = badge
        )
    }

    fun formatBadge(fileName: String): String? = extractSeriesInfo(fileName).badgeLabel

    fun sort(items: List<MediaItem>, order: VideoSortOrder): List<MediaItem> {
        if (items.size <= 1 || order == VideoSortOrder.RECENT) return items

        // Precompute metadata once per item for fast O(N log N) sorting
        val annotated = items.map { item ->
            item to extractSeriesInfo(item.name)
        }

        val ascComparator = Comparator<Pair<MediaItem, SeriesEpisodeInfo>> { (itemA, infoA), (itemB, infoB) ->
            // 1. Alphabetical (natural) by normalized series / movie title
            val titleCmp = compareNatural(infoA.normalizedSeriesTitle, infoB.normalizedSeriesTitle)
            if (titleCmp != 0) return@Comparator titleCmp

            // 2. If both belong to the same title and have season/episode info, sort numerically by Season then Episode
            val hasEpInfoA = infoA.season != null || infoA.episode != null
            val hasEpInfoB = infoB.season != null || infoB.episode != null
            if (hasEpInfoA && hasEpInfoB) {
                val seasonA = infoA.season ?: 1
                val seasonB = infoB.season ?: 1
                if (seasonA != seasonB) return@Comparator seasonA.compareTo(seasonB)

                val epA = infoA.episode ?: Int.MAX_VALUE
                val epB = infoB.episode ?: Int.MAX_VALUE
                if (epA != epB) return@Comparator epA.compareTo(epB)
            } else if (hasEpInfoA != hasEpInfoB) {
                // Keep plain title/movie before or after consistently
                return@Comparator if (hasEpInfoA) 1 else -1
            }

            // 3. Natural alphanumeric comparison on full filename as deterministic tie-breaker
            val nameCmp = compareNatural(itemA.name.lowercase(), itemB.name.lowercase())
            if (nameCmp != 0) return@Comparator nameCmp

            itemA.id.compareTo(itemB.id)
        }

        val finalComparator = when (order) {
            VideoSortOrder.A_TO_Z -> ascComparator
            VideoSortOrder.Z_TO_A -> ascComparator.reversed()
            VideoSortOrder.RECENT -> return items
        }

        return annotated.sortedWith(finalComparator).map { it.first }
    }

    /**
     * Natural alphanumeric comparator: compares numeric chunks numerically (`2 < 10`)
     * and non-numeric chunks lexicographically (case-insensitive).
     */
    fun compareNatural(a: String, b: String): Int {
        var i = 0
        var j = 0
        val lenA = a.length
        val lenB = b.length

        while (i < lenA && j < lenB) {
            val chA = a[i]
            val chB = b[j]

            if (chA.isDigit() && chB.isDigit()) {
                val startA = i
                while (i < lenA && a[i].isDigit()) i++
                val startB = j
                while (j < lenB && b[j].isDigit()) j++

                val numStrA = a.substring(startA, i).trimStart('0')
                val numStrB = b.substring(startB, j).trimStart('0')

                // Longer digit string (after trimming leading zeros) is strictly larger
                if (numStrA.length != numStrB.length) {
                    return numStrA.length.compareTo(numStrB.length)
                }
                val numCmp = numStrA.compareTo(numStrB)
                if (numCmp != 0) return numCmp

                // Prefer fewer leading zeros only if everything else is equal later
                continue
            }

            val lowerA = chA.lowercaseChar()
            val lowerB = chB.lowercaseChar()
            if (lowerA != lowerB) {
                return lowerA.compareTo(lowerB)
            }
            i++
            j++
        }

        return (lenA - i).compareTo(lenB - j)
    }

    private fun isLikelyResolutionOrYear(num: Int): Boolean {
        return num in IGNORED_NUMBERS || num in 1900..2099
    }
}
