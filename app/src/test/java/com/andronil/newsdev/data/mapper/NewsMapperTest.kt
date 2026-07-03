package com.andronil.newsdev.data.mapper

import com.andronil.newsdev.data.local.entity.NewsArticleEntity
import com.andronil.newsdev.data.remote.dto.NewsArticleDto
import com.andronil.newsdev.data.remote.dto.SourceDto
import com.andronil.newsdev.domain.model.NewsArticle
import org.junit.Assert.assertEquals
import org.junit.Test

class NewsMapperTest {

    @Test
    fun `NewsArticleDto toNewsArticle maps correctly`() {
        val dto = NewsArticleDto(
            source = SourceDto("id", "name"),
            author = "author",
            title = "title",
            description = "description",
            url = "url",
            urlToImage = "image",
            publishedAt = "date",
            content = "content"
        )

        val domain = dto.toNewsArticle()

        assertEquals(dto.url, domain.url)
        assertEquals(dto.title, domain.title)
        assertEquals(dto.description, domain.description)
        assertEquals(dto.content, domain.content)
        assertEquals(dto.author, domain.author)
        assertEquals(dto.source?.name, domain.sourceName)
        assertEquals(dto.urlToImage, domain.urlToImage)
        assertEquals(dto.publishedAt, domain.publishedAt)
        assertEquals(false, domain.isBookmarked)
    }

    @Test
    fun `NewsArticleEntity toNewsArticle maps correctly`() {
        val entity = NewsArticleEntity(
            url = "url",
            title = "title",
            description = "description",
            content = "content",
            author = "author",
            sourceName = "source",
            urlToImage = "image",
            publishedAt = "date",
            isBookmarked = true
        )

        val domain = entity.toNewsArticle()

        assertEquals(entity.url, domain.url)
        assertEquals(entity.isBookmarked, domain.isBookmarked)
    }

    @Test
    fun `NewsArticle toNewsArticleEntity maps correctly`() {
        val domain = NewsArticle(
            url = "url",
            title = "title",
            description = "description",
            content = "content",
            author = "author",
            sourceName = "source",
            urlToImage = "image",
            publishedAt = "date",
            isBookmarked = true
        )

        val entity = domain.toNewsArticleEntity()

        assertEquals(domain.url, entity.url)
        assertEquals(domain.isBookmarked, entity.isBookmarked)
    }
}
