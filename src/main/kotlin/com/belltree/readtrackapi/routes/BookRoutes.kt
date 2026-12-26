package com.belltree.readtrackapi.routes

import com.belltree.readtrackapi.client.GoogleBooksClient
import com.belltree.readtrackapi.plugins.InvalidRequestException
import io.ktor.http.Parameters
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.util.getOrFail

private const val DEFAULT_START_INDEX = 0
private const val DEFAULT_MAX_RESULTS = 10

// Google Booksが一度に返せる件数の上限
private const val MAX_RESULTS_LIMIT = 40

/** 本の検索と詳細取得のエンドポイント */
fun Route.bookRoutes(googleBooksClient: GoogleBooksClient) {
    route("/v1/books") {
        // 例: /v1/books?q=kotlin&startIndex=0&maxResults=10
        get {
            val parameters = call.request.queryParameters
            val query = parameters["q"]
            if (query.isNullOrBlank()) {
                throw InvalidRequestException("検索語 q を指定してください")
            }
            val books = googleBooksClient.searchBooks(
                query = query,
                startIndex = parameters.intInRange("startIndex", DEFAULT_START_INDEX, 0..Int.MAX_VALUE),
                maxResults = parameters.intInRange("maxResults", DEFAULT_MAX_RESULTS, 1..MAX_RESULTS_LIMIT),
            )
            call.respond(books)
        }

        // 例: /v1/books/abc123
        get("/{id}") {
            val book = googleBooksClient.getBookById(call.parameters.getOrFail("id"))
            call.respond(book)
        }
    }
}

/** 整数のパラメータを読む。省略時は default、整数でない値や範囲外の値はエラーにする */
private fun Parameters.intInRange(name: String, default: Int, range: IntRange): Int {
    val text = this[name] ?: return default
    return text.toIntOrNull()?.takeIf { it in range }
        ?: throw InvalidRequestException("$name は ${range.first} から ${range.last} の整数で指定してください")
}
