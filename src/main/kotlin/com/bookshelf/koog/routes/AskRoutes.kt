package com.bookshelf.koog.routes

import com.bookshelf.koog.models.*
import com.bookshelf.koog.service.QueryHandler
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.serialization.json.*

fun Route.askRoutes(handler: QueryHandler, systemPrompt: String) {
    post("/ask") {
        val body = runCatching { call.receive<AskRequest>() }.getOrElse {
            call.respond(status = HttpStatusCode.BadRequest, ErrorResponse("Invalid JSON body"))
            return@post
        }
        val q = body.query?.trim()
        if (q.isNullOrEmpty()) {
            call.respond(status = HttpStatusCode.BadRequest, ErrorResponse("'query' must be provided and not blank"))
            return@post
        }
        try {
            val answer = handler.ask(q, systemPrompt)

            // Try to parse the model output as JSON and return it directly
            val parsed: Result<JsonElement> = runCatching { Json.parseToJsonElement(answer) }
            if (parsed.isSuccess) {
                val element = parsed.getOrThrow()
                // Transform only the list-books response into the desired wrapped format using data models
                val transformed: Any = transformListBooksResponse(element)
                call.respond(transformed)
            } else {
                // If model didn't return valid JSON, return a clear JSON error message
                call.respond(
                    status = HttpStatusCode.BadRequest,
                    ErrorResponse(error = "model_output_not_json")
                )
            }
        } catch (e: Exception) {
            call.respond(status = HttpStatusCode.InternalServerError, ErrorResponse("internal_error"))
        }
    }
}

private fun transformListBooksResponse(element: JsonElement): Any {
    // If already in the desired format: {"status":"success","result":{"command":"list-books","books":[...]}}
    if (element is JsonObject) {
        val status = element["status"]?.jsonPrimitive?.contentOrNull
        val result = element["result"]
        if (status != null && result is JsonObject) {
            val cmd = result["command"]?.jsonPrimitive?.contentOrNull
            if (cmd == "list-books") {
                // Try to decode into our typed data model; if fails, just return as-is
                val decoded = runCatching { Json.decodeFromJsonElement<ListBooksResponse>(element) }
                return decoded.getOrElse { element }
            }
        }

        // If in the old shape: {"command":"list-books","result":[ ... ]}
        val command = element["command"]?.jsonPrimitive?.contentOrNull
        val resultArr = element["result"]
        if (command == "list-books" && resultArr is JsonArray) {
            val booksList: List<Book> = resultArr.mapNotNull { item ->
                val obj = item as? JsonObject ?: return@mapNotNull null
                val id = obj["id"]?.jsonPrimitive?.contentOrNull
                val name = obj["name"]?.jsonPrimitive?.contentOrNull
                val publisher = obj["publisher"]?.jsonPrimitive?.contentOrNull
                if (id != null && name != null) Book(id = id, name = name, publisher = publisher) else null
            }
            return ListBooksResponse(
                status = "success",
                result = ListBooksResult(
                    command = "list-books",
                    books = booksList
                )
            )
        }
    }
    // Otherwise, return unchanged
    return element
}
