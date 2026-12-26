package com.belltree.readtrackapi.client

import com.belltree.readtrackapi.model.BookItem
import com.belltree.readtrackapi.model.BookLists
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.appendPathSegments
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Google Books APIを呼び出すクラス
 * @param engine 実際に通信する部品。テストでは偽物に差し替える
 * @param apiKey Google Books APIのキー
 */
class GoogleBooksClient(engine: HttpClientEngine, apiKey: String) {

    private val httpClient = HttpClient(engine) {
        // 失敗(4xx, 5xx)の返事を、空の検索結果と取り違えないよう例外にする
        expectSuccess = true
        install(ContentNegotiation) {
            // アプリで使わない項目は読み飛ばす
            json(Json { ignoreUnknownKeys = true })
        }
        defaultRequest {
            url(BASE_URL)
            // URLに付けるとログに残りやすいため、ヘッダーで送る
            header("X-Goog-Api-Key", apiKey)
        }
    }

    suspend fun searchBooks(query: String, startIndex: Int, maxResults: Int): BookLists =
        httpClient.get("volumes") {
            parameter("q", query)
            parameter("startIndex", startIndex)
            parameter("maxResults", maxResults)
        }.body()

    suspend fun getBookById(id: String): BookItem =
        httpClient.get {
            // idに「/」が含まれていても、別のURLを指さないようにする
            url { appendPathSegments(listOf("volumes", id), encodeSlash = true) }
        }.body()

    private companion object {
        const val BASE_URL = "https://www.googleapis.com/books/v1/"
    }
}
