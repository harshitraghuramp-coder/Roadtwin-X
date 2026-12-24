package com.example.domain.engine

import com.example.data.local.CitizenReportEntity
import com.example.data.model.CitizenClusterSummary
import com.example.data.model.CitizenLanguage
import com.example.data.model.CitizenReportStatus
import com.example.data.model.GeoCoord

/**
 * Supports English, Hindi, Telugu, and Odia citizen road safety reporting with
 * automatic categorization, offline keyword glossary translation, geospatial clustering,
 * and duplicate detection. Never collects personal identifiers or background location.
 */
object CitizenIntelligenceEngine {

    private val categoryKeywords = mapOf(
        "Speeding / Blind Curve" to listOf("speed", "fast", "curve", "overspeed", "तेज़", "गति", "వేగం", "ବେଗ", "ଦ୍ରୁତ"),
        "Lighting / Visibility" to listOf("light", "dark", "fog", "lamp", "अंधेरा", "लाइट", "कोहरा", "చీకటి", "లైట్", "ଅନ୍ଧାର", "ଆଲୋକ"),
        "Pedestrian Crossing" to listOf("crossing", "zebra", "pedestrian", "school", "पैदल", "स्कूल", "क्रॉसिंग", "పాదచారి", "స్కూల్", "ସ୍କୁଲ", "ରାସ୍ତା"),
        "Road Surface / Pothole" to listOf("pothole", "broken", "crack", "drain", "water", "गड्ढा", "टूटी", "पानी", "గుంత", "నీరు", "ଖାଲ", "ପାଣି"),
        "Bus Stop / Signage" to listOf("bus", "sign", "board", "tractor", "बस", "बोर्ड", "ट्रैक्टर", "బస్", "బోర్డు", "ବସ୍", "ବୋର୍ଡ")
    )

    private val phraseGlossary = mapOf(
        "अंधेरा" to "darkness",
        "गड्ढा" to "pothole",
        "तेज़" to "overspeeding",
        "स्कूल" to "school zone",
        "क्रॉसिंग" to "crossing",
        "लाइट" to "street light",
        "कोहरा" to "fog",
        "बस" to "bus stop",
        "గుంత" to "pothole",
        "చీకటి" to "darkness",
        "వేగం" to "overspeeding",
        "స్కూల్" to "school zone",
        "లైట్" to "street light",
        "బస్" to "bus stop",
        "ଖାଲ" to "pothole",
        "ଅନ୍ଧାର" to "darkness",
        "ଦ୍ରୁତ" to "overspeeding",
        "ସ୍କୁଲ" to "school zone",
        "ଆଲୋକ" to "street light",
        "ବସ୍" to "bus stop"
    )

    fun uiPrompt(language: CitizenLanguage): String = when (language) {
        CitizenLanguage.ENGLISH -> "Describe the road safety issue (e.g., dark curve, missing crossing, pothole):"
        CitizenLanguage.HINDI -> "सड़क सुरक्षा समस्या बताएं (जैसे: अंधेरा मोड़, क्रॉसिंग नहीं, गड्ढा):"
        CitizenLanguage.TELUGU -> "రహదారి భద్రతా సమస్యను వివరించండి (ఉదా: చీకటి మలుపు, క్రాసింగ్ లేదు, గుంత):"
        CitizenLanguage.ODIA -> "ସଡ଼କ ସୁରକ୍ଷା ସମସ୍ୟା ବର୍ଣ୍ଣନା କରନ୍ତୁ (ଯଥା: ଅନ୍ଧାର ମୋଡ଼, କ୍ରସିଂ ନାହିଁ, ଖାଲ):"
    }

    fun categorize(text: String): String {
        val lower = text.lowercase()
        for ((cat, words) in categoryKeywords) {
            if (words.any { lower.contains(it.lowercase()) }) return cat
        }
        return "General Infrastructure"
    }

    fun translateToEnglishAdvisory(text: String, language: CitizenLanguage): String {
        if (language == CitizenLanguage.ENGLISH) return text
        val matchedTerms = phraseGlossary.entries
            .filter { text.contains(it.key) }
            .map { it.value }
            .distinct()
        return if (matchedTerms.isNotEmpty()) {
            "[${language.label} → EN glossary] Detected topics: ${matchedTerms.joinToString(", ")}. Original: $text"
        } else {
            "[${language.label} original — cloud translation available in AI Assistant] $text"
        }
    }

    fun assignClusterAndCheckDuplicate(
        newText: String,
        category: String,
        lat: Double,
        lon: Double,
        existing: List<CitizenReportEntity>
    ): Pair<String, Boolean> {
        val near = existing.filter {
            GisCorridorAnalyzer.haversineMeters(GeoCoord(lat, lon), GeoCoord(it.lat, it.lon)) <= 1500.0
        }
        val clusterId = near.firstOrNull()?.clusterId
            ?: "CL-${(Math.abs((lat * 100).toInt()) % 90) + 10}-${(Math.abs((lon * 100).toInt()) % 90) + 10}"

        val newTokens = tokenize(newText)
        val isDup = near.any { prev ->
            prev.category == category && jaccard(newTokens, tokenize(prev.originalText)) >= 0.45
        }
        return clusterId to isDup
    }

    fun buildClusters(reports: List<CitizenReportEntity>): List<CitizenClusterSummary> {
        return reports.groupBy { it.clusterId }.map { (cid, list) ->
            CitizenClusterSummary(
                clusterId = cid,
                centerLat = list.map { it.lat }.average(),
                centerLon = list.map { it.lon }.average(),
                reportCount = list.size,
                topCategory = list.groupingBy { it.category }.eachCount().maxByOrNull { it.value }?.key ?: "General"
            )
        }.sortedByDescending { it.reportCount }
    }

    fun nextStatus(current: String): CitizenReportStatus {
        val all = CitizenReportStatus.entries
        val idx = all.indexOfFirst { it.label.equals(current, ignoreCase = true) }
        return if (idx in 0 until all.lastIndex) all[idx + 1] else all.last()
    }

    private fun tokenize(s: String): Set<String> =
        s.lowercase().split(Regex("[^\\p{L}\\p{N}\\p{M}]+")).filter { it.length >= 2 }.toSet()

    private fun jaccard(a: Set<String>, b: Set<String>): Double {
        if (a.isEmpty() || b.isEmpty()) return 0.0
        return a.intersect(b).size.toDouble() / a.union(b).size.toDouble()
    }
}
