package com.belltree.readtrackapi.client

import com.belltree.readtrackapi.model.BookItem
import com.belltree.readtrackapi.model.BookLists
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode
import io.ktor.http.appendPathSegments
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

/**
 * Google Books APIを呼び出すクラス
 * @param engine 実際に通信する部品。テストでは偽物に差し替える
 * @param apiKey Google Books APIのキー
 * @param timeoutMillis 返事を待つ時間の上限(ミリ秒)
 */
class GoogleBooksClient(
    engine: HttpClientEngine,
    apiKey: String,
    timeoutMillis: Long = DEFAULT_TIMEOUT_MILLIS,
) {

    private val httpClient = HttpClient(engine) {
        // 失敗(4xx, 5xx)の返事を、空の検索結果と取り違えないよう例外にする
        expectSuccess = true
        install(ContentNegotiation) {
            // アプリで使わない項目は読み飛ばす
            json(Json { ignoreUnknownKeys = true })
        }
        install(HttpTimeout) { requestTimeoutMillis = timeoutMillis }
        defaultRequest {
            url(BASE_URL)
            // URLに付けるとログに残りやすいため、ヘッダーで送る
            header("X-Goog-Api-Key", apiKey)
        }
    }

    suspend fun searchBooks(query: String, startIndex: Int, maxResults: Int): BookLists =
        translateErrors {
            httpClient.get("volumes") {
                parameter("q", query)
                parameter("startIndex", startIndex)
                parameter("maxResults", maxResults)
            }.body()
        }

    suspend fun getBookById(id: String): BookItem =
        try {
            translateErrors {
                httpClient.get {
                    // idに「/」が含まれていても、別のURLを指さないようにする
                    url { appendPathSegments(listOf("volumes", id), encodeSlash = true) }
                }.body()
            }
        } catch (e: GoogleBooksUnavailableException) {
            val status = (e.cause as? ClientRequestException)?.response?.status
            throw if (status == HttpStatusCode.NotFound) BookNotFoundException(id) else e
        }

    /** 通信ライブラリの例外を、このサーバーで扱う例外に置き換える */
    private suspend fun <T> translateErrors(block: suspend () -> T): T =
        try {
            block()
        } catch (e: HttpRequestTimeoutException) {
            throw GoogleBooksTimeoutException(e)
        } catch (e: ConnectTimeoutException) {
            throw GoogleBooksTimeoutException(e)
        } catch (e: SocketTimeoutException) {
            throw GoogleBooksTimeoutException(e)
        } catch (e: CancellationException) {
            // 処理の中止を伝える合図なので、エラーとして扱わない
            throw e
        } catch (e: Exception) {
            throw GoogleBooksUnavailableException(e)
        }

    private companion object {
        const val DEFAULT_TIMEOUT_MILLIS = 5_000L
        const val BASE_URL = "https://www.googleapis.com/books/v1/"
    }
}
