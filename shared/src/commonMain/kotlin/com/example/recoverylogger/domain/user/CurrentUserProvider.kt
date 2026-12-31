package com.example.recoverylogger.domain.user

/** Identifies the patient whose entries are being written and read. */
fun interface CurrentUserProvider {
    fun currentUserId(): String
}
