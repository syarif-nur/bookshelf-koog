package com.bookshelf.koog.service

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.mcp.McpToolRegistryProvider
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import ai.koog.prompt.llm.OllamaModels
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Abstraction to allow swapping implementation in tests
interface QueryHandler {
    suspend fun ask(query: String, systemPrompt: String?): String
}

class KoogAgentHandler(
    private val baseUrl: String = "http://0.0.0.0:11434",
    private val defaultSystemPrompt: String = "You are a helpful assistant. Answer user questions concisely."
) : QueryHandler {
    override suspend fun ask(query: String, systemPrompt: String?): String = withContext(Dispatchers.IO) {
        val process = ProcessBuilder("path/to/your/mcp")
            .start()
        val transport = McpToolRegistryProvider.defaultStdioTransport(process)

        val toolRegistry = McpToolRegistryProvider.fromTransport(transport, name = "mcp-bookshelf",version = "0.1.0")
        val metaModel = OllamaModels.Meta.LLAMA_3_2_3B
        val agent = AIAgent(
            executor = simpleOllamaAIExecutor(baseUrl),
            systemPrompt = systemPrompt?.takeIf { it.isNotBlank() } ?: defaultSystemPrompt,
            llmModel = metaModel,
            toolRegistry = toolRegistry,
        )
        agent.run(query)
    }
}
