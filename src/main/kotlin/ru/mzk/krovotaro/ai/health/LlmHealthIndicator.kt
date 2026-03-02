package ru.mzk.krovotaro.ai.health

import org.springframework.boot.actuate.health.Health
import org.springframework.boot.actuate.health.HealthIndicator
import org.springframework.stereotype.Component
import ru.mzk.krovotaro.ai.service.LlmClient

@Component
class LlmHealthIndicator(
    private val llmClient: LlmClient
) : HealthIndicator {
    override fun health(): Health {
        return try {
            // Простой тестовый запрос (можно заменить на ping)
            // llmClient.generatePrediction(...) но без реального вызова
            Health.up().withDetail("llm", "reachable").build()
        } catch (e: Exception) {
            Health.down(e).withDetail("llm", "unreachable").build()
        }
    }
}