package com.example.localcast.util

import com.example.localcast.model.MediaItem
import com.example.localcast.model.MediaType
import org.junit.Assert.assertEquals
import org.junit.Test

class VideoLibrarySorterTest {

    private fun video(id: String, name: String) = MediaItem(
        id = id,
        name = name,
        type = MediaType.VIDEO,
        sizeBytes = 100L,
        durationMs = 1000L,
        mimeType = "video/mp4"
    )

    @Test
    fun sortsAnimeAndSeriesBySeasonAndEpisodeInNaturalAToZOrder() {
        val shuffled = listOf(
            video("1", "Karuppu (2026) {Hindi-Tamil} 1080p.mkv"),
            video("2", "[AnimeDubHindi] Blue Lock S01E10 1080p.mkv"),
            video("3", "[AnimeDubHindi] Blue Lock S02E01 1080p.mkv"),
            video("4", "[HindiDub] Blue Lock S01E02 1080p.mkv"),
            video("5", "[AnimeDubHindi] Blue Lock S01E01 1080p.mkv"),
            video("6", "Attack on Titan Season 1 Episode 10.mp4"),
            video("7", "Attack on Titan Season 1 Episode 2.mp4"),
            video("8", "Attack on Titan Season 2 Episode 1.mp4")
        )

        val sorted = VideoLibrarySorter.sort(shuffled, VideoSortOrder.A_TO_Z).map { it.id }

        assertEquals(
            listOf(
                "7", // Attack on Titan S01E02
                "6", // Attack on Titan S01E10
                "8", // Attack on Titan S02E01
                "5", // Blue Lock S01E01
                "4", // Blue Lock S01E02 (different release tag still grouped cleanly!)
                "2", // Blue Lock S01E10
                "3", // Blue Lock S02E01
                "1"  // Karuppu (2026)
            ),
            sorted
        )
    }

    @Test
    fun sortsAnimeDashAndStandaloneEpisodeFormatsNumerically() {
        val shuffled = listOf(
            video("10", "[Sub] Solo Leveling - 10 [1080p].mkv"),
            video("2", "[Sub] Solo Leveling - 02 [1080p].mkv"),
            video("1", "[Sub] Solo Leveling - 01 [1080p].mkv"),
            video("12", "Naruto Ep 12 Hindi.mp4"),
            video("3", "Naruto Ep 3 Hindi.mp4"),
            video("2b", "Naruto Ep 2 Hindi.mp4")
        )

        val sorted = VideoLibrarySorter.sort(shuffled, VideoSortOrder.A_TO_Z).map { it.id }
        assertEquals(listOf("2b", "3", "12", "1", "2", "10"), sorted)
    }

    @Test
    fun formatsCleanEpisodeBadgesAndIgnoresMovieYearsOrResolutions() {
        assertEquals("S01 • E02", VideoLibrarySorter.formatBadge("[AnimeDubHindi] Blue Lock S01E02 1080p.mkv"))
        assertEquals("S02 • E10", VideoLibrarySorter.formatBadge("Stranger Things Season 2 Episode 10.mp4"))
        assertEquals("EP 05", VideoLibrarySorter.formatBadge("Solo Leveling - 05 [1080p].mkv"))
        assertEquals(null, VideoLibrarySorter.formatBadge("Karuppu (2026) {Hindi-Tamil} 1080p WEB-DL.mkv"))
    }
}
