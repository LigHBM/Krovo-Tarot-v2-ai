package ru.mzk.krovotaro.ai.service

import ru.mzk.krovotaro.core.message.AiRequestMessage

interface LlmClient {
    /**
     * Отправляет запрос к LLM и возвращает ответ (result и summary).
     * Может бросить исключение в случае ошибки.
     */
    suspend fun generatePrediction(request: AiRequestMessage): Pair<String, String>
}