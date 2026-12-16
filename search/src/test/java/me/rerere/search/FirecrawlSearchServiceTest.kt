package me.rerere.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class FirecrawlSearchServiceTest {
    @Test
    fun `buildFirecrawlEndpoint normalizes slashes and version suffixes`() {
        assertEquals(
            "https://firecrawl.example.com/v2/search",
            buildFirecrawlEndpoint("https://firecrawl.example.com", "search"),
        )
        assertEquals(
            "https://firecrawl.example.com/v2/scrape",
            buildFirecrawlEndpoint("  https://firecrawl.example.com/  ", "scrape"),
        )
        assertEquals(
            "https://proxy.example.com/firecrawl/v2/search",
            buildFirecrawlEndpoint("https://proxy.example.com/firecrawl/", "search"),
        )
        assertEquals(
            "http://localhost:3002/v1/search",
            buildFirecrawlEndpoint("http://localhost:3002/v1", "search"),
        )
        assertEquals(
            "http://localhost:3002/v2/scrape",
            buildFirecrawlEndpoint("http://localhost:3002/v2/", "scrape"),
        )
    }

    @Test
    fun `buildFirecrawlEndpoint rejects blank url`() {
        assertThrows(IllegalArgumentException::class.java) {
            buildFirecrawlEndpoint("   ", "search")
        }
    }

    @Test
    fun `parseFirecrawlSearchResponse parses v2 web and news payload`() {
        val payload = """
            {
              "success": true,
              "data": {
                "web": [
                  {
                    "url": "https://example.com/docs",
                    "title": "Docs",
                    "description": "Web summary"
                  }
                ],
                "news": [
                  {
                    "url": "https://news.example.com/item",
                    "title": "Breaking",
                    "snippet": "News snippet",
                    "date": "2026-12-01"
                  }
                ]
              }
            }
        """.trimIndent()

        val result = parseFirecrawlSearchResponse(payload)
        assertEquals(2, result.items.size)
        assertEquals("Docs", result.items[0].title)
        assertEquals("Web summary", result.items[0].text)
        assertEquals("Breaking", result.items[1].title)
        assertEquals("News snippet\n2026-12-01", result.items[1].text)
    }

    @Test
    fun `parseFirecrawlSearchResponse parses v1 array payload with optional fields`() {
        val payload = """
            {
              "success": true,
              "data": [
                {
                  "url": "https://selfhosted.example.com/a",
                  "markdown": "Markdown body fallback"
                },
                {
                  "url": "https://selfhosted.example.com/b",
                  "title": "Page B",
                  "description": "Explicit description"
                }
              ]
            }
        """.trimIndent()

        val result = parseFirecrawlSearchResponse(payload)
        assertEquals(2, result.items.size)
        assertEquals("", result.items[0].title)
        assertEquals("Markdown body fallback", result.items[0].text)
        assertEquals("Page B", result.items[1].title)
        assertEquals("Explicit description", result.items[1].text)
    }

    @Test
    fun `SearchService resolves and creates FirecrawlSelfHostedOptions`() {
        val options = SearchServiceOptions.FirecrawlSelfHostedOptions(
            url = "http://localhost:3002",
            apiKey = "fc-local",
        )
        assertSame(FirecrawlSelfHostedSearchService, SearchService.getService(options))
        assertEquals("Firecrawl Self-hosted", options.displayName)
        val created = SearchServiceOptions.FACTORIES[SearchServiceOptions.FirecrawlSelfHostedOptions::class]?.invoke()
        assertTrue(created is SearchServiceOptions.FirecrawlSelfHostedOptions)
    }
}
