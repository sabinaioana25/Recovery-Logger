package com.example.recoverylogger.presentation

import com.example.recoverylogger.domain.model.question.Answer
import com.example.recoverylogger.domain.model.question.YesNoValue
import com.example.recoverylogger.domain.usecase.SaveEntryUseCase
import com.example.recoverylogger.presentation.questionnaire.AnswerCodec
import com.example.recoverylogger.presentation.questionnaire.QuestionnaireIntent
import com.example.recoverylogger.presentation.questionnaire.QuestionnaireViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class QuestionnaireViewModelTest {

    private val repository = FakeEntryRepository()

    private fun createViewModel(
        scope: CoroutineScope,
        initialAnswers: Map<String, Answer> = emptyMap(),
        initialIndex: Int = 0
    ) = QuestionnaireViewModel(
        saveEntryUseCase = SaveEntryUseCase(repository),
        currentUserProvider = { "patient-1" },
        scope = scope,
        initialAnswers = initialAnswers,
        initialIndex = initialIndex
    )

    private fun QuestionnaireViewModel.answer(id: String, answer: Answer) =
        processIntent(QuestionnaireIntent.Answer(id, answer))

    @Test
    fun `position starts at one and counts only visible questions`() = runTest {
        val viewModel = createViewModel(this)
        assertEquals(1, viewModel.state.value.currentPosition)
        assertEquals(7, viewModel.state.value.visibleQuestions.size)

        viewModel.answer("q2_swallowing", Answer.YesNo(YesNoValue.YES))
        assertEquals(8, viewModel.state.value.visibleQuestions.size)
    }

    @Test
    fun `next does nothing until a required question is answered`() = runTest {
        val viewModel = createViewModel(this)
        viewModel.processIntent(QuestionnaireIntent.Next)
        assertEquals("q1_heartburn", viewModel.state.value.currentQuestion.id)

        viewModel.answer("q1_heartburn", Answer.Scale(1))
        viewModel.processIntent(QuestionnaireIntent.Next)
        assertEquals("q2_swallowing", viewModel.state.value.currentQuestion.id)
    }

    @Test
    fun `severity is not saved after swallowing answer changes to no`() = runTest {
        val viewModel = createViewModel(this)
        viewModel.answer("q2_swallowing", Answer.YesNo(YesNoValue.YES))
        viewModel.answer("q3_swallowing_severity", Answer.Scale(8))
        viewModel.answer("q2_swallowing", Answer.YesNo(YesNoValue.NO))
        viewModel.processIntent(QuestionnaireIntent.Submit)
        advanceUntilIdle()

        val saved = repository.savedEntries.single()
        assertEquals(setOf("q2_swallowing"), saved.responses.keys)
    }

    @Test
    fun `entry belongs to the current patient and blank text is left out`() = runTest {
        val viewModel = createViewModel(this)
        viewModel.answer("q7_medications", Answer.Text("  "))
        viewModel.answer("q8_concerns", Answer.Text("Sore throat"))
        viewModel.processIntent(QuestionnaireIntent.Submit)
        advanceUntilIdle()

        val saved = repository.savedEntries.single()
        assertEquals("patient-1", saved.userId)
        assertEquals(mapOf<String, Answer>("q8_concerns" to Answer.Text("Sore throat")), saved.responses)
        assertTrue(viewModel.state.value.isSubmitted)
    }

    @Test
    fun `tapping submit twice saves one entry`() = runTest {
        val viewModel = createViewModel(this)
        viewModel.processIntent(QuestionnaireIntent.Submit)
        viewModel.processIntent(QuestionnaireIntent.Submit)
        advanceUntilIdle()

        assertEquals(1, repository.savedEntries.size)
    }

    @Test
    fun `failed save shows an error and can be retried`() = runTest {
        repository.shouldThrow = true
        val viewModel = createViewModel(this)
        viewModel.processIntent(QuestionnaireIntent.Submit)
        advanceUntilIdle()
        assertNotNull(viewModel.state.value.error)
        assertFalse(viewModel.state.value.isSubmitting)

        repository.shouldThrow = false
        viewModel.processIntent(QuestionnaireIntent.Submit)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.isSubmitted)
    }

    @Test
    fun `draft survives being encoded and restored`() = runTest {
        val answers = mapOf(
            "q1_heartburn" to Answer.Scale(4),
            "q2_swallowing" to Answer.YesNo(YesNoValue.NO),
            "q5_bloating" to Answer.Choice("Mild"),
            "q6_diet" to Answer.Text("Soup: tomato")
        )
        val restored = createViewModel(
            scope = this,
            initialAnswers = AnswerCodec.decode(AnswerCodec.encode(answers)),
            initialIndex = 5
        )
        assertEquals(answers, restored.state.value.answers)
        assertEquals("q6_diet", restored.state.value.currentQuestion.id)
    }
}
