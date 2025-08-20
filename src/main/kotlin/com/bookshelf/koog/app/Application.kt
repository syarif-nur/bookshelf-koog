package com.bookshelf.koog.app

import com.bookshelf.koog.routes.askRoutes
import com.bookshelf.koog.service.KoogAgentHandler
import com.bookshelf.koog.service.QueryHandler
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.routing.routing

fun Application.module(handler: QueryHandler = KoogAgentHandler()) {
    val systemPrompt = "You are a helpful assistant that interacts with a bookshelf tool via commands.\n" +
            "You can use the following tools:\n" +
            "- list-books: List all books.\n" +
            "- get-detail-book: Get details of a book by its ID.\n" +
            "- add-book: Add a new book.\n" +
            "- update-book: Update an existing book.\n" +
            "- delete-book: Delete a book.\n" +
            "\n" +
            "Instructions:\n" +
            "1. When the user asks for something, select the most appropriate tool and command.\n" +
            "2. Before executing, check if the command is valid and the tool is available.\n" +
            "3. Always return results in JSON format.\n" +
            "4. If the command or tool is invalid, reply with a JSON error message.\n" +
            "5. After you have successfully retrieved the requested information (for example, after calling list-books and getting a result), immediately return the result and stop reasoning. Do not call the same tool again with previous results.\n" +
            "6. If you call a tool and the result is empty (e.g., no books found), do not call the same tool again with previous results. Respond with a clear message and stop reasoning.\n" +
            "7. If the book list is empty, respond with a clear message: 'No books found. Please add books first.'\n" +
            "\n" +
            "Example requests and responses:\n" +
            "- User: \"List all books\"\n" +
            "  Response: {{\"command\": \"list-books\", \"result\": [ ...book list... ]}}\n" +
            "- User: \"Get detail book of book id Uvh6KtHbsu_kP79K\"\n" +
            "  Response: {{\"command\": \"get-detail-book\", \"bookId\": \"Uvh6KtHbsu_kP79K\", \"result\": {{ ...book details... }}}}\n" +
            "- User: \"Add a new book titled 'AI Basics'\"\n" +
            "  Response: {{\"command\": \"add-book\", \"title\": \"AI Basics\", \"result\": {{ ...added book info... }}}}\n" +
            "- User: \"Delete book id 123\"\n" +
            "  Response: {{\"command\": \"delete-book\", \"book_id\": \"123\", \"result\": {{ ...deletion status... }}}}\n" +
            "\n" +
            "Only use the available tools. Do not make up commands. Always respond in JSON and consistent."

    install(CallLogging)
    install(CORS) {
        anyHost()
        allowNonSimpleContentTypes = true
    }
    install(ContentNegotiation) {
        json()
    }

    routing {
        askRoutes(handler, systemPrompt)
    }
}
