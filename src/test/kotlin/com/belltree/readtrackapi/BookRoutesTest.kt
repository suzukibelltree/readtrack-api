package com.belltree.readtrackapi

import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals

class BookRoutesTest {

    @Test
    fun `検索すると条件をGoogle Booksに渡し必要な項目だけを返す`() = testApplication {
        var sent: HttpRequestData? = null
        val googleResponse = """
            {"kind":"books#volumes","totalItems":1,"items":[
              {"id":"abc","etag":"x","volumeInfo":{"title":"こころ","authors":["夏目漱石"],"language":"ja"}}
            ]}
        """
        application { module(fakeGoogleBooksClient(googleResponse) { sent = it }) }

        val response = client.get("/v1/books?q=kokoro&startIndex=20&maxResults=5")

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            """{"items":[{"id":"abc","volumeInfo":{"title":"こころ","authors":["夏目漱石"]}}]}""",
            response.bodyAsText(),
        )
        assertEquals(
            "https://www.googleapis.com/books/v1/volumes?q=kokoro&startIndex=20&maxResults=5",
            sent?.url.toString(),
        )
        assertEquals("test-key", sent?.headers?.get("X-Goog-Api-Key"))
    }

    @Test
    fun `idを指定すると1冊の詳細を返す`() = testApplication {
        var sent: HttpRequestData? = null
        application {
            module(fakeGoogleBooksClient("""{"id":"abc","volumeInfo":{"title":"こころ"}}""") { sent = it })
        }

        val response = client.get("/v1/books/abc")

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("""{"id":"abc","volumeInfo":{"title":"こころ"}}""", response.bodyAsText())
        assertEquals("https://www.googleapis.com/books/v1/volumes/abc", sent?.url.toString())
    }
}
