package com.example.recoverylogger.presentation.questionnaire.inputs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.recoverylogger.domain.model.question.Answer
import com.example.recoverylogger.domain.model.question.Question

/**
 * One button per score. Nothing is selected until the patient taps, so an untouched question can't
 * be mistaken for the lowest score.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ScaleInput(
    question: Question,
    currentAnswer: Answer?,
    onAnswer: (Answer) -> Unit,
    modifier: Modifier = Modifier
) {
    val min = question.rangeMin ?: 1
    val max = question.rangeMax ?: 10
    val selectedValue = (currentAnswer as? Answer.Scale)?.value

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        (min..max).forEach { value ->
            FilterChip(
                selected = value == selectedValue,
                onClick = { onAnswer(Answer.Scale(value)) },
                label = { Text("$value") }
            )
        }
    }
}
