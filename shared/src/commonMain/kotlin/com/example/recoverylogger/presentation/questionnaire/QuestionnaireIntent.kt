package com.example.recoverylogger.presentation.questionnaire

import com.example.recoverylogger.domain.model.question.Answer as AnswerValue

sealed interface QuestionnaireIntent {
    data class Answer(val questionId: String, val value: AnswerValue) : QuestionnaireIntent
    data object Next : QuestionnaireIntent
    data object Previous : QuestionnaireIntent
    data object Submit : QuestionnaireIntent
    data object DismissError : QuestionnaireIntent
}
