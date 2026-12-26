package com.belltree.readtrackapi.plugins

import com.belltree.readtrackapi.client.BookNotFoundException
import com.belltree.readtrackapi.client.GoogleBooksTimeoutException
import com.belltree.readtrackapi.client.GoogleBooksUnavailableException
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import kotlinx.serialization.Serializable

/** 失敗したときの返事の形 */
@Serializable
data class ErrorResponse(val message: String)

/** リクエストの内容が正しくない。messageは呼び出し元にそのまま返す */
class InvalidRequestException(override val message: String) : Exception(message)

/** 例外の種類ごとに、ステータスコードと返事の文を決める */
fun Application.configureErrorHandling() {
    install(StatusPages) {
        exception<InvalidRequestException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse(cause.message))
        }
        exception<BookNotFoundException> { call, _ ->
            call.respond(HttpStatusCode.NotFound, ErrorResponse("本が見つかりませんでした"))
        }
        exception<GoogleBooksTimeoutException> { call, cause ->
            call.application.log.warn("Google Booksがタイムアウトしました", cause)
            call.respond(HttpStatusCode.GatewayTimeout, ErrorResponse("書籍情報の取得に時間がかかりすぎました"))
        }
        exception<GoogleBooksUnavailableException> { call, cause ->
            call.application.log.error("Google Booksの呼び出しに失敗しました", cause)
            call.respond(HttpStatusCode.BadGateway, ErrorResponse("書籍情報を取得できませんでした"))
        }
        // 想定外のエラー。詳しい内容はログだけに残し、外には見せない
        exception<Throwable> { call, cause ->
            call.application.log.error("想定外のエラーが発生しました", cause)
            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("サーバーでエラーが発生しました"))
        }
    }
}
