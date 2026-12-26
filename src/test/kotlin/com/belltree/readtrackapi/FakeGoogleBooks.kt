package com.belltree.readtrackapi

import com.belltree.readtrackapi.client.GoogleBooksClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf

/** 本物のGoogle Booksの代わりに、決まった返事をするクライアントを作る */
fun fakeGoogleBooksClient(
    responseJson: String = "{}",
    status: HttpStatusCode = HttpStatusCode.OK,
    timeoutMillis: Long = 5_000,
    onRequest: suspend (HttpRequestData) -> Unit = {},
): GoogleBooksClient {
    val engine = MockEngine { request ->
        onRequest(request)
        respond(
            content = responseJson,
            status = status,
            headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
        )
    }
    return GoogleBooksClient(engine, apiKey = "test-key", timeoutMillis = timeoutMillis)
}
