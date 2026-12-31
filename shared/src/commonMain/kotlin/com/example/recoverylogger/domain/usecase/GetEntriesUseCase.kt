package com.example.recoverylogger.domain.usecase

import com.example.recoverylogger.domain.common.DataResult
import com.example.recoverylogger.domain.model.entry.Entry
import com.example.recoverylogger.domain.repository.EntryRepository
import com.example.recoverylogger.domain.user.CurrentUserProvider
import kotlin.coroutines.cancellation.CancellationException

class GetEntriesUseCase(
    private val repository: EntryRepository,
    private val currentUserProvider: CurrentUserProvider
) {
    suspend operator fun invoke(): DataResult<List<Entry>> = try {
        DataResult.Success(repository.getEntries(currentUserProvider.currentUserId()))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        DataResult.Error(e)
    }
}
