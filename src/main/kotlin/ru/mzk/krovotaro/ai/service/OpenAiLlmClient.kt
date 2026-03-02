package ru.mzk.krovotaro.ai.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody
import ru.mzk.krovotaro.core.message.AiRequestMessage
import java.time.Duration
import kotlin.collections.joinToString

@Component
class OpenAiLlmClient(
    @Value("\${llm.api-url}") private val apiUrl: String,
    @Value("\${llm.api-key}") private val apiKey: String,
    @Value("\${llm.model}") private val model: String,
    @Value("\${llm.timeout}") private val timeout: Duration
) : LlmClient {

    private val webClient = WebClient.builder()
        .baseUrl(apiUrl)
        .defaultHeader("Authorization", "Bearer $apiKey")
        .defaultHeader("Content-Type", "application/json")
        .build()

    override suspend fun generatePrediction(request: AiRequestMessage): Pair<String, String> {
        // Формируем промт на основе типа расклада, вопроса и карт
        val prompt = buildPrompt(request)

        val body = mapOf(
            "model" to model,
            "messages" to listOf(
                mapOf("role" to "system", "content" to "Ты опытный таролог. Дай развернутое предсказание и краткую выжимку."),
                mapOf("role" to "user", "content" to prompt)
            ),
            "temperature" to 0.7
        )

        val response = webClient.post()
            .bodyValue(body)
            .retrieve()
            .awaitBody<Map<String, Any>>()

        // Парсим ответ (упрощённо)
        val choices = response["choices"] as List<Map<String, Any>>
        val message = choices[0]["message"] as Map<String, Any>
        val content = message["content"] as String

        // Разделяем на полный текст и выжимку (можно попросить LLM вернуть в определённом формате)
        val (full, summary) = parseResponse(content)

        return Pair(full, summary)
    }

    private fun buildPrompt(request: AiRequestMessage): String {
        val cardsDesc = request.cards.joinToString(", ") {
            "${it.name} (${if (it.reversed) "перевёрнутая" else "прямая"})"
        }
        return """
            Тип расклада: ${request.spreadType}
            Вопрос: ${request.question}
            Выпавшие карты: $cardsDesc
            
            Пожалуйста, дай подробное толкование этого расклада, а затем краткую выжимку (одно предложение).
        """.trimIndent()
    }

    private fun parseResponse(content: String): Pair<String, String> {
        // Простейший парсинг: ищем маркер "Кратко:" или разделяем по двойному переводу строки
        val parts = content.split("\n\nКратко:", "\nРезюме:", "\nВыжимка:")
        return if (parts.size >= 2) {
            parts[0].trim() to parts[1].trim()
        } else {
            content to content.take(100) + "..."
        }
    }
}