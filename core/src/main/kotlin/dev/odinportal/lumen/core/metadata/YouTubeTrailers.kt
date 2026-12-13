package dev.odinportal.lumen.core.metadata

import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.net.URLEncoder

/** Finds a trailer for a game Steam has none for. */
fun interface TrailerSearch {
    /** Null when there is no acceptable trailer; throws [java.io.IOException] when the lookup itself failed. */
    suspend fun find(gameName: String): Trailer?

    /** ROM lookups include their console; providers without contextual search keep their existing behavior. */
    suspend fun find(gameName: String, context: TrailerSearchContext?): Trailer? = find(gameName)
}

data class TrailerSearchContext(val systemId: String, val systemName: String)

/**
 * A game's official trailer on YouTube, after Selene's `YouTubeTrailer`: the first 10 results of "<name> official
 * trailer", keeping the first whose title has the game's whole name and "trailer", runs 30 s to 5½ min, and is no
 * review, reaction or fan-made video. Only the video id is kept: Lumen plays it through YouTube's IFrame embed, never
 * downloads or extracts the stream.
 */
class YouTubeTrailerSearch(private val http: MetadataHttp) : TrailerSearch {
    override suspend fun find(gameName: String): Trailer? = find(gameName, null)

    override suspend fun find(gameName: String, context: TrailerSearchContext?): Trailer? {
        if (TitleMatcher.compact(gameName).length < YouTubeTrailers.MIN_NAME_LENGTH) return null
        val page = String(http.get(YouTubeTrailers.searchUrl(gameName, context), YouTubeTrailers.SEARCH_HEADERS, MetadataHttp.MAX_PAGE_BYTES), Charsets.UTF_8)
        return YouTubeTrailers.pick(gameName, YouTubeTrailers.parseResults(page), context)?.let(YouTubeTrailers::toTrailer)
    }
}

object YouTubeTrailers {
    const val SEARCH_HOST = "www.youtube.com"
    const val THUMBNAIL_HOST = "i.ytimg.com"
    const val MIN_NAME_LENGTH = 3
    const val MIN_SECONDS = 30
    const val MAX_SECONDS = 330
    const val MAX_RESULTS = 10

    val SEARCH_HEADERS = mapOf(
        "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36",
        "Accept-Language" to "en-US,en;q=0.9",
    )

    private val NOT_TRAILER = Regex(
        """reaction|review|fan ?made|concept|leak|compilation|explained|recap|cutscenes?|walkthrough|gameplay walkthrough|tier list|\bmod\b|parody|meme""",
        RegexOption.IGNORE_CASE,
    )
    private val INITIAL_DATA = Regex("""(?:var\s+ytInitialData|window\[["']ytInitialData["']])\s*=\s*""")
    private val VIDEO_ID = Regex("^[A-Za-z0-9_-]{11}$")
    private val EDITIONS = Regex("\\b(remake|remaster(?:ed)?|definitive|anniversary|3d)\\b", RegexOption.IGNORE_CASE)
    private val PLATFORMS = mapOf(
        "nes" to "nes|nintendo entertainment system",
        "snes" to "snes|super nintendo|super famicom",
        "n64" to "n64|nintendo\\s*64",
        "gb" to "game\\s*boy(?!\\s*(?:advance|colou?r))|gb",
        "gbc" to "game\\s*boy\\s*colou?r|gbc",
        "gba" to "game\\s*boy\\s*advance|gba",
        "nds" to "nintendo\\s*ds|nds|ds",
        "n3ds" to "nintendo\\s*3ds|3ds|2ds",
        "switch" to "nintendo\\s*switch|switch",
        "gc" to "game\\s*cube|ngc",
        "wii" to "wii(?!\\s*u\\b)",
        "wiiu" to "wii\\s*u",
        "psx" to "ps1|psx|playstation\\s*(?:1|one)",
        "ps2" to "ps2|playstation\\s*2",
        "ps3" to "ps3|playstation\\s*3",
        "ps4" to "ps4|playstation\\s*4",
        "ps5" to "ps5|playstation\\s*5",
        "psp" to "psp|playstation portable",
        "vita" to "ps\\s*vita|playstation vita",
        "megadrive" to "mega\\s*drive|genesis",
        "mastersystem" to "master system",
        "gamegear" to "game\\s*gear",
        "segacd" to "sega\\s*cd|mega\\s*cd",
        "dreamcast" to "dreamcast",
        "pcengine" to "pc\\s*engine|turbografx(?:16|-16)?",
        "atari2600" to "atari\\s*2600",
        "ngp" to "neo\\s*geo\\s*pocket",
        "wonderswan" to "wonderswan",
        "pc" to "pc|windows|steam",
        "xbox" to "xbox(?:\\s*(?:one|series))?",
    ).mapValues { (_, names) -> Regex("\\b(?:$names)\\b", RegexOption.IGNORE_CASE) }

    data class Result(val videoId: String, val title: String, val seconds: Int?)

    fun searchUrl(gameName: String, context: TrailerSearchContext? = null): String {
        val query = listOfNotNull(gameName.replace("\"", "").trim(), context?.systemName, "official trailer").joinToString(" ")
        return "https://$SEARCH_HOST/results?search_query=${URLEncoder.encode(query, Charsets.UTF_8)}&hl=en"
    }

    fun posterUrl(videoId: String) = "https://$THUMBNAIL_HOST/vi/$videoId/hqdefault.jpg"

    fun toTrailer(result: Result) = Trailer(
        title = result.title,
        posterUri = posterUrl(result.videoId),
        dashUrl = null,
        hlsUrl = null,
        mp4Url = null,
        youtubeId = result.videoId,
    )

    /** The `videoRenderer`s of a results page's `ytInitialData`, in page order, at most [MAX_RESULTS]. */
    fun parseResults(html: String): List<Result> {
        val start = INITIAL_DATA.find(html)?.range?.last?.plus(1) ?: return emptyList()
        val root = JSONTokener(html.substring(start)).nextValue() as? JSONObject ?: return emptyList()
        val renderers = mutableListOf<JSONObject>()
        collectRenderers(root, renderers)
        return renderers.asSequence()
            .mapNotNull { renderer ->
                val id = renderer.optStringOrNull("videoId")?.takeIf { VIDEO_ID.matches(it) } ?: return@mapNotNull null
                val titleObject = renderer.optJSONObject("title")
                val title = titleObject?.optJSONArray("runs")?.objects()?.joinToString("") { it.optString("text") }
                    ?: titleObject?.optStringOrNull("simpleText")
                    ?: return@mapNotNull null
                Result(id, title, renderer.optJSONObject("lengthText")?.optStringOrNull("simpleText")?.let(::parseDuration))
            }
            .take(MAX_RESULTS)
            .toList()
    }

    /** Selene's filters, applied to the results in order; the first that passes wins. */
    fun pick(gameName: String, results: List<Result>, context: TrailerSearchContext? = null): Result? {
        val want = TitleMatcher.compact(gameName)
        if (want.length < MIN_NAME_LENGTH) return null
        val candidates = results.take(MAX_RESULTS).filter { accepts(want, it) && matchesContext(gameName, it.title, context) }
        return candidates.firstOrNull { context != null && PLATFORMS[context.systemId]?.containsMatchIn(it.title) == true }
            ?: candidates.firstOrNull()
    }

    /** Also validates cached matches, whose duration was checked when first fetched. */
    fun matchesContext(gameName: String, candidate: String, context: TrailerSearchContext?): Boolean {
        if (TitleMatcher.compact(gameName) !in TitleMatcher.compact(candidate)) return false
        val requestedEditions = EDITIONS.findAll(gameName).map { it.value.lowercase().removeSuffix("ed") }.toSet()
        if (EDITIONS.findAll(candidate).any { it.value.lowercase().removeSuffix("ed") !in requestedEditions }) return false
        val name = TitleMatcher.normalize(gameName)
        val title = TitleMatcher.normalize(candidate)
        // A numbered sequel is not the base game; years following the name are allowed.
        if (Regex("\\b${Regex.escape(name)} (?:[0-9]{1,2}|ii|iii|iv|v|vi)\\b").containsMatchIn(title)) return false
        if (context == null) return true
        val platformText = title.replace(name, " ")
        return PLATFORMS.none { (id, pattern) -> id != context.systemId && pattern.containsMatchIn(platformText) }
    }

    fun accepts(wantCompact: String, result: Result): Boolean {
        val seconds = result.seconds ?: return false
        if (seconds < MIN_SECONDS || seconds > MAX_SECONDS) return false
        if (wantCompact !in TitleMatcher.compact(result.title)) return false
        if (!result.title.contains("trailer", ignoreCase = true)) return false
        if (EnglishMedia.looksForeign(result.title)) return false
        return !NOT_TRAILER.containsMatchIn(result.title)
    }

    /** "4:19" or "1:02:03" in seconds; null for anything else (live streams have no length). */
    fun parseDuration(text: String): Int? {
        val parts = text.trim().split(':')
        if (parts.size !in 2..3) return null
        val numbers = parts.map { it.toIntOrNull() ?: return null }
        return numbers.fold(0) { total, part -> total * 60 + part }
    }

    private fun collectRenderers(node: Any?, into: MutableList<JSONObject>) {
        when (node) {
            is JSONObject -> {
                node.optJSONObject("videoRenderer")?.let { into += it }
                node.keys().forEach { key -> if (key != "videoRenderer") collectRenderers(node.opt(key), into) }
            }
            is JSONArray -> for (i in 0 until node.length()) collectRenderers(node.opt(i), into)
        }
    }
}
