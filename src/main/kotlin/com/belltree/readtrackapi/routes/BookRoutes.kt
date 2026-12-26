package com.belltree.readtrackapi.routes

import com.belltree.readtrackapi.client.GoogleBooksClient
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.util.getOrFail

private const val DEFAULT_START_INDEX = 0
private const val DEFAULT_MAX_RESULTS = 10

/** 本の検索と詳細取得のエンドポイント */
fun Route.bookRoutes(googleBooksClient: GoogleBooksClient) {
    route("/v1/books") {
        // 例: /v1/books?q=kotlin&startIndex=0&maxResults=10
        get {
            val parameters = call.request.queryParameters
            val books = googleBooksClient.searchBooks(
                query = parameters.getOrFail("q"),
                startIndex = parameters["startIndex"]?.toIntOrNull() ?: DEFAULT_START_INDEX,
                maxResults = parameters["maxResults"]?.toIntOrNull() ?: DEFAULT_MAX_RESULTS,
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
