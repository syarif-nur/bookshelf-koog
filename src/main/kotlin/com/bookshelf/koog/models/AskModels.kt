package com.bookshelf.koog.models

import kotlinx.serialization.Serializable

@Serializable
data class AskRequest(val query: String? = null)

// Kept for backward compatibility (not used in current route response)
@Serializable
data class AskResponse(val answer: String)

@Serializable
data class ErrorResponse(val error: String)

// Data models for typed responses
@Serializable
data class Book(
    val id: String,
    val name: String,
    val publisher: String? = null
)

@Serializable
data class ListBooksResult(
    val command: String = "list-books",
    val books: List<Book>
)

@Serializable
data class ListBooksResponse(
    val status: String = "success",
    val result: ListBooksResult
)
