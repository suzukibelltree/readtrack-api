package com.belltree.readtrackapi

import com.belltree.readtrackapi.client.GoogleBooksClient
import com.belltree.readtrackapi.plugins.configureErrorHandling
import com.belltree.readtrackapi.routes.bookRoutes
import com.belltree.readtrackapi.routes.healthRoutes
import io.ktor.client.engine.cio.CIO
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json

/** サーバーを起動し、8080番ポートでリクエストを待ち受ける */
fun main() {
    val apiKey = System.getenv("GOOGLE_BOOKS_API_KEY")
    require(!apiKey.isNullOrBlank()) { "環境変数 GOOGLE_BOOKS_API_KEY を設定してください" }

    val googleBooksClient = GoogleBooksClient(CIO.create(), apiKey)
    embeddedServer(Netty, port = 8080) { module(googleBooksClient) }.start(wait = true)
}

/** サーバーの設定。本番とテストの両方から使う */
fun Application.module(googleBooksClient: GoogleBooksClient) {
    install(CallLogging)
    install(ContentNegotiation) {
        // Google Booksと同じく、情報のない項目は null と書かずに省略する
        json(Json { explicitNulls = false })
    }
    configureErrorHandling()

    routing {
        healthRoutes()
        bookRoutes(googleBooksClient)
    }
}
