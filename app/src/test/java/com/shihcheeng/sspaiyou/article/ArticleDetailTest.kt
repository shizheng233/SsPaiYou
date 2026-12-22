package com.shihcheeng.sspaiyou.article

import com.shihcheeng.sspaiyou.api.service.ArticleService
import com.shihcheeng.sspaiyou.modula.NetworkModula
import com.shihcheeng.sspaiyou.repository.DetailRepository
import com.shihcheeng.sspaiyou.ui.screen.detail.detailArticleUrl
import com.shihcheeng.sspaiyou.utils.SSPaiUrl
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException

class ArticleDetailTest {
    private val redirect = requireNotNull(javaClass.getResource("/article_detail_3001.json"))
        .readText()
    private val slug = "how-credible-is-the-advice-from-wearable-devices"
    private val success = """{"error":0,"data":{"id":115074,"title":"正文","body_extends":[]}}"""
    private val requests = mutableListOf<HttpUrl>()

    @Test
    fun bannerIdRedirectsOnceAndReturnsTheArticleFromTheSlugRequest() {
        val article = load(
            id = "115074",
            responses = listOf(redirect, success),
        )

        assertEquals(115074, article.id)
        assertEquals("正文", article.title)
        assertEquals(slug, article.routeSlug)
        assertEquals(
            "https://sspai.com/prime/story/$slug",
            detailArticleUrl(
                routeId = article.routeSlug,
                articleId = article.id,
            ),
        )
        assertEquals(2, requests.size)
        assertEquals("/api/v1/${SSPaiUrl.ARTICLE_DETAIL}", requests[0].encodedPath)
        assertEquals("115074", requests[0].queryParameter("id"))
        assertEquals("/api/v1/${SSPaiUrl.ARTICLE_MEMBER}", requests[1].encodedPath)
        assertEquals(slug, requests[1].queryParameter("slug"))
    }

    @Test
    fun ordinaryArticleOnlyRequestsTheId() {
        val article = load(
            id = "115074",
            responses = listOf("""{"error":0,"data":{"id":115074,"slug":"normal-post","body_extends":[]}}"""),
        )

        assertEquals(115074, article.id)
        assertNull(article.routeSlug)
        assertEquals("115074", requests.single().queryParameter("id"))
    }

    @Test
    fun directSlugSkipsTheIdRequest() {
        val article = load(
            id = slug,
            responses = listOf(success),
        )

        assertEquals(115074, article.id)
        assertEquals(slug, article.routeSlug)
        assertEquals(slug, requests.single().queryParameter("slug"))
    }

    @Test
    fun missingOrBlankSlugPreservesTheOriginalError() {
        for (data in listOf("""{"id":0}""", """{"slug":null}""", """{"slug":"  "}""")) {
            val error = assertThrows(IllegalStateException::class.java) {
                load(
                    id = "115074",
                    responses = listOf("""{"error":3001,"data":$data}"""),
                )
            }
            assertEquals("错误：3001", error.message)
        }
        assertEquals(3, requests.size)
    }

    @Test
    fun otherErrorsDoNotRedirectEvenWhenASlugIsPresent() {
        val error = assertThrows(IllegalStateException::class.java) {
            load(
                id = "115074",
                responses = listOf("""{"error":403,"data":{"slug":"$slug"}}"""),
            )
        }
        assertEquals("错误：403", error.message)
        assertEquals(1, requests.size)
    }

    @Test
    fun secondRedirectIsAnErrorAndDoesNotLoop() {
        val error = assertThrows(IllegalStateException::class.java) {
            load(
                id = "115074",
                responses = listOf(redirect, redirect),
            )
        }
        assertEquals("错误：3001", error.message)
        assertEquals(2, requests.size)
    }

    @Test
    fun slugRequestFailurePreservesTheSecondError() {
        val error = assertThrows(IllegalStateException::class.java) {
            load(
                id = "115074",
                responses = listOf(redirect, """{"error":403}"""),
            )
        }
        assertEquals("错误：403", error.message)
        assertEquals(2, requests.size)
    }

    private fun load(
        id: String,
        responses: List<String>,
    ) = runBlocking {
        val mediaType = "application/json".toMediaType()
        val pending = responses.iterator()
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            requests += request.url
            if (!pending.hasNext()) throw IOException("出现多余的详情请求")
            Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body(pending.next().toResponseBody(mediaType))
                .build()
        }.build()
        try {
            val service = Retrofit.Builder()
                .baseUrl(SSPaiUrl.BASE_URL)
                .client(client)
                .addConverterFactory(NetworkModula.provideJson().asConverterFactory(mediaType))
                .build()
                .create(ArticleService::class.java)
            DetailRepository(service = service).getArticleDetail(id = id)
        } finally {
            client.dispatcher.executorService.shutdown()
            client.connectionPool.evictAll()
        }
    }
}
