package com.belltree.readtrackapi

import com.belltree.readtrackapi.client.GoogleBooksClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlinx.coroutines.delay
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals

class BookRoutesErrorTest {

    @Test
    fun `検索条件が正しくなければGoogle Booksを呼ばずに400を返す`() = testApplication {
        var callCount = 0
        application { module(fakeGoogleBooksClient { callCount++ }) }

        val invalidUrls = listOf(
            "/v1/books",
            "/v1/books?q=",
            "/v1/books?q=%20",
            "/v1/books?q=kotlin&startIndex=-1",
            "/v1/books?q=kotlin&maxResults=0",
            "/v1/books?q=kotlin&maxResults=41",
            "/v1/books?q=kotlin&maxResults=abc",
        )
        invalidUrls.forEach { url ->
            assertEquals(HttpStatusCode.BadRequest, client.get(url).status, url)
        }
        assertEquals(0, callCount)
    }

    @Test
    fun `400の返事には直し方を書く`() = assertError(
        googleBooks = fakeGoogleBooksClient(),
        url = "/v1/books?q=kotlin&maxResults=41",
        status = HttpStatusCode.BadRequest,
        message = "maxResults は 1 から 40 の整数で指定してください",
    )

    @Test
    fun `上限の40件は検索できる`() = testApplication {
        application { module(fakeGoogleBooksClient()) }

        assertEquals(HttpStatusCode.OK, client.get("/v1/books?q=kotlin&maxResults=40").status)
    }

    @Test
    fun `本がなければ404を返す`() = assertError(
        googleBooks = fakeGoogleBooksClient(status = HttpStatusCode.NotFound),
        url = "/v1/books/unknown",
        status = HttpStatusCode.NotFound,
        message = "本が見つかりませんでした",
    )

    @Test
    fun `Google Booksが失敗したら内容を見せずに502を返す`() = assertError(
        googleBooks = fakeGoogleBooksClient("""{"error":"secret detail"}""", HttpStatusCode.InternalServerError),
        url = "/v1/books?q=kotlin",
        status = HttpStatusCode.BadGateway,
        message = "書籍情報を取得できませんでした",
    )

    @Test
    fun `Google Booksの利用枠を超えたら502を返す`() = assertError(
        googleBooks = fakeGoogleBooksClient(status = HttpStatusCode.TooManyRequests),
        url = "/v1/books/abc",
        status = HttpStatusCode.BadGateway,
        message = "書籍情報を取得できませんでした",
    )

    @Test
    fun `Google Booksにつながらなければ502を返す`() = assertError(
        googleBooks = fakeGoogleBooksClient { throw IOException("connection refused") },
        url = "/v1/books?q=kotlin",
        status = HttpStatusCode.BadGateway,
        message = "書籍情報を取得できませんでした",
    )

    @Test
    fun `Google Booksの返事が遅ければ504を返す`() = assertError(
        googleBooks = fakeGoogleBooksClient(timeoutMillis = 50) { delay(5_000) },
        url = "/v1/books?q=kotlin",
        status = HttpStatusCode.GatewayTimeout,
        message = "書籍情報の取得に時間がかかりすぎました",
    )

    private fun assertError(
        googleBooks: GoogleBooksClient,
        url: String,
        status: HttpStatusCode,
        message: String,
    ) = testApplication {
        application { module(googleBooks) }

        val response = client.get(url)

        assertEquals(status, response.status)
        assertEquals("""{"message":"$message"}""", response.bodyAsText())
    }
}
