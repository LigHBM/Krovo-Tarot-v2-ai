package ru.mzk.krovotaro.ai.listener

import com.fasterxml.jackson.databind.ObjectMapper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component
import ru.mzk.krovotaro.ai.service.AiProcessingService
import ru.mzk.krovotaro.core.message.AiRequestMessage

@Component
class AiRequestListener(
    private val objectMapper: ObjectMapper,
    private val aiProcessingService: AiProcessingService
) {
    private val log = LoggerFactory.getLogger(AiRequestListener::class.java)
    private val scope = CoroutineScope(Dispatchers.IO)

    @RabbitListener(queues = ["\${rabbitmq.queues.input}"])
    fun handleRequest(message: String) {
        try {
            val request = objectMapper.readValue(message, AiRequestMessage::class.java)
            log.debug("Received request: {}", request.uuid)

            // Запускаем асинхронно, чтобы не блокировать слушатель
            scope.launch {
                aiProcessingService.processRequest(request)
            }
        } catch (e: Exception) {
            log.error("Failed to parse or process message: {}", message, e)
            // Здесь можно отправить в error, но у нас нет UUID, поэтому просто логируем
            // В реальном проекте можно настроить Dead Letter Queue
        }
    }
}