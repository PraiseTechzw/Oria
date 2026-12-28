package com.praisetechzw.aria.domain.navigation

import com.praisetechzw.aria.domain.bible.CanonicalBibleCatalog
import com.praisetechzw.aria.ui.study.StudyTab

sealed interface OriaDeepLink {
    data class BiblePassage(
        val usfmCode: String,
        val chapter: Int,
        val verse: Int = 1
    ) : OriaDeepLink

    data class OpenStudy(val tab: StudyTab) : OriaDeepLink

    data object OpenHome : OriaDeepLink

    data class OpenBible(val translationCode: String? = null) : OriaDeepLink

    data class OpenAi(
        val prompt: String? = null,
        val mode: String? = null
    ) : OriaDeepLink

    data class OpenProfile : OriaDeepLink

    data class OpenSettings : OriaDeepLink

    data class OpenMemoryVerses : OriaDeepLink

    data class OpenBookmarks : OriaDeepLink

    data class OpenReadingPlans : OriaDeepLink

    data class OpenWorldExplorer : OriaDeepLink

    data class OpenVerseShare(
        val usfmCode: String,
        val chapter: Int,
        val verse: Int
    ) : OriaDeepLink
}

/**
 * Strictly validates incoming `oria://` deep links before routing.
 * Rejects unknown schemes, invalid USFM book codes, and out-of-range chapter/verse numbers.
 *
 * Supported routes:
 *   oria://home                              -> Home screen
 *   oria://bible                             -> Bible reader (default translation)
 *   oria://bible/{usfm}/{chapter}            -> Open specific chapter
 *   oria://bible/{usfm}/{chapter}/{verse}    -> Open specific verse
 *   oria://study/plans                       -> Reading plans tab
 *   oria://study/bookmarks                   -> Bookmarks tab
 *   oria://study/highlights                  -> Highlights tab
 *   oria://study/notes                       -> Notes tab
 *   oria://study/memory                      -> Memory verses tab
 *   oria://study/tools                       -> Reference tools tab
 *   oria://study/world                       -> World Explorer tab
 *   oria://study/insights                    -> Reading insights tab
 *   oria://study/search                      -> Advanced search tab
 *   oria://ai                                -> AI companion (default mode)
 *   oria://ai/{mode}                         -> AI companion with study mode
 *   oria://ai?prompt={text}                  -> AI companion with prompt
 *   oria://profile                           -> Profile screen
 *   oria://settings                          -> Settings screen
 *   oria://share/{usfm}/{chapter}/{verse}    -> Share verse card
 */
object OriaDeepLinkParser {

    fun parse(uriString: String?): OriaDeepLink? {
        if (uriString.isNullOrBlank()) return null
        val trimmed = uriString.trim()
        if (!trimmed.startsWith("oria://", ignoreCase = true)) return null

        val withoutScheme = trimmed.substring("oria://".length)
            .substringBefore('?')
            .substringBefore('#')
        val segments = withoutScheme.split('/').filter { it.isNotBlank() }

        // Extract query parameters (e.g., ?prompt=hello)
        val queryParams = trimmed.substringAfter('?', defaultValue = "")
            .split('&')
            .associateByTo(
                mutableMapOf(),
                { it.split('=').firstOrNull() ?: "" },
                { it.split('=').getOrNull(1) ?: "" }
            )

        if (segments.isEmpty()) return OriaDeepLink.OpenHome

        return when (segments[0].lowercase()) {
            "home" -> OriaDeepLink.OpenHome

            "bible" -> {
                if (segments.size == 1) {
                    OriaDeepLink.OpenBible()
                } else if (segments.size >= 3) {
                    val usfm = segments[1].uppercase()
                    val bookMeta = CanonicalBibleCatalog.byUsfmCode[usfm] ?: return null
                    val chapter = segments[2].toIntOrNull() ?: return null
                    if (chapter !in 1..bookMeta.expectedChapters) return null
                    val verse = segments.getOrNull(3)?.toIntOrNull()?.coerceIn(1, 176) ?: 1
                    OriaDeepLink.BiblePassage(usfmCode = usfm, chapter = chapter, verse = verse)
                } else {
                    null
                }
            }

            "study" -> {
                val target = segments.getOrNull(1)?.lowercase() ?: "search"
                val tab = when (target) {
                    "search" -> StudyTab.SEARCH
                    "bookmarks" -> StudyTab.BOOKMARKS
                    "highlights" -> StudyTab.HIGHLIGHTS
                    "notes" -> StudyTab.NOTES
                    "plans" -> StudyTab.PLANS
                    "tools" -> StudyTab.TOOLS
                    "world" -> StudyTab.WORLD
                    "memory" -> StudyTab.MEMORY
                    "insights" -> StudyTab.INSIGHTS
                    else -> return null
                }
                OriaDeepLink.OpenStudy(tab)
            }

            "ai" -> {
                val mode = segments.getOrNull(1)?.lowercase()
                val prompt = queryParams["prompt"]
                OriaDeepLink.OpenAi(prompt = prompt, mode = mode)
            }

            "profile" -> OriaDeepLink.OpenProfile

            "settings" -> OriaDeepLink.OpenSettings

            "memory" -> OriaDeepLink.OpenMemoryVerses

            "bookmarks" -> OriaDeepLink.OpenBookmarks

            "plans" -> OriaDeepLink.OpenReadingPlans

            "world" -> OriaDeepLink.OpenWorldExplorer

            "share" -> {
                if (segments.size < 4) return null
                val usfm = segments[1].uppercase()
                val chapter = segments[2].toIntOrNull() ?: return null
                val verse = segments[3].toIntOrNull() ?: return null
                val bookMeta = CanonicalBibleCatalog.byUsfmCode[usfm] ?: return null
                if (chapter !in 1..bookMeta.expectedChapters) return null
                OriaDeepLink.OpenVerseShare(usfmCode = usfm, chapter = chapter, verse = verse)
            }

            else -> null
        }
    }
}
