package ru.mzk.krovotaro.core.message

import com.fasterxml.jackson.annotation.JsonProperty
import ru.mzk.krovotaro.dto.CardDto

data class AiRequestMessage(
    val uuid: String,
    @JsonProperty("spreadType")
    val spreadType: String,
    val question: String,
    val cards: List<CardDto>
)
