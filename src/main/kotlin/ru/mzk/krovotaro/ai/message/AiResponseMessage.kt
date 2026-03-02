package ru.mzk.krovotaro.core.message

data class AiResponseMessage(
    val uuid: String,
    val result: String,
    val summary: String
)