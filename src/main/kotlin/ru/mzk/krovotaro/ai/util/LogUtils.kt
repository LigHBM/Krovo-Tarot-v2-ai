package ru.mzk.krovotaro.ai.util

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import kotlin.jvm.java
import kotlin.text.replace
import kotlin.to

/**
 * Утилита для логирования с возможностью маскирования чувствительных данных.
 */
object LogUtils {

    private val sensitivePatterns = listOf(
        "password" to "***",
        "token" to "***",
        "apiKey" to "***"
    )

    /**
     * Маскирует конфиденциальные поля в строке (например, JSON).
     */
    fun maskSensitiveData(message: String): String {
        var masked = message
        for ((pattern, replacement) in sensitivePatterns) {
            // Простая замена (для демонстрации, лучше использовать регулярные выражения)
            masked = masked.replace(Regex("(?i)\"$pattern\"\\s*:\\s*\"[^\"]*\""), "\"$pattern\":\"$replacement\"")
        }
        return masked
    }

    /**
     * Возвращает логгер для вызывающего класса.
     */
    inline fun <reified T> logger(): Logger = LoggerFactory.getLogger(T::class.java)

    /**
     * Логирует входящий запрос (маскируя данные).
     */
    fun logRequest(logger: Logger, request: Any) {
        if (logger.isDebugEnabled) {
            val masked = maskSensitiveData(request.toString())
            logger.debug("Incoming request: {}", masked)
        }
    }

    /**
     * Логирует исходящий ответ.
     */
    fun logResponse(logger: Logger, response: Any) {
        if (logger.isDebugEnabled) {
            logger.debug("Outgoing response: {}", response)
        }
    }
}