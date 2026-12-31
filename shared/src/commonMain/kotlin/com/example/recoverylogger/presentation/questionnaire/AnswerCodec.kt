package com.example.recoverylogger.presentation.questionnaire

import com.example.recoverylogger.domain.model.question.Answer
import com.example.recoverylogger.domain.model.question.YesNoValue

/** Turns draft answers into plain strings so a half-finished questionnaire can be restored. */
object AnswerCodec {

    fun encode(answers: Map<String, Answer>): Map<String, String> = answers.mapValues { (_, answer) ->
        when (answer) {
            is Answer.Scale -> "scale:${answer.value}"
            is Answer.YesNo -> "yesno:${answer.value.name}"
            is Answer.Choice -> "choice:${answer.value}"
            is Answer.Text -> "text:${answer.value}"
        }
    }

    /** Skips anything it does not recognise. */
    fun decode(encoded: Map<String, String>): Map<String, Answer> = buildMap {
        encoded.forEach { (questionId, raw) ->
            val value = raw.substringAfter(':')
            val answer = when (raw.substringBefore(':')) {
                "scale" -> value.toIntOrNull()?.let { Answer.Scale(it) }
                "yesno" -> YesNoValue.entries.find { it.name == value }?.let { Answer.YesNo(it) }
                "choice" -> Answer.Choice(value)
                "text" -> Answer.Text(value)
                else -> null
            }
            if (answer != null) put(questionId, answer)
        }
    }
}
