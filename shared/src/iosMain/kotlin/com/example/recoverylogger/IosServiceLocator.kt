package com.example.recoverylogger

import com.example.recoverylogger.data.repository.EntryRepositoryImpl
import com.example.recoverylogger.db.AppDatabase
import com.example.recoverylogger.domain.usecase.GetEntriesUseCase
import com.example.recoverylogger.domain.usecase.SaveEntryUseCase
import com.example.recoverylogger.domain.user.CurrentUserProvider
import platform.Foundation.NSUUID
import platform.Foundation.NSUserDefaults

private const val INSTALL_USER_ID = "install_user_id"

object IosServiceLocator {
    private val database: AppDatabase by lazy {
        AppDatabase(DatabaseDriverFactory().createDriver())
    }
    private val entryRepository by lazy { EntryRepositoryImpl(database) }

    // iOS has no sign-in yet, so entries belong to a random ID created once per install.
    val currentUserProvider = CurrentUserProvider {
        val defaults = NSUserDefaults.standardUserDefaults
        defaults.stringForKey(INSTALL_USER_ID)
            ?: "local-${NSUUID().UUIDString}".also { defaults.setObject(it, INSTALL_USER_ID) }
    }

    val getEntriesUseCase: GetEntriesUseCase by lazy { GetEntriesUseCase(entryRepository, currentUserProvider) }
    val saveEntryUseCase: SaveEntryUseCase by lazy { SaveEntryUseCase(entryRepository) }
}
