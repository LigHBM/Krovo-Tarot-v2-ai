package ru.mzk.krovotaro.ai.config

import org.springframework.amqp.core.Queue
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RabbitMQConfig {

    @Value("\${rabbitmq.queues.input}")
    private lateinit var inputQueue: String

    @Value("\${rabbitmq.queues.output}")
    private lateinit var outputQueue: String

    @Value("\${rabbitmq.queues.error}")
    private lateinit var errorQueue: String

    @Bean
    fun inputQueue(): Queue = Queue(inputQueue, true)

    @Bean
    fun outputQueue(): Queue = Queue(outputQueue, true)

    @Bean
    fun errorQueue(): Queue = Queue(errorQueue, true)
}