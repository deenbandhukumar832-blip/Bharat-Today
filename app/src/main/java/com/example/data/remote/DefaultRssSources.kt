package com.example.data.remote

import com.example.data.local.RssSourceEntity
import com.example.model.NewsCategory

/**
 * Curated list of verified, publicly accessible RSS 2.0 / Atom feeds covering
 * India, Bihar, Hindi, English, and global journalism across all 20 categories.
 * Every source can be toggled, inspected, or removed from the in-app Admin Dashboard.
 */
object DefaultRssSources {
    val entries: List<RssSourceEntity> = listOf(
        // 1. Breaking News
        RssSourceEntity(
            name = "NDTV Top Stories",
            feedUrl = "https://feeds.feedburner.com/ndtvnews-top-stories",
            categoryId = NewsCategory.BREAKING.id,
            languageCode = "en",
            regionTag = "India"
        ),
        RssSourceEntity(
            name = "BBC News Top Stories",
            feedUrl = "https://feeds.bbci.co.uk/news/rss.xml",
            categoryId = NewsCategory.BREAKING.id,
            languageCode = "en",
            regionTag = "World"
        ),
        RssSourceEntity(
            name = "BBC Hindi मुख्य समाचार",
            feedUrl = "https://feeds.bbci.co.uk/hindi/rss.xml",
            categoryId = NewsCategory.BREAKING.id,
            languageCode = "hi",
            regionTag = "India"
        ),

        // 2. India News
        RssSourceEntity(
            name = "The Hindu – National",
            feedUrl = "https://www.thehindu.com/news/national/feeder/default.rss",
            categoryId = NewsCategory.INDIA.id,
            languageCode = "en",
            regionTag = "India"
        ),
        RssSourceEntity(
            name = "NDTV India News",
            feedUrl = "https://feeds.feedburner.com/ndtvnews-india-news",
            categoryId = NewsCategory.INDIA.id,
            languageCode = "en",
            regionTag = "India"
        ),
        RssSourceEntity(
            name = "The Indian Express – India",
            feedUrl = "https://indianexpress.com/section/india/feed/",
            categoryId = NewsCategory.INDIA.id,
            languageCode = "en",
            regionTag = "India"
        ),
        RssSourceEntity(
            name = "BBC Hindi – भारत",
            feedUrl = "https://feeds.bbci.co.uk/hindi/india/rss.xml",
            categoryId = NewsCategory.INDIA.id,
            languageCode = "hi",
            regionTag = "India"
        ),

        // 3. World News
        RssSourceEntity(
            name = "BBC News – World",
            feedUrl = "https://feeds.bbci.co.uk/news/world/rss.xml",
            categoryId = NewsCategory.WORLD.id,
            languageCode = "en",
            regionTag = "World"
        ),
        RssSourceEntity(
            name = "The Hindu – International",
            feedUrl = "https://www.thehindu.com/news/international/feeder/default.rss",
            categoryId = NewsCategory.WORLD.id,
            languageCode = "en",
            regionTag = "World"
        ),
        RssSourceEntity(
            name = "Al Jazeera – World",
            feedUrl = "https://www.aljazeera.com/xml/rss/all.xml",
            categoryId = NewsCategory.WORLD.id,
            languageCode = "en",
            regionTag = "World"
        ),
        RssSourceEntity(
            name = "BBC Hindi – विदेश",
            feedUrl = "https://feeds.bbci.co.uk/hindi/international/rss.xml",
            categoryId = NewsCategory.WORLD.id,
            languageCode = "hi",
            regionTag = "World"
        ),

        // 4. Politics
        RssSourceEntity(
            name = "The Indian Express – Political Pulse",
            feedUrl = "https://indianexpress.com/section/political-pulse/feed/",
            categoryId = NewsCategory.POLITICS.id,
            languageCode = "en",
            regionTag = "India"
        ),
        RssSourceEntity(
            name = "Google News – India Politics",
            feedUrl = "https://news.google.com/rss/search?q=India+politics+when:3d&hl=en-IN&gl=IN&ceid=IN:en",
            categoryId = NewsCategory.POLITICS.id,
            languageCode = "en",
            regionTag = "India"
        ),

        // 5. Government and Parliament
        RssSourceEntity(
            name = "PIB India Press Releases",
            feedUrl = "https://pib.gov.in/RssMain.aspx?ModId=6&Lang=1&Regid=3",
            categoryId = NewsCategory.GOVERNMENT.id,
            languageCode = "en",
            regionTag = "India"
        ),
        RssSourceEntity(
            name = "Google News – Parliament & Policy",
            feedUrl = "https://news.google.com/rss/search?q=Indian+Parliament+Lok+Sabha+Rajya+Sabha+Cabinet+when:5d&hl=en-IN&gl=IN&ceid=IN:en",
            categoryId = NewsCategory.GOVERNMENT.id,
            languageCode = "en",
            regionTag = "India"
        ),

        // 6. Bihar News (Dedicated English & Hindi RSS sources)
        RssSourceEntity(
            name = "Times of India – Patna",
            feedUrl = "https://timesofindia.indiatimes.com/rssfeeds/-2128833038.cms",
            categoryId = NewsCategory.BIHAR.id,
            languageCode = "en",
            regionTag = "Bihar"
        ),
        RssSourceEntity(
            name = "Google News – Bihar (English)",
            feedUrl = "https://news.google.com/rss/search?q=Bihar+OR+Patna+OR+Gaya+OR+Muzaffarpur+OR+Darbhanga+OR+Bhagalpur+OR+Nalanda+OR+Siwan+OR+Chapra+when:5d&hl=en-IN&gl=IN&ceid=IN:en",
            categoryId = NewsCategory.BIHAR.id,
            languageCode = "en",
            regionTag = "Bihar"
        ),
        RssSourceEntity(
            name = "Google News – बिहार (हिंदी)",
            feedUrl = "https://news.google.com/rss/search?q=%E0%A4%AC%E0%A4%BF%E0%A4%B9%E0%A4%BE%E0%A4%B0+OR+%E0%A4%AA%E0%A4%9F%E0%A4%A8%E0%A4%BE+OR+%E0%A4%97%E0%A4%AF%E0%A4%BE+OR+%E0%A4%AE%E0%A5%81%E0%A4%9C%E0%A4%AB%E0%A5%8D%E0%A4%AB%E0%A4%B0%E0%A4%AA%E0%A5%81%E0%A4%B0+when:5d&hl=hi&gl=IN&ceid=IN:hi",
            categoryId = NewsCategory.BIHAR.id,
            languageCode = "hi",
            regionTag = "Bihar"
        ),

        // 7. State News
        RssSourceEntity(
            name = "The Hindu – States",
            feedUrl = "https://www.thehindu.com/news/states/feeder/default.rss",
            categoryId = NewsCategory.STATES.id,
            languageCode = "en",
            regionTag = "India"
        ),

        // 8. Education
        RssSourceEntity(
            name = "The Hindu – Education",
            feedUrl = "https://www.thehindu.com/education/feeder/default.rss",
            categoryId = NewsCategory.EDUCATION.id,
            languageCode = "en",
            regionTag = "India"
        ),
        RssSourceEntity(
            name = "The Indian Express – Education",
            feedUrl = "https://indianexpress.com/section/education/feed/",
            categoryId = NewsCategory.EDUCATION.id,
            languageCode = "en",
            regionTag = "India"
        ),

        // 9. Science and Technology
        RssSourceEntity(
            name = "BBC News – Technology",
            feedUrl = "https://feeds.bbci.co.uk/news/technology/rss.xml",
            categoryId = NewsCategory.SCI_TECH.id,
            languageCode = "en",
            regionTag = "World"
        ),
        RssSourceEntity(
            name = "The Hindu – Sci-Tech",
            feedUrl = "https://www.thehindu.com/sci-tech/feeder/default.rss",
            categoryId = NewsCategory.SCI_TECH.id,
            languageCode = "en",
            regionTag = "India"
        ),

        // 10. Business and Economy
        RssSourceEntity(
            name = "The Hindu – Business",
            feedUrl = "https://www.thehindu.com/business/feeder/default.rss",
            categoryId = NewsCategory.BUSINESS.id,
            languageCode = "en",
            regionTag = "India"
        ),
        RssSourceEntity(
            name = "BBC News – Business",
            feedUrl = "https://feeds.bbci.co.uk/news/business/rss.xml",
            categoryId = NewsCategory.BUSINESS.id,
            languageCode = "en",
            regionTag = "World"
        ),

        // 11. Sports
        RssSourceEntity(
            name = "The Hindu – Sport",
            feedUrl = "https://www.thehindu.com/sport/feeder/default.rss",
            categoryId = NewsCategory.SPORTS.id,
            languageCode = "en",
            regionTag = "India"
        ),

        // 12. Cricket
        RssSourceEntity(
            name = "NDTV Sports – Cricket",
            feedUrl = "https://feeds.feedburner.com/ndtvsports-cricket",
            categoryId = NewsCategory.CRICKET.id,
            languageCode = "en",
            regionTag = "India"
        ),

        // 13. Entertainment
        RssSourceEntity(
            name = "The Indian Express – Entertainment",
            feedUrl = "https://indianexpress.com/section/entertainment/feed/",
            categoryId = NewsCategory.ENTERTAINMENT.id,
            languageCode = "en",
            regionTag = "India"
        ),

        // 14. Health
        RssSourceEntity(
            name = "BBC News – Health",
            feedUrl = "https://feeds.bbci.co.uk/news/health/rss.xml",
            categoryId = NewsCategory.HEALTH.id,
            languageCode = "en",
            regionTag = "World"
        ),

        // 15. Environment
        RssSourceEntity(
            name = "BBC News – Science & Environment",
            feedUrl = "https://feeds.bbci.co.uk/news/science_and_environment/rss.xml",
            categoryId = NewsCategory.ENVIRONMENT.id,
            languageCode = "en",
            regionTag = "World"
        ),

        // 16. International Relations
        RssSourceEntity(
            name = "Google News – Foreign Affairs & Diplomacy",
            feedUrl = "https://news.google.com/rss/search?q=India+foreign+policy+diplomacy+MEA+G20+UN+when:5d&hl=en-IN&gl=IN&ceid=IN:en",
            categoryId = NewsCategory.INTERNATIONAL_RELATIONS.id,
            languageCode = "en",
            regionTag = "World"
        ),

        // 17. Defence
        RssSourceEntity(
            name = "Google News – India Defence & Security",
            feedUrl = "https://news.google.com/rss/search?q=Indian+Army+Navy+Air+Force+DRDO+ISRO+defence+when:5d&hl=en-IN&gl=IN&ceid=IN:en",
            categoryId = NewsCategory.DEFENCE.id,
            languageCode = "en",
            regionTag = "India"
        ),

        // 18. Employment and Government Jobs
        RssSourceEntity(
            name = "Google News – Govt Jobs & Exams India",
            feedUrl = "https://news.google.com/rss/search?q=UPSC+SSC+BPSC+railway+recruitment+government+jobs+India+when:5d&hl=en-IN&gl=IN&ceid=IN:en",
            categoryId = NewsCategory.EMPLOYMENT.id,
            languageCode = "en",
            regionTag = "India"
        ),

        // 19. Current Affairs
        RssSourceEntity(
            name = "Google News – Current Affairs India",
            feedUrl = "https://news.google.com/rss/search?q=India+current+affairs+national+policy+economy+when:3d&hl=en-IN&gl=IN&ceid=IN:en",
            categoryId = NewsCategory.CURRENT_AFFAIRS.id,
            languageCode = "en",
            regionTag = "India"
        ),

        // 20. Weather and Natural Disasters
        RssSourceEntity(
            name = "Google News – IMD Weather & Disasters",
            feedUrl = "https://news.google.com/rss/search?q=IMD+weather+alert+cyclone+flood+earthquake+India+when:5d&hl=en-IN&gl=IN&ceid=IN:en",
            categoryId = NewsCategory.WEATHER.id,
            languageCode = "en",
            regionTag = "India"
        ),
    )
}
