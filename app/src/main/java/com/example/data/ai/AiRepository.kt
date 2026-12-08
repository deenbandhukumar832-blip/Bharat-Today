package com.example.data.ai

import com.example.model.AiArticleSummary
import com.example.model.AppLanguage
import com.example.model.ArticleReference
import com.example.model.CredibilityAssessment
import com.example.model.NewsArticle
import com.example.util.extractKeywords
import com.example.util.formatShortDate
import kotlinx.coroutines.delay

/**
 * Single AI boundary for Bharat Today.
 * When Firebase AI Logic is enabled, swap [PlaceholderAiRepository] for a Gemini-backed implementation.
 */
interface AiRepository {
    val isLiveAiEnabled: Boolean

    suspend fun summarizeArticle(article: NewsArticle): AiArticleSummary

    suspend fun assessCredibility(
        article: NewsArticle,
        corpus: List<NewsArticle>,
    ): CredibilityAssessment

    suspend fun askNewsAssistant(
        question: String,
        language: AppLanguage,
        retrievedArticles: List<NewsArticle>,
        focusedArticle: NewsArticle? = null,
    ): Pair<String, List<ArticleReference>>
}

/**
 * Local preview implementation used when Firebase setup was declined.
 * Clearly labels every output as a placeholder preview and grounds all statements
 * strictly in the actual RSS article metadata (never fabricates news facts or quotes).
 */
class PlaceholderAiRepository : AiRepository {
    override val isLiveAiEnabled: Boolean = false

    override suspend fun summarizeArticle(article: NewsArticle): AiArticleSummary {
        delay(220)
        val snippet = article.description.ifBlank { article.title }
        val sentences = snippet
            .split(Regex("(?<=[.!?।])\\s+"))
            .map { it.trim() }
            .filter { it.length > 12 }
            .take(3)

        val dateStr = formatShortDate(article.publishedAtMillis, AppLanguage.ENGLISH)
        val location = article.locationLabel ?: "India / Global"

        val factsEn = buildList {
            add("Published by ${article.publisher} in ${article.category.nameEn}.")
            add("Recorded publication time: $dateStr.")
            sentences.firstOrNull()?.let { add("Source excerpt: $it") }
            if (article.corroboratingSourceCount > 1) {
                add("Similar topic reported by ${article.corroboratingSourceCount} independent publishers in your local feed.")
            }
        }

        val factsHi = buildList {
            add("प्रकाशक: ${article.publisher} (श्रेणी: ${article.category.nameHi})।")
            add("प्रकाशन तिथि: ${formatShortDate(article.publishedAtMillis, AppLanguage.HINDI)}।")
            sentences.firstOrNull()?.let { add("स्रोत अंश: $it") }
            if (article.corroboratingSourceCount > 1) {
                add("आपके स्थानीय फ़ीड में ${article.corroboratingSourceCount} स्वतंत्र प्रकाशकों ने समान विषय पर रिपोर्ट किया है।")
            }
        }

        val distinctionEn = if (article.isOpinion) {
            "Classification: Appears to be an Opinion / Editorial piece based on headline markers. Treat conclusions as author analysis rather than confirmed fact."
        } else {
            "Classification: Standard news feed item. Distinguish attributed statements or allegations in the source report from independently verified facts."
        }

        val distinctionHi = if (article.isOpinion) {
            "वर्गीकरण: शीर्षक संकेतों के आधार पर यह विचार/संपादकीय लेख प्रतीत होता है। इसे लेखक के विश्लेषण के रूप में पढ़ें।"
        } else {
            "वर्गीकरण: सामान्य समाचार रिपोर्ट। मूल लेख में दिए गए बयानों या आरोपों को स्वतंत्र रूप से पुष्ट तथ्यों से अलग समझें।"
        }

        return AiArticleSummary(
            articleId = article.id,
            mainHeadlineEn = article.title,
            mainHeadlineHi = article.title,
            summaryEn = "[AI Preview] $snippet — Connect Firebase AI Logic for a live Gemini-generated concise English brief.",
            summaryHi = "[AI प्रीव्यू] ${article.publisher} की रिपोर्ट: $snippet — लाइव जेमिनी हिंदी अनुवाद और सरल सारांश के लिए Firebase AI Logic सक्षम करें।",
            importantFactsEn = factsEn,
            importantFactsHi = factsHi,
            eventLocation = location,
            publicationDate = dateStr,
            backgroundEn = "[Sample Placeholder] Live contextual background and timeline synthesis require Gemini via Firebase AI Logic. Open the original ${article.publisher} link below for full context.",
            backgroundHi = "[सैंपल प्लेसहोल्डर] विस्तृत पृष्ठभूमि और घटनाक्रम विश्लेषण के लिए Firebase AI Logic (Gemini) आवश्यक है। पूर्ण विवरण के लिए नीचे मूल ${article.publisher} लिंक खोलें।",
            whyItMattersEn = "[Sample Placeholder] This ${article.category.nameEn} update from $location may be relevant to readers tracking ${article.category.nameEn.lowercase()} developments. Enable Firebase for AI impact analysis.",
            whyItMattersHi = "[सैंपल प्लेसहोल्डर] $location से यह ${article.category.nameHi} समाचार संबंधित क्षेत्र के पाठकों के लिए उपयोगी हो सकता है। AI प्रभाव विश्लेषण के लिए Firebase सक्षम करें।",
            reportingDistinctionEn = distinctionEn,
            reportingDistinctionHi = distinctionHi,
            isPlaceholder = true,
        )
    }

    override suspend fun assessCredibility(
        article: NewsArticle,
        corpus: List<NewsArticle>,
    ): CredibilityAssessment {
        val kw = extractKeywords(article.title)
        val relatedPublishers = if (kw.size >= 3) {
            corpus
                .filter { it.id != article.id && !it.publisher.equals(article.publisher, ignoreCase = true) }
                .filter { extractKeywords(it.title).intersect(kw).size >= 3 }
                .map { it.publisher }
                .distinct()
                .take(4)
        } else {
            emptyList()
        }

        val flagEn = if (article.isSensationalHeadline) {
            "Headline uses emphatic formatting or clickbait-style wording. Read the full source before sharing."
        } else null

        val flagHi = if (article.isSensationalHeadline) {
            "शीर्षक में अत्यधिक उत्तेजक या सनसनीखेज शब्दों का उपयोग दिखता है। साझा करने से पहले मूल स्रोत पढ़ें।"
        } else null

        val compareEn = if (relatedPublishers.isNotEmpty()) {
            "Overlapping coverage found from: ${relatedPublishers.joinToString(", ")}. Compare their original articles directly."
        } else {
            "No independent overlapping report was matched in the current local RSS cache yet."
        }

        val compareHi = if (relatedPublishers.isNotEmpty()) {
            "इन स्वतंत्र प्रकाशकों में समान विषय की रिपोर्ट मिली: ${relatedPublishers.joinToString(", ")}। मूल लेखों की तुलना करें।"
        } else {
            "वर्तमान स्थानीय RSS कैश में अभी अन्य स्वतंत्र प्रकाशक की मिलती-जुलती रिपोर्ट नहीं मिली है।"
        }

        return CredibilityAssessment(
            status = article.credibilityStatus,
            isOpinion = article.isOpinion,
            headlineFlagEn = flagEn,
            headlineFlagHi = flagHi,
            comparisonSummaryEn = compareEn,
            comparisonSummaryHi = compareHi,
            independentPublishers = relatedPublishers,
            disclaimerEn = "Automated source checks are informational signals only, not definitive proof of truth. Popularity alone does not verify a claim.",
            disclaimerHi = "स्वचालित विश्वसनीयता संकेत केवल जानकारी के लिए हैं, इन्हें अंतिम प्रमाण न मानें। केवल लोकप्रियता किसी दावे की पुष्टि नहीं करती।",
            isPlaceholder = true,
        )
    }

    override suspend fun askNewsAssistant(
        question: String,
        language: AppLanguage,
        retrievedArticles: List<NewsArticle>,
        focusedArticle: NewsArticle?,
    ): Pair<String, List<ArticleReference>> {
        delay(260)
        val refs = buildList {
            focusedArticle?.let {
                add(ArticleReference(it.id, it.title, it.publisher, it.link))
            }
            retrievedArticles
                .filter { it.id != focusedArticle?.id }
                .take(4)
                .forEach { add(ArticleReference(it.id, it.title, it.publisher, it.link)) }
        }

        val response = if (language == AppLanguage.HINDI) {
            if (refs.isEmpty()) {
                "[AI प्रीव्यू] आपके प्रश्न \"$question\" से संबंधित कोई सत्यापित समाचार वर्तमान स्थानीय RSS फ़ीड में नहीं मिला। कृपया होम स्क्रीन से फ़ीड रिफ्रेश करें।\n\nनोट: लाइव जेमिनी AI उत्तर और गहन विश्लेषण के लिए Firebase AI Logic सक्षम करें।"
            } else {
                val bullets = refs.mapIndexed { idx, ref -> "${idx + 1}. ${ref.title} — (${ref.publisher})" }
                    .joinToString("\n")
                "[AI प्रीव्यू — स्थानीय RSS स्रोतों पर आधारित]\n\nआपके प्रश्न के लिए ये वास्तविक प्रकाशित समाचार मिले:\n$bullets\n\nपूर्ण विवरण के लिए नीचे दिए गए संदर्भ लिंक खोलें। लाइव जेमिनी AI व्याख्या, तुलना और सरल हिंदी विश्लेषण के लिए Firebase AI Logic सक्षम करें।"
            }
        } else {
            if (refs.isEmpty()) {
                "[AI Preview] No verified articles matching \"$question\" were found in your currently fetched RSS cache. Try refreshing feeds on the Home screen.\n\nNote: Live Gemini AI answers and deep explanations require enabling Firebase AI Logic."
            } else {
                val bullets = refs.mapIndexed { idx, ref -> "${idx + 1}. ${ref.title} — (${ref.publisher})" }
                    .joinToString("\n")
                "[AI Preview — Grounded in Fetched RSS Sources]\n\nHere are the relevant live stories currently retrieved in Bharat Today:\n$bullets\n\nTap any reference link below to read the original publisher report. Enable Firebase AI Logic to unlock live Gemini synthesis, comparisons, and bilingual explanations."
            }
        }

        return response to refs
    }
}
