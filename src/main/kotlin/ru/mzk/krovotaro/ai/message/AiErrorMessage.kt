package ru.mzk.krovotaro.core.message

data class AiErrorMessage(
    val uuid: String,
    val error: String,
    val details: String
)