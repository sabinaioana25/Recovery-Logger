package com.example.recoverylogger.android.presentation.questionnaire

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recoverylogger.domain.usecase.SaveEntryUseCase
import com.example.recoverylogger.domain.user.CurrentUserProvider
import com.example.recoverylogger.presentation.questionnaire.AnswerCodec
import com.example.recoverylogger.presentation.questionnaire.QuestionnaireIntent
import com.example.recoverylogger.presentation.questionnaire.QuestionnaireState
import com.example.recoverylogger.presentation.questionnaire.QuestionnaireViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuestionnaireAndroidViewModel @Inject constructor(
    saveEntryUseCase: SaveEntryUseCase,
    currentUserProvider: CurrentUserProvider,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val viewModel: QuestionnaireViewModel = QuestionnaireViewModel(
        saveEntryUseCase = saveEntryUseCase,
        currentUserProvider = currentUserProvider,
        scope = viewModelScope,
        initialAnswers = AnswerCodec.decode(
            savedStateHandle.get<HashMap<String, String>>(KEY_ANSWERS).orEmpty()
        ),
        initialIndex = savedStateHandle[KEY_INDEX] ?: 0
    )

    val state: StateFlow<QuestionnaireState> = viewModel.state

    init {
        // Keeps a half-finished questionnaire if Android closes the app in the background.
        viewModelScope.launch {
            state.collect { state ->
                val draft = if (state.isSubmitted) emptyMap() else state.answers
                savedStateHandle[KEY_ANSWERS] = HashMap(AnswerCodec.encode(draft))
                savedStateHandle[KEY_INDEX] = if (state.isSubmitted) 0 else state.currentIndex
            }
        }
    }

    fun processIntent(intent: QuestionnaireIntent) = viewModel.processIntent(intent)

    private companion object {
        const val KEY_ANSWERS = "draft_answers"
        const val KEY_INDEX = "draft_index"
    }
}
