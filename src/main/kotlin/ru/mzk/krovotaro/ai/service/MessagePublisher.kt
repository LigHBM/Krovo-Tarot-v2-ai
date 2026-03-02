package ru.mzk.krovotaro.ai.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service
import ru.mzk.krovotaro.core.message.AiErrorMessage
import ru.mzk.krovotaro.core.message.AiResponseMessage

@Service
class MessagePublisher(
    private val rabbitTemplate: RabbitTemplate,
    private val objectMapper: ObjectMapper,
    @Qualifier("outputQueue") private val outputQueue: String,
    @Qualifier("errorQueue") private val errorQueue: String
) {

    fun sendOutput(response: AiResponseMessage) {
        val json = objectMapper.writeValueAsString(response)
        rabbitTemplate.convertAndSend(outputQueue, json)
    }

    fun sendError(error: AiErrorMessage) {
        val json = objectMapper.writeValueAsString(error)
        rabbitTemplate.convertAndSend(errorQueue, json)
    }
}