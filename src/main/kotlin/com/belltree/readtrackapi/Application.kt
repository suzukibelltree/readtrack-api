package com.belltree.readtrackapi

import com.belltree.readtrackapi.routes.healthRoutes
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.routing.routing

/** サーバーを起動し、8080番ポートでリクエストを待ち受ける */
fun main() {
    embeddedServer(Netty, port = 8080, module = Application::module).start(wait = true)
}

/** サーバーの設定。本番とテストの両方から使う */
fun Application.module() {
    install(CallLogging)
    install(ContentNegotiation) { json() }

    routing {
        healthRoutes()
    }
}
