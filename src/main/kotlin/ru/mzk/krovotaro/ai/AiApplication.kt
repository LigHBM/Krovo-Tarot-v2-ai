package ru.mzk.krovotaro.ai

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.retry.annotation.EnableRetry
import org.springframework.scheduling.annotation.EnableAsync

@SpringBootApplication
@EnableRetry
@EnableAsync
class AiApplication

fun main(args: Array<String>) {
    runApplication<AiApplication>(*args)
}