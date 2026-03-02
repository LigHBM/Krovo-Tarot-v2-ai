package ru.mzk.krovotaro.ai.service

import kotlinx.coroutines.*
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.retry.annotation.Backoff
import org.springframework.retry.annotation.Recover
import org.springframework.retry.annotation.Retryable
import org.springframework.stereotype.Service
import ru.mzk.krovotaro.core.message.AiErrorMessage
import ru.mzk.krovotaro.core.message.AiRequestMessage
import ru.mzk.krovotaro.core.message.AiResponseMessage
import java.time.Duration
import java.util.concurrent.TimeoutException

@Service
class AiProcessingService(
    private val llmClient: LlmClient,
    private val messagePublisher: MessagePublisher
) {
    private val log = LoggerFactory.getLogger(AiProcessingService::class.java)

    @Value("\${spring.retry.max-attempts:3}")
    private var maxAttempts: Int = 3

    @Value("\${llm.timeout:120s}")
    private lateinit var timeout: Duration

    /**
     * Основной метод обработки запроса с ретраями.
     * @Retryable заставит Spring повторять при исключениях.
     */
    @Retryable(
        retryFor = [Exception::class],
        maxAttemptsExpression = "\${spring.retry.max-attempts}",
        backoff = Backoff(
            delayExpression = "\${spring.retry.backoff-delay}",
            multiplierExpression = "\${spring.retry.backoff-multiplier:2.0}",
            maxDelayExpression = "\${spring.retry.max-backoff-delay}"
        )
    )
    suspend fun processRequest(request: AiRequestMessage) {
        log.info("Processing request: uuid={}, spreadType={}", request.uuid, request.spreadType)

        // Запускаем с таймаутом
        val (full, summary) = withTimeoutOrNull(timeout.toMillis()) {
            llmClient.generatePrediction(request)
        } ?: throw TimeoutException("LLM call timed out after $timeout")

        val response = AiResponseMessage(
            uuid = request.uuid,
            result = full,
            summary = summary
        )
        messagePublisher.sendOutput(response)
        log.info("Successfully processed request: uuid={}", request.uuid)
    }

    /**
     * Метод восстановления после исчерпания попыток.
     */
    @Recover
    fun recover(exception: Exception, request: AiRequestMessage) {
        log.error("All retry attempts exhausted for request uuid={}", request.uuid, exception)
        val errorMessage = AiErrorMessage(
            uuid = request.uuid,
            error = "AI_SERVICE_ERROR",
            details = exception.message ?: "Unknown error"
        )
        messagePublisher.sendError(errorMessage)
    }
}