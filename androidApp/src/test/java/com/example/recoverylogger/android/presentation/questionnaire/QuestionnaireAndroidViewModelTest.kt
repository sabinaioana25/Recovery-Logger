package com.example.recoverylogger.android.presentation.questionnaire

import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.recoverylogger.domain.model.entry.Entry
import com.example.recoverylogger.domain.model.question.Answer
import com.example.recoverylogger.domain.repository.EntryRepository
import com.example.recoverylogger.domain.usecase.SaveEntryUseCase
import com.example.recoverylogger.presentation.questionnaire.QuestionnaireIntent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QuestionnaireAndroidViewModelTest {

    private object NoOpRepository : EntryRepository {
        override suspend fun getEntries(userId: String): List<Entry> = emptyList()
        override suspend fun saveEntry(entry: Entry) = Unit
        override suspend fun deleteEntry(id: String) = Unit
    }

    private fun createViewModel(handle: SavedStateHandle) = QuestionnaireAndroidViewModel(
        saveEntryUseCase = SaveEntryUseCase(NoOpRepository),
        currentUserProvider = { "patient-1" },
        savedStateHandle = handle
    )

    /** What Android hands back after closing the app in the background and starting it again. */
    private fun SavedStateHandle.restored() =
        SavedStateHandle(keys().associateWith { get<Any?>(it) })

    @Test
    fun draftIsRestoredAfterAndroidClosesTheApp() {
        val handle = SavedStateHandle()
        createViewModel(handle).apply {
            processIntent(QuestionnaireIntent.Answer("q1_heartburn", Answer.Scale(7)))
            processIntent(QuestionnaireIntent.Next)
        }

        val restored = createViewModel(handle.restored()).state.value

        assertEquals(mapOf("q1_heartburn" to Answer.Scale(7)), restored.answers)
        assertEquals("q2_swallowing", restored.currentQuestion.id)
    }

    @Test
    fun draftIsClearedOnceSubmitted() {
        val handle = SavedStateHandle()
        val viewModel = createViewModel(handle)
        viewModel.processIntent(QuestionnaireIntent.Answer("q1_heartburn", Answer.Scale(7)))
        viewModel.processIntent(QuestionnaireIntent.Submit)
        assertTrue(viewModel.state.value.isSubmitted)

        val restored = createViewModel(handle.restored()).state.value

        assertTrue(restored.answers.isEmpty())
        assertEquals(0, restored.currentIndex)
    }
}
